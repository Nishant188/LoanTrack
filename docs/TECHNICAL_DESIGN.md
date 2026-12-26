# Technical design

## Design goals

Keep the V1 architecture simple and understandable. It supports one user's personal loan details, completed EMI payment history, and the required dashboard values without introducing services or workflows outside the agreed scope.

## Technology stack

### Frontend

- React provides the user interface.
- Vite provides the frontend development and build tooling.
- npm manages frontend packages and scripts.
- Tailwind CSS provides utility-based styling.

### Backend

- Java 21 and Spring Boot provide the backend application.
- Maven manages the Java build.
- Spring Data JPA provides persistence access through JPA.
- REST APIs with JSON connect the frontend and backend.

### Database and deployment

- PostgreSQL stores loan and payment data.
- Docker packages the application components for deployment.
- AWS EC2 is the agreed deployment direction.

## Request and data flow

The frontend sends JSON requests to the backend's REST API. The backend applies the product's validation and calculation rules, uses Spring Data JPA to access PostgreSQL, and returns JSON responses to the frontend. Keep the implementation to the components needed for the single-loan V1; detailed endpoint definitions are not part of this foundation.

## Data and display conventions

- Currency: INR (₹).
- Display dates in DD-MM-YYYY format.
- Use Java `BigDecimal` for monetary calculations.
- Store monetary columns as PostgreSQL `NUMERIC(12,2)`.
- Monetary values must be greater than zero.
- Reject a payment greater than the remaining payable amount so remaining payable cannot become negative.

## Calculation and validation behavior

The backend applies the product rules when calculating dashboard values and recording or deleting payments:

- Total loan amount is the principal amount.
- Total paid = sum of all recorded completed payments.
- Remaining payable = total repayment amount minus total paid.
- EMIs paid = count of recorded completed EMI payments.
- EMIs remaining = total installments minus completed EMI payments.
- A payment deletion requires confirmation and recalculates the dashboard values.

## Version policy

Select compatible stable versions of the agreed technologies when initializing the applications and record the exact versions at that time. Do not prematurely constrain requirements to specific dependency versions.

## Open implementation questions

The following implementation details remain open:

1. **Installment-count limit:** Whether payment entry is blocked once recorded EMIs reach the total installment count.
2. **Next EMI due date updates:** Whether the next due date is updated manually or changed in some way after a payment is recorded; no automatic recurring schedule is included.
3. **Loan deletion with payment history:** How associated payment records are handled when loan details are deleted.
4. **Setup-time choices:** Exact compatible stable dependency versions and verified setup/test commands, to be recorded when applications are initialized.
