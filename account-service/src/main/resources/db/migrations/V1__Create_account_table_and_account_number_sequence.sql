-- Create schema
CREATE SCHEMA IF NOT EXISTS banking;
-- Internal primary key sequence
CREATE SEQUENCE banking.account_id_seq START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE CACHE 1;
-- Customer-facing account number sequence
CREATE SEQUENCE banking.account_number_seq START WITH 100000000001 INCREMENT BY 1 NO MINVALUE NO MAXVALUE CACHE 1;
CREATE TABLE IF NOT EXISTS banking.accounts
    (
        id                          BIGINT PRIMARY KEY                                                                       ,
        account_number              VARCHAR(255) NOT NULL UNIQUE                                                             ,
        account_holder_name         VARCHAR(255) NOT NULL                                                                    ,
        account_holder_username         VARCHAR(255) NOT NULL                                                               ,
        account_holder_id           BIGINT NOT NULL                                                                          ,
        account_holder_email        VARCHAR(100) NOT NULL UNIQUE                                                             ,
        account_holder_phone_number VARCHAR(100) NOT NULL                                                                    ,
        account_type                VARCHAR(20) NOT NULL CHECK(account_type IN('SAVINGS','CURRENT','SALARY','FIXED_DEPOSIT')),
        account_status              VARCHAR(20) NOT NULL CHECK(account_status IN('ACTIVE','BLOCKED','CLOSED'))               ,
        account_balance             NUMERIC(15,2) NOT NULL DEFAULT 0.00 CHECK(balance     >= 0)                              ,
        daily_transaction_limit     NUMERIC(15,2) NOT NULL CHECK (daily_transaction_limit > 0)                              ,
        created_at                  TIMESTAMPTZ NOT NULL DEFAULT NOW()                                             ,
        updated_at                  TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
CREATE INDEX idx_account_holder_id
ON banking.accounts
    (
        account_holder_id
    )
;
CREATE INDEX idx_account_status
ON banking.accounts
    (
        account_status
    );
CREATE INDEX uk_account_holder_username  ON banking.accounts ON (LOWER(account_holder_username));