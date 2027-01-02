# LoanTrack

LoanTrack is a simple, single-user application for tracking one personal loan and its completed EMI payments.

## V1 scope

V1 lets the user add, view, edit, and delete loan details; record completed EMI payments; and view payment history. Its dashboard summarizes the loan and repayment progress. Payment entry is blocked when completed payments equal total installments; payment amounts may differ from the monthly EMI. The next EMI due date is changed manually, and loan deletion is blocked while payment history exists. The application does not manage multiple loans or provide gold or car loan workflows, advanced interest calculations, prepayments, reports, notifications, or an automatic EMI schedule.

## Technology

- Frontend: React, Vite, npm, and Tailwind CSS
- Backend: Java 21, Spring Boot 4.2.1, and Maven Wrapper (Maven 3.10.2)
- Persistence: Spring Data JPA and PostgreSQL
- API: REST with JSON
- Deployment direction: Docker on AWS EC2

Use INR (₹) for monetary values. Display dates as DD-MM-YYYY. Use Java `BigDecimal` for monetary calculations and PostgreSQL `NUMERIC(12,2)` for monetary columns.

The backend scaffold is in `backend/`. Its application code currently consists only of the Spring Boot entry point and a database-independent WebMVC smoke test; loan and payment functionality has not been implemented. The frontend scaffold is in `frontend/` and contains only a minimal LoanTrack placeholder.

## Frontend setup

The React JavaScript frontend is initialized in `frontend/` with React 19.3.1, Vite 8.4.6, and Tailwind CSS 4.3.5. Install dependencies and build it from the repository root:

```sh
cd frontend && npm ci
cd frontend && npm run build
```

Start the development server with `cd frontend && npm run dev`. The frontend currently contains only a minimal LoanTrack placeholder; no product screens or backend API calls are implemented.

## Documentation

- [Agent and contributor guidance](AGENTS.md)
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical design](docs/TECHNICAL_DESIGN.md)
- [Database design](docs/DATABASE_DESIGN.md)
- [Development plan](docs/DEVELOPMENT_PLAN.md)

## Backend verification

The following commands were verified from the repository root:

```sh
cd backend && ./mvnw -version
cd backend && ./mvnw test
cd backend && ./mvnw package
```

Running the backend with `./mvnw spring-boot:run` requires PostgreSQL and the datasource environment variables described in the technical design.
