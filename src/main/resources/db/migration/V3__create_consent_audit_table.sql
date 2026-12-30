
CREATE TABLE consent_audit (
    id UUID PRIMARY KEY,
    consent_id UUID NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    trigger_source VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_consent_audit_consent
        FOREIGN KEY (consent_id)
        REFERENCES consents(id)
);
