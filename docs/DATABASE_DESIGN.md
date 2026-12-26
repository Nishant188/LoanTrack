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
| `next_emi_due_date` | `DATE` | `NOT NULL`; update behavior remains unresolved. |

The `loan_id` is a structural key, not an additional user-entered product field.

## Payment table

The `payment` table stores one row per completed EMI.

| Column | PostgreSQL type | Constraints |
|---|---|---|
| `payment_id` | `BIGINT GENERATED ALWAYS AS IDENTITY` | Primary key. |
| `loan_id` | `SMALLINT` | `NOT NULL`; foreign key to `loan.loan_id`. The foreign-key deletion action remains unresolved. |
| `payment_amount` | `NUMERIC(12,2)` | `NOT NULL`, greater than zero. |
| `payment_date` | `DATE` | `NOT NULL`. |

Every payment belongs to the loan and represents one completed EMI. There is no payment status column, partial-payment support, or installment-number field. The schema does not constrain payment amount to equal monthly EMI.

## Relationships and deletion behavior

The relationship is one loan to zero or more payment records; each payment references that loan through `payment.loan_id`.

The foreign-key relationship is required. Its `ON DELETE` behavior is intentionally not specified because the handling of loan deletion when payment history exists remains an open question. The DDL below marks the foreign-key clause as a placeholder; it must be completed after that behavior is approved.

## Types and validation

- Monetary columns use PostgreSQL `NUMERIC(12,2)`; monetary calculations use Java `BigDecimal`.
- Monetary amounts must be greater than zero.
- Dates use PostgreSQL `DATE` and display as DD-MM-YYYY.
- `total_installments` must be at least `1`.
- Reject a payment greater than current remaining payable. This cross-table rule is an application-level responsibility.
- Editing total repayment must not make remaining payable negative. This cross-table rule is also an application-level responsibility.
- Whether payment entry is limited by the number of installments remains unresolved; no installment-count constraint is proposed.
- Whether payment amount must equal monthly EMI remains unresolved; no equality constraint is proposed.
- The next EMI due date is stored, but its update behavior remains unresolved. No automatic schedule or date-update trigger is proposed.

## Dashboard calculations

Dashboard values are derived from the loan row and its associated payment rows:

- Total loan amount = `loan.principal_amount`.
- Total repayment amount = `loan.total_repayment_amount`.
- Total paid = sum of recorded completed `payment.payment_amount` values.
- Remaining payable = total repayment amount minus total paid.
- EMIs paid = count of payment rows.
- EMIs remaining = total installments minus the payment-row count.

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

## Example DDL for review

This DDL is illustrative and has not been executed. The payment-to-loan foreign-key relationship is required, but its deletion action must be approved before the placeholder can be replaced and the DDL finalized.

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
    payment_date DATE NOT NULL
);

-- Required relationship; do not finalize or execute until the ON DELETE
-- behavior is approved:
-- ALTER TABLE payment
--     ADD CONSTRAINT fk_payment_loan
--     FOREIGN KEY (loan_id) REFERENCES loan (loan_id)
--     ON DELETE <UNRESOLVED>;
```

## Open implementation questions

The following decisions remain unresolved:

1. **Installment-count limit:** Whether payment entry is blocked once the recorded EMI count reaches total installments.
2. **Next EMI due date updates:** Whether the date is changed manually or updated in some way after recording a payment. An automatic schedule remains excluded.
3. **Loan deletion with payment history:** How associated payment records are handled when loan details are deleted; the foreign-key `ON DELETE` action depends on this decision.
4. **Payment amount and monthly EMI:** Whether a payment must equal the monthly EMI amount. No equality constraint is included.
5. **Setup-time choices:** Exact compatible stable dependency versions and verified setup/test commands, to be recorded when applications are initialized.
