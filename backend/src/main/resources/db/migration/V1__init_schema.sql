-- Users / Auth
CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL DEFAULT 'CUSTOMER',
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Customer Accounts
CREATE TABLE accounts (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number  VARCHAR(20) UNIQUE NOT NULL,
    user_id         UUID NOT NULL REFERENCES users(id),
    account_type    VARCHAR(30) NOT NULL,          -- SAVINGS | CHECKING
    balance         NUMERIC(19,4) NOT NULL DEFAULT 0,
    currency        CHAR(3) NOT NULL DEFAULT 'USD',
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Transactions / Ledger
CREATE TABLE transactions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_number    VARCHAR(50) UNIQUE NOT NULL,
    from_account_id     UUID REFERENCES accounts(id),
    to_account_id       UUID REFERENCES accounts(id),
    amount              NUMERIC(19,4) NOT NULL,
    currency            CHAR(3) NOT NULL DEFAULT 'USD',
    type                VARCHAR(30) NOT NULL,       -- TRANSFER | DEPOSIT | WITHDRAWAL
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    description         VARCHAR(500),
    idempotency_key     VARCHAR(100) UNIQUE,
    metadata            JSONB,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at        TIMESTAMPTZ
);

-- Audit Logs
CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID REFERENCES users(id),
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   UUID,
    old_value   JSONB,
    new_value   JSONB,
    ip_address  VARCHAR(45),
    user_agent  VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Fraud Rules
CREATE TABLE fraud_rules (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_name   VARCHAR(100) NOT NULL,
    rule_type   VARCHAR(50) NOT NULL,
    threshold   NUMERIC(19,4),
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_accounts_user_id ON accounts(user_id);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id);
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at DESC);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);

-- Seed default fraud rules
INSERT INTO fraud_rules (rule_name, rule_type, threshold) VALUES
  ('Daily Transfer Limit',  'DAILY_LIMIT',  100000),
  ('Single Tx Threshold',   'SINGLE_TX',    50000),
  ('Velocity Check',        'VELOCITY',     10);

-- Seed admin user (password: Admin@123)
INSERT INTO users (email, password, full_name, role) VALUES
  ('admin@bank.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/Lewm0mJQnNWCPbpOq', 'System Admin', 'ADMIN');
