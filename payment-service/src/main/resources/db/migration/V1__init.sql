CREATE TABLE accounts (
    customer_id VARCHAR(255) PRIMARY KEY,
    balance NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE processed_events (
    event_id VARCHAR(64) PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL
);

INSERT INTO accounts (customer_id, balance, currency, version) VALUES
    ('demo-customer', 500.00, 'EUR', 0),
    ('broke-customer', 5.00, 'EUR', 0);
