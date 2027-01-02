# Database design

## Scope and design goals

Persist one personal loan and its completed EMI payment history. The schema supports the approved single-loan V1 dashboard and does not introduce multiple-loan management, payment statuses, partial payments, or an automatic EMI schedule.

## Loan table

The `loan` table contains the eight approved loan fields and a structural primary key.

| Column | PostgreSQL type | Constraints |
|---|---|---|
| `loan_id` | `SMALLINT` | `NOT NULL`, `DEFAULT 1`, primary key, and constrained to `1` to allow only one loan row. |
| `loan_name` | `TEXT` | `NOT NULL`; no text length limit. |
| `lender_name` | `TEXT` | `NOT NULL`; no text length limit. |
| `principal_amount` | `NUMERIC(12,2)` | `NOT NULL`, greater than zero. |
| `total_repayment_amount` | `NUMERIC(12,2)` | `NOT NULL`, greater than zero. |
| `monthly_emi_amount` | `NUMERIC(12,2)` | `NOT NULL`, greater than zero. |
| `total_installments` | `INTEGER` | `NOT NULL`, at least `1`. |
| `loan_start_date` | `DATE` | `NOT NULL`. |
| `next_emi_due_date` | `DATE` | `NOT NULL`; updated manually by the user and not automatically changed when a payment is recorded. |

The `loan_id` is a structural key, not an additional user-entered product field.

## Payment table

The `payment` table stores one row per completed EMI.

| Column | PostgreSQL type | Constraints |
|---|---|---|
| `payment_id` | `BIGINT GENERATED ALWAYS AS IDENTITY` | Primary key. |
| `loan_id` | `SMALLINT` | `NOT NULL`; foreign key to `loan.loan_id` with `ON DELETE RESTRICT`. |
| `payment_amount` | `NUMERIC(12,2)` | `NOT NULL`, greater than zero. |
| `payment_date` | `DATE` | `NOT NULL`. |

Every payment belongs to the loan and represents one completed EMI. There is no payment status column, partial-payment support, or installment-number field. The schema does not constrain payment amount to equal monthly EMI.

## Relationships and deletion behavior

The relationship is one loan to zero or more payment records; each payment references that loan through `payment.loan_id`. Loan deletion is blocked while payment records exist. The foreign key uses `ON DELETE RESTRICT`; payment history is not cascade-deleted.

The foreign-key relationship and its restrictive deletion behavior are part of the approved schema.

## Types and validation

- Monetary columns use PostgreSQL `NUMERIC(12,2)`; monetary calculations use Java `BigDecimal`.
- Monetary amounts must be greater than zero.
- Dates use PostgreSQL `DATE` and display as DD-MM-YYYY.
- `total_installments` must be at least `1`.
- Reject a payment greater than current remaining payable. This cross-table rule is an application-level responsibility.
- Editing total repayment must not make remaining payable negative. This cross-table rule is also an application-level responsibility.
- Block recording a payment when the count of completed payment records is already equal to `total_installments`. Enforce this cross-table rule in backend application logic.
- A payment amount may differ from `monthly_emi_amount`; no equality constraint is applied.
- The next EMI due date is updated manually. Recording a payment does not automatically change it; no schedule or date-update trigger is used.
- Reject loan deletion in the application when payment records exist; the foreign key also prevents deletion through `ON DELETE RESTRICT`.

## Dashboard calculations

Dashboard values are derived from the loan row and its associated payment rows:

- Total loan amount = `loan.principal_amount`.
- Total repayment amount = `loan.total_repayment_amount`.
- Total paid = sum of recorded completed `payment.payment_amount` values.
- Remaining payable = total repayment amount minus total paid.
- EMIs paid = count of payment rows.
- EMIs remaining = total installments minus the payment-row count.
- Backend application logic prevents recording another payment when the completed payment count is already equal to total installments.

The application must enforce payment and loan-edit validation so remaining payable does not become negative.

Example query:

```sql
SELECT
    l.principal_amount AS total_loan_amount,
    l.total_repayment_amount,
    COALESCE(SUM(p.payment_amount), 0.00::NUMERIC(12, 2)) AS total_paid,
    l.total_repayment_amount
        - COALESCE(SUM(p.payment_amount), 0.00::NUMERIC(12, 2))
        AS remaining_payable,
    COUNT(p.payment_id) AS emis_paid,
    l.total_installments - COUNT(p.payment_id) AS emis_remaining
FROM loan AS l
LEFT JOIN payment AS p
    ON p.loan_id = l.loan_id
GROUP BY
    l.loan_id,
    l.principal_amount,
    l.total_repayment_amount,
    l.total_installments;
```

## Applied schema DDL

This approved schema was applied to the local PostgreSQL 16.16 database `loantrack` from `database/schema.sql`. That script first sets the role to `loantrack_app`; both tables are owned by that application role. The database was verified to contain the two approved tables and no loan or payment rows. The payment foreign key uses the approved restrictive deletion rule.

```sql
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
```

## Open implementation questions

There are no unresolved database decisions from the previously listed V1 implementation questions.
