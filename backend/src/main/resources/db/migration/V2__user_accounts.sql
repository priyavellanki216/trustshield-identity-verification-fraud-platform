CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(200) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(40) NOT NULL CHECK (role IN ('ADMIN', 'FRAUD_ANALYST', 'REVIEWER', 'OPERATIONS_USER', 'AUDITOR')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_app_users_email UNIQUE (email)
);
CREATE INDEX idx_app_users_role ON app_users(role);
