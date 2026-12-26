# LoanTrack contributor guidance

## Project context

LoanTrack V1 is a simple, single-user personal loan tracker for one loan. Read the product requirements and the relevant design documents before changing application behavior.

## Scope boundaries

Preserve the approved V1 scope:

- Users can add, view, edit, and delete the loan details.
- Users can record completed EMI payments and view payment history.
- The dashboard presents the loan amount, total repayment, total paid, remaining payable, and EMI progress.

Do not add multiple-loan management, gold or car loan workflows, advanced interest calculations, prepayments, reports, notifications, pending/failed/overdue payment workflows, or an automatic EMI calendar.

## Technology and data conventions

- Frontend: React, Vite, npm, and Tailwind CSS.
- Backend: Java 21, Spring Boot, and Maven.
- Persistence: Spring Data JPA with PostgreSQL.
- API: REST with JSON.
- Deployment direction: Docker on AWS EC2.
- Currency: INR (₹); display dates as DD-MM-YYYY.
- Use Java `BigDecimal` for monetary calculations and PostgreSQL `NUMERIC(12,2)` for monetary columns.
- Monetary amounts must be greater than zero. Reject a payment greater than the remaining payable.

## Requirements and validation

Keep documented calculations and validation rules consistent across the product, technical, and database documents. Do not silently resolve questions listed as open in those documents.

Use project-defined build, test, and formatting commands once they exist. Add or update focused validation for behavior changes. Exact commands and dependency versions are to be recorded when the applications are initialized; do not treat unverified commands as established project instructions.

## AI Agent Development Workflow

1. Review the relevant requirements and design documents before making changes.
2. Keep changes focused on the requested task and within the approved V1 scope.
3. Do not silently resolve documented open questions or introduce unapproved features.
4. Use existing project conventions and verified tooling; validate changes with relevant project checks when available.
5. Summarize the files changed, the validation performed, and any remaining limitations.
