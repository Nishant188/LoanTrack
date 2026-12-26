# Development plan

## Scope

Implement only the approved LoanTrack V1: a single-user personal loan tracker with one loan, completed EMI payment records, payment history, and the specified dashboard calculations. This plan does not include application code or scaffolding.

## Repository setup

When Git is initialized, use `main` as the initial branch and do not configure a remote yet. Git initialization and commits are separate from creating this documentation foundation.

## Milestones

### 1. Documentation foundation

Review and maintain the project overview, contributor guidance, product requirements, technical design, database design, development plan, and ignore rules. Keep the documented scope, calculations, and validation consistent.

### 2. Application initialization

When separately proceeding with application work, initialize the agreed React + Vite + npm + Tailwind CSS frontend and Java 21 + Spring Boot + Maven backend. Select compatible stable versions and record them at initialization. This milestone is future application work, not part of creating this documentation foundation.

### 3. Persistence

Implement storage for the loan and its associated completed EMI payments using Spring Data JPA and PostgreSQL. Use `NUMERIC(12,2)` for monetary columns and Java `BigDecimal` for monetary calculations.

### 4. Loan and payment workflows

Implement the agreed loan add, view, edit, and delete capabilities, completed EMI entry, and payment history through REST APIs using JSON. Apply positive-amount validation and reject payments above remaining payable. Resolve the open loan-deletion and installment-count questions before implementing affected behavior.

### 5. Dashboard

Implement the agreed dashboard values and formulas. Confirm the next-due-date update behavior before implementing any behavior beyond storing and displaying that date. Do not add an automatic EMI calendar.

### 6. Deployment

Package the approved application components with Docker and deploy in the agreed AWS EC2 direction. Document verified commands and environment-specific setup after implementation decisions are made.

## Validation and completion

For each milestone, use project-defined checks that exist and have been verified. Keep validation aligned with the requirements: positive monetary amounts, the payment-over-remaining limit, dashboard formulas, and confirmed deletion behavior. Add actual build and test commands after application initialization rather than documenting unverified commands.

## Out of scope

Do not add gold or car loans, multiple-loan management, advanced interest calculations, prepayments, reports, notifications, payment-status workflows, partial payments, or automatic EMI scheduling.

## Open implementation questions

Resolve these before implementing affected behavior:

1. **Installment-count limit:** Whether another payment is blocked after the completed EMI count reaches total installments.
2. **Next EMI due date updates:** Whether the stored date changes manually or in some way after a recorded payment; no automatic recurring schedule.
3. **Loan deletion with payment history:** Whether associated payments are deleted, deletion is blocked, or another handling is chosen.
4. **Setup-time choices:** Exact compatible stable dependency versions and verified setup/test commands, recorded when the applications are initialized.
