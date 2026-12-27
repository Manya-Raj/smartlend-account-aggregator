
CREATE TABLE consents (
    id UUID PRIMARY KEY,

    loan_application_id UUID NOT NULL UNIQUE,

    status VARCHAR(30) NOT NULL,

    requested_at TIMESTAMP NOT NULL,

    responded_at TIMESTAMP,

    expires_at TIMESTAMP,

    CONSTRAINT fk_consents_loan_application
        FOREIGN KEY (loan_application_id)
        REFERENCES loan_applications(id)
);
