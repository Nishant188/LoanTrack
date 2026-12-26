# Product requirements

## Product overview

LoanTrack is a simple, single-user application for tracking one personal loan and its completed EMI payments. V1 uses manually entered loan and payment values; it does not calculate advanced interest or create an automatic EMI schedule.

## V1 scope

The user can:

- Add, view, edit, and delete loan details.
- Record completed EMI payments associated with the loan.
- View payment history.
- View a dashboard with loan and repayment progress.

V1 is limited to one personal loan. Multiple-loan management is not included.

## Loan details

The loan has these fields:

- Loan name
- Lender name
- Principal amount
- Total repayment amount
- Monthly EMI amount
- Total installments
- Loan start date
- Next EMI due date

The next EMI due date is stored for the loan. V1 does not generate a recurring EMI calendar or schedule.

## EMI payments

Each payment record represents one completed EMI and is associated with the loan. The user records:

- Payment amount
- Payment date

Only payments that have actually been completed are recorded. A payment status field and pending, failed, and overdue workflows are not part of V1. Partial payments are not supported.

## Dashboard and calculations

The dashboard displays the loan amount, total repayment, total paid, remaining payable, and EMI progress.

- Total loan amount is the loan's principal amount.
- Total paid = sum of all recorded completed payments.
- Remaining payable = total repayment amount minus total paid.
- EMIs paid = count of recorded completed EMI payments.
- EMIs remaining = total installments minus completed EMI payments.

The dashboard values are recalculated when relevant loan or payment data changes. A payment deletion requires user confirmation and recalculates the dashboard values.

## Validation and display conventions

- Monetary amounts must be greater than zero.
- Monetary values use INR (₹).
- Monetary calculations use Java `BigDecimal`.
- Monetary database columns use PostgreSQL `NUMERIC(12,2)`.
- A payment must not exceed the remaining payable amount. Reject a payment that would cause remaining payable to become negative.
- Display dates in DD-MM-YYYY format.

## Out of scope

V1 does not include:

- Gold loans or car loans.
- Multiple-loan management.
- Advanced interest calculations.
- Prepayments.
- Reports.
- Notifications.
- An automatic EMI calendar or recurring schedule.
- Payment status tracking or pending, failed, or overdue payment workflows.
- Partial payments.

## Open implementation questions

The following implementation details remain undecided and must not be assumed:

1. **Installment-count limit:** Whether payment entry is blocked once the recorded EMI count reaches the total installments. The separate amount-based overpayment limit is defined.
2. **Next EMI due date updates:** Whether the date is changed manually or updated in some way after recording a payment. An automatic recurring schedule is excluded.
3. **Loan deletion with payment history:** Whether deleting a loan also deletes its associated payment records, is blocked, or is handled another way.
4. **Setup-time choices:** Exact compatible stable dependency versions and verified setup/test commands. These will be recorded when the applications are initialized.
