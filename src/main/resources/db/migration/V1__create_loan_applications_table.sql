
CREATE TABLE loan_applications (
    id UUID PRIMARY KEY,

    borrower_name VARCHAR(100) NOT NULL,

    borrower_email VARCHAR(150) NOT NULL,

    requested_amount NUMERIC(15, 2) NOT NULL,

    purpose VARCHAR(255) NOT NULL,

    status VARCHAR(40) NOT NULL,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
