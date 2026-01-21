CREATE TABLE order_state_history (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    from_state VARCHAR(30),
    to_state VARCHAR(30) NOT NULL,
    changed_at TIMESTAMP NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    note VARCHAR(500),
    CONSTRAINT fk_order_state_history_order FOREIGN KEY (order_id) REFERENCES orders(id)
);
