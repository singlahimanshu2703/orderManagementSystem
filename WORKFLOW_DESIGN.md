# Workflow Design

## Order State Machine

```
┌─────────────────────┐
│   PENDING_PAYMENT   │
└──────────┬──────────┘
           │
     ┌─────┴─────┐
     ▼           ▼
┌────────┐  ┌───────────┐
│  PAID  │  │ CANCELLED │ (terminal)
└────┬───┘  └───────────┘
     │
     ▼
┌─────────────────────────┐
│ PROCESSING_IN_WAREHOUSE │
└────────────┬────────────┘
             │
             ▼
       ┌──────────┐
       │ SHIPPED  │ ──► [Publishes InvoiceMessage]
       └────┬─────┘
            │
            ▼
      ┌───────────┐
      │ DELIVERED │ (terminal)
      └───────────┘
```

### Allowed Transitions
- PENDING_PAYMENT → PAID
- PENDING_PAYMENT → CANCELLED
- PAID → PROCESSING_IN_WAREHOUSE
- PAID → CANCELLED
- PROCESSING_IN_WAREHOUSE → SHIPPED
- SHIPPED → DELIVERED

---

## Return State Machine

```
┌────────────┐
│  REQUESTED │
└─────┬──────┘
      │
┌─────┴─────┐
▼           ▼
┌──────────┐  ┌──────────┐
│ APPROVED │  │ REJECTED │ (terminal)
└────┬─────┘  └──────────┘
     │
     ▼
┌────────────┐
│ IN_TRANSIT │
└─────┬──────┘
      │
      ▼
┌──────────┐
│ RECEIVED │
└────┬─────┘
     │
     ▼
┌───────────┐
│ COMPLETED │ ──► [Publishes RefundMessage]
└───────────┘ (terminal)
```

### Allowed Transitions
- REQUESTED → APPROVED
- REQUESTED → REJECTED
- APPROVED → IN_TRANSIT
- IN_TRANSIT → RECEIVED
- RECEIVED → COMPLETED

### Business Rule
Return can only be initiated if Order is in `DELIVERED` state.

---

## Async Message Flow

### Invoice Generation
```
OrderService.updateOrderState(SHIPPED)
    │
    ├── Save order state
    ├── Record audit history
    └── Publish InvoiceMessage ──► [order.events exchange]
                                        │
                                        ▼ (routing: order.shipped)
                                   [invoice.queue]
                                        │
                                        ▼
                               InvoiceMessageConsumer
                                        │
                                        ▼
                               InvoiceService.generateInvoiceAndSendEmail()
                                        │
                                        ├── Generate PDF (invoices/ folder)
                                        └── Log email sent
```

### Refund Processing
```
ReturnService.updateReturnState(COMPLETED)
    │
    ├── Save return state
    ├── Record audit history
    ├── Load Order (for amount/currency)
    └── Publish RefundMessage ──► [return.events exchange]
                                        │
                                        ▼ (routing: return.completed)
                                   [refund.queue]
                                        │
                                        ▼
                               RefundMessageConsumer
                                        │
                                        ▼
                               RefundService.processRefund()
                                        │
                                        ▼
                               MockPaymentGatewayClient.refund()
                                        │
                                        └── Log success/failure
```

---

## Audit History Strategy

Every state transition is recorded in history tables:

### OrderStateHistory
| Column | Description |
|--------|-------------|
| id | UUID primary key |
| order_id | FK to orders |
| from_state | Previous state (null for creation) |
| to_state | New state |
| changed_at | Timestamp |
| changed_by | Actor (default: "SYSTEM") |
| note | Optional note |

### ReturnStateHistory
| Column | Description |
|--------|-------------|
| id | UUID primary key |
| return_id | FK to return_requests |
| from_state | Previous state (null for creation) |
| to_state | New state |
| changed_at | Timestamp |
| changed_by | Actor (default: "SYSTEM") |
| note | Optional note |

### Recording Happens
- In `OrderAuditService.recordStateChange()` called by `OrderService`
- In `ReturnAuditService.recordStateChange()` called by `ReturnService`
- Both within `@Transactional` boundary
