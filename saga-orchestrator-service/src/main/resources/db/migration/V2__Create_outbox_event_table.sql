CREATE TABLE banking.outbox_event (
    id UUID PRIMARY KEY,

    aggregate_type VARCHAR(100) NOT NULL,

    aggregate_id VARCHAR(100) NOT NULL,

    type VARCHAR(150) NOT NULL,

    payload JSONB NOT NULL
);