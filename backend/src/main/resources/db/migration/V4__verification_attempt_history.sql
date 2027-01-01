ALTER TABLE customer_applications
    ADD COLUMN risk_policy_version VARCHAR(20) NOT NULL DEFAULT 'V1';
ALTER TABLE customer_applications
    ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE TABLE verification_results (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES customer_applications(id),
    provider_code VARCHAR(40) NOT NULL,
    name_match BOOLEAN NOT NULL,
    date_of_birth_match BOOLEAN NOT NULL,
    address_match BOOLEAN NOT NULL,
    email_verified BOOLEAN NOT NULL,
    phone_verified BOOLEAN NOT NULL,
    failed_attempts INTEGER NOT NULL CHECK (failed_attempts BETWEEN 0 AND 20),
    risk_score INTEGER NOT NULL CHECK (risk_score BETWEEN 0 AND 100),
    risk_category VARCHAR(40) NOT NULL,
    decision VARCHAR(40) NOT NULL,
    triggered_rules VARCHAR(1000) NOT NULL,
    policy_version VARCHAR(20) NOT NULL,
    evaluated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_verification_application_time
    ON verification_results(application_id, evaluated_at DESC);
