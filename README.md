# LoanTrack

LoanTrack is a simple, single-user application for tracking one personal loan and its completed EMI payments.

## V1 scope

V1 lets the user add, view, edit, and delete loan details; record completed EMI payments; and view payment history. Its dashboard summarizes the loan and repayment progress. The application does not manage multiple loans or provide gold or car loan workflows, advanced interest calculations, prepayments, reports, notifications, or an automatic EMI schedule.

## Technology

- Frontend: React, Vite, npm, and Tailwind CSS
- Backend: Java 21, Spring Boot, and Maven
- Persistence: Spring Data JPA and PostgreSQL
- API: REST with JSON
- Deployment direction: Docker on AWS EC2

Use INR (₹) for monetary values. Display dates as DD-MM-YYYY. Use Java `BigDecimal` for monetary calculations and PostgreSQL `NUMERIC(12,2)` for monetary columns.

Compatible stable dependency versions will be selected and recorded when the applications are initialized. This documentation foundation does not include application code or setup commands that have not yet been verified.

## Documentation

- [Agent and contributor guidance](AGENTS.md)
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical design](docs/TECHNICAL_DESIGN.md)
- [Database design](docs/DATABASE_DESIGN.md)
- [Development plan](docs/DEVELOPMENT_PLAN.md)
