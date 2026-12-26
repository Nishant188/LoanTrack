# Database design

## Scope and design goals

Persist the details for one personal loan and its completed EMI payment history. Keep the model small and support the V1 dashboard calculations. Multiple-loan management and an automatic EMI calendar are outside this design.

## Loan data

The loan record contains:

- Loan name
- Lender name
- Principal amount
- Total repayment amount
- Monthly EMI amount
- Total installments
- Loan start date
- Next EMI due date

The next EMI due date is a stored loan value. V1 does not generate recurring installments or automatically build an EMI schedule.

## Payment data

Each payment record contains:

- Payment amount
- Payment date
- Association with the loan

Each record represents one completed EMI. Only completed payments are recorded; there is no payment status column or pending, failed, or overdue workflow. Partial payments are not supported.

## Types and constraints

- Monetary columns use PostgreSQL `NUMERIC(12,2)`.
- Monetary amounts must be greater than zero.
- Use Java `BigDecimal` for monetary calculations.
- Display monetary values in INR (₹).
- Display dates in DD-MM-YYYY format.
- Reject a payment greater than the current remaining payable amount.

## Relationships and dashboard calculations

Payment records are associated with the loan. The application derives dashboard values from the loan and its recorded payments:

- Total paid is the sum of recorded completed payment amounts.
- Remaining payable is total repayment amount minus total paid and must not become negative.
- EMIs paid is the count of recorded completed EMI payments.
- EMIs remaining is total installments minus completed EMI payments.

These are derived values; this design does not introduce separate reporting or financial-calculation features.

## Open implementation questions

The following details remain undecided:

1. **Installment-count limit:** Whether to block additional payment records when completed EMI count reaches total installments.
2. **Next EMI due date updates:** Whether to update the stored date manually or in some way after recording a payment. An automatic recurring schedule is excluded.
3. **Loan deletion with payment history:** Whether deleting loan details also deletes the associated payment records, is blocked, or is handled another way.
4. **Setup-time choices:** Exact compatible stable dependency versions and verified setup/test commands, to be recorded when the applications are initialized.
