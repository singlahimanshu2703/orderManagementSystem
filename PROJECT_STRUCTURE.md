# Project Structure

## Folder Layout

```
articurated/
├── src/main/java/com/articurated/
│   ├── ArtiCuratedApplication.java    # Spring Boot entry point
│   ├── config/                        # Spring configurations
│   ├── controller/                    # REST API endpoints
│   ├── service/                       # Business logic
│   ├── repository/                    # Data access (JPA)
│   ├── domain/                        # Entities & enums
│   ├── statemachine/                  # State transition logic
│   ├── messaging/                     # RabbitMQ producers/consumers
│   ├── integration/                   # External service clients
│   ├── audit/                         # State history logging
│   └── exception/                     # Error handling
├── src/main/resources/
│   ├── application.properties         # Default config
│   ├── application-prod.properties    # Docker config
│   └── db/migration/                  # Flyway SQL scripts
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

## Package Responsibilities

| Package | Purpose |
|---------|---------|
| `controller` | REST endpoints, request validation, DTOs |
| `service` | Business logic, transaction management |
| `repository` | JPA repository interfaces |
| `domain/entity` | JPA entities (Order, ReturnRequest, *StateHistory) |
| `domain/enums` | State enums (OrderState, ReturnState) |
| `statemachine` | State transition validation |
| `messaging/producer` | Publish messages to RabbitMQ |
| `messaging/consumer` | Listen to queues, trigger async jobs |
| `messaging/payload` | Message DTOs |
| `integration` | External API clients (PaymentGateway) |
| `audit` | Record state changes to history tables |
| `exception` | Custom exceptions + global handler |
| `config` | RabbitMQ, Jackson configurations |

## Key Design Decisions

1. **Layered Architecture**: Controller → Service → Repository
2. **State Machines**: Pure Java, no framework dependency
3. **Audit Trail**: Every state change recorded with actor + timestamp
4. **Async Processing**: RabbitMQ for invoice generation and refunds
5. **Database Migrations**: Flyway for version-controlled schema
