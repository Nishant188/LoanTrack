SET ROLE loantrack_app;

CREATE TABLE loan (
    loan_id SMALLINT NOT NULL DEFAULT 1,
    loan_name TEXT NOT NULL,
    lender_name TEXT NOT NULL,
    principal_amount NUMERIC(12, 2) NOT NULL
        CHECK (principal_amount > 0),
    total_repayment_amount NUMERIC(12, 2) NOT NULL
        CHECK (total_repayment_amount > 0),
    monthly_emi_amount NUMERIC(12, 2) NOT NULL
        CHECK (monthly_emi_amount > 0),
    total_installments INTEGER NOT NULL
        CHECK (total_installments >= 1),
    loan_start_date DATE NOT NULL,
    next_emi_due_date DATE NOT NULL,

    CONSTRAINT pk_loan PRIMARY KEY (loan_id),
    CONSTRAINT ck_loan_singleton CHECK (loan_id = 1)
);

CREATE TABLE payment (
    payment_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    loan_id SMALLINT NOT NULL,
    payment_amount NUMERIC(12, 2) NOT NULL
        CHECK (payment_amount > 0),
    payment_date DATE NOT NULL,

    CONSTRAINT fk_payment_loan
        FOREIGN KEY (loan_id) REFERENCES loan (loan_id)
        ON DELETE RESTRICT
);
