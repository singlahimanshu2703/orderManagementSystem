CREATE TABLE return_state_history (
    id UUID PRIMARY KEY,
    return_id UUID NOT NULL,
    from_state VARCHAR(20),
    to_state VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    note VARCHAR(500),
    CONSTRAINT fk_return_state_history_return FOREIGN KEY (return_id) REFERENCES return_requests(id)
);
