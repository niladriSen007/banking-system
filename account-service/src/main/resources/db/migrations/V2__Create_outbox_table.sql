CREATE TABLE banking.account_outbox_event
(
    id              UUID PRIMARY KEY,

    aggregate_type  VARCHAR(100) NOT NULL,

    aggregate_id    VARCHAR(100) NOT NULL,

    type      VARCHAR(150) NOT NULL,

    payload         JSONB NOT NULL,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_outbox_aggregate_id
    ON banking.outbox_event (aggregate_id);