CREATE TABLE customer_applications (
 id UUID PRIMARY KEY, full_name VARCHAR(120) NOT NULL, email VARCHAR(200) NOT NULL UNIQUE,
 phone VARCHAR(32) NOT NULL, address VARCHAR(240) NOT NULL, device_id VARCHAR(100) NOT NULL,
 status VARCHAR(40) NOT NULL, email_verified BOOLEAN NOT NULL, phone_verified BOOLEAN NOT NULL,
 identity_match BOOLEAN NOT NULL, verification_failures INTEGER NOT NULL CHECK (verification_failures >= 0),
 risk_score INTEGER NOT NULL CHECK (risk_score BETWEEN 0 AND 100), risk_category VARCHAR(40) NOT NULL,
 risk_reasons VARCHAR(1000), created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_application_status ON customer_applications(status);
CREATE INDEX idx_application_device ON customer_applications(device_id);
CREATE TABLE audit_records (id UUID PRIMARY KEY, entity_id UUID NOT NULL REFERENCES customer_applications(id), action VARCHAR(80) NOT NULL, actor VARCHAR(80) NOT NULL, details VARCHAR(500) NOT NULL, occurred_at TIMESTAMP WITH TIME ZONE NOT NULL);
CREATE INDEX idx_audit_entity_time ON audit_records(entity_id, occurred_at DESC);
