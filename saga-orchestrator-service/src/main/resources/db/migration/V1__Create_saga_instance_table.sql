-- Create schema
CREATE SCHEMA IF NOT EXISTS banking;

CREATE TABLE banking.saga_instance (
    id UUID PRIMARY KEY,

    saga_type VARCHAR(100) NOT NULL,

    status VARCHAR(50) NOT NULL,

    current_step VARCHAR(100),

    source_account_id UUID NOT NULL,

    destination_account_id UUID NOT NULL,

    amount NUMERIC(19, 2) NOT NULL,

    currency VARCHAR(3) NOT NULL,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);