CREATE TABLE claims (
    id            UUID PRIMARY KEY,
    customer_name VARCHAR(120)  NOT NULL,
    product_name  VARCHAR(120)  NOT NULL,
    serial_number VARCHAR(60)   NOT NULL,
    issue         VARCHAR(2000) NOT NULL,
    status        VARCHAR(20)   NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL,
    version       BIGINT        NOT NULL
);

CREATE INDEX idx_claims_created_at ON claims (created_at DESC);
CREATE INDEX idx_claims_status_created_at ON claims (status, created_at DESC);
