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
Loan deletion is blocked while any payment records exist; payment history is never cascade-deleted.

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

The next EMI due date is stored for the loan and updated manually by the user. Recording a payment does not automatically change this date. V1 does not generate a recurring EMI calendar or schedule.

## EMI payments

Each payment record represents one completed EMI and is associated with the loan. The user records:

- Payment amount
- Payment date

Only payments that have actually been completed are recorded. A payment status field and pending, failed, and overdue workflows are not part of V1. Partial payments are not supported.
The payment amount may differ from the loan's monthly EMI amount.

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
- Block recording a payment when the number of completed payments is already equal to total installments. Enforce this in backend application logic.
- A payment amount does not have to equal the monthly EMI amount.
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

There are no unresolved V1 implementation questions from the previously listed decisions. Dependency versions and verified setup commands are recorded in the technical design.
