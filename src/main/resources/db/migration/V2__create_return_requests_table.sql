CREATE TABLE return_requests (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    state VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_return_requests_order FOREIGN KEY (order_id) REFERENCES orders(id)
);
