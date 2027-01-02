# Technical design

## Design goals

Keep the V1 architecture simple and understandable. It supports one user's personal loan details, completed EMI payment history, and the required dashboard values without introducing services or workflows outside the agreed scope.

## Technology stack

### Frontend

- React 19.3.1 and React DOM 19.3.1 provide the browser UI.
- Vite 8.4.6 and `@vitejs/plugin-react` 6.4.0 provide frontend development, React refresh, and production builds.
- npm 11.21.3 manages frontend packages and scripts; `package-lock.json` records the exact dependency tree.
- Tailwind CSS 4.3.5 is integrated through `@tailwindcss/vite` 4.3.5.
- Node.js 26.15.1 LTS is the verified runtime. Vite and Tailwind are configured as development dependencies; React and React DOM are runtime dependencies.

The scaffold is under `frontend/`. `src/App.jsx` is a minimal LoanTrack placeholder. It has no product pages, business logic, or API calls. Tailwind is loaded from `src/index.css` and enabled through the Vite plugin. No frontend test runner is included.

Verified frontend commands, run from `frontend/`:

| Command | Result |
|---|---|
| `node --version` | `v26.15.1` |
| `npm --version` | `11.21.3` |
| `npm ci` | Success |
| `npm run build` | Success; production assets generated |
| `npm run dev -- --host 127.0.0.1` | Server started; `curl --fail --silent --show-error http://127.0.0.1:5173/` returned the LoanTrack HTML |

### Backend

- Java 21 and Spring Boot 4.2.1 provide the backend application.
- Maven Wrapper 3.3.4 runs Maven 3.10.2 and manages the Java build.
- Spring Data JPA provides persistence access through JPA.
- REST APIs with JSON connect the frontend and backend.

### Database and deployment

- PostgreSQL stores loan and payment data.
- Docker packages the application components for deployment.
- AWS EC2 is the agreed deployment direction.

## Request and data flow

The frontend sends JSON requests to the backend's REST API. The backend applies the product's validation and calculation rules, uses Spring Data JPA to access PostgreSQL, and returns JSON responses to the frontend. Keep the implementation to the components needed for the single-loan V1; detailed endpoint definitions are not part of this foundation.

## Backend initialization

The initial backend scaffold is under `backend/`, with `com.loantrack.LoanTrackApplication` as its Spring Boot entry point. It contains no loan or payment entities, repositories, controllers, services, or business logic yet.

The Maven project uses the Spring Boot 4.2.1 parent and dependency management. Its direct runtime starters are:

- `spring-boot-starter-webmvc` 4.2.1 for Spring MVC REST and JSON.
- `spring-boot-starter-data-jpa` 4.2.1, resolving Spring Data JPA 4.2.1 and Hibernate 7.4.18.Final.
- `spring-boot-starter-validation` 4.2.1, resolving Hibernate Validator 9.1.6.Final for Bean Validation.
- `org.postgresql:postgresql` 42.7.15 at runtime.

The generated test dependencies are Spring Boot 4.2.1's focused `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, and `spring-boot-starter-validation-test`. They provide Boot's general test support transitively, including JUnit Jupiter 6.1.3 and Mockito 5.24.0. The versions are managed by Spring Boot; no separate overrides are configured.

## PostgreSQL configuration

`backend/src/main/resources/application.yml` contains non-secret configuration and reads connection settings from `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`. Local credentials are kept outside the repository in a private environment file. The local PostgreSQL server is version 16.16; the `loantrack` database and `loantrack_app` user are configured, and the approved schema is applied from `database/schema.sql`. Both tables are owned by `loantrack_app`; loan deletion is restricted while payment records exist.

Hibernate remains configured with `ddl-auto=validate`; it does not create or update tables. The database-gated `PostgresConnectionIntegrationTest` starts the Spring Boot/JPA context and checks JDBC connectivity, current database, current user, and the configured validation mode. It is enabled only when `LOANTRACK_DB_INTEGRATION=true`; it performs no writes. `pg_dump --schema-only` snapshots taken before and after the integration test matched after normalizing pg_dump's per-run `\restrict` token.

The backend currently has no Loan or Payment entities. Hibernate therefore starts with no mapped loan/payment tables to validate, so this integration verifies database connectivity and application startup but cannot yet compare entity mappings with the existing schema. The existing WebMVC test remains database-independent.

## Verified backend commands

These commands were executed from `backend/`:

| Command | Result |
|---|---|
| `java -version` | OpenJDK 21.0.13.1 |
| `./mvnw -version` | Maven Wrapper 3.3.4; Maven 3.10.2; Java 21.0.13.1 |
| `./mvnw test` with datasource variables and integration flag unset | Success; WebMVC test passed and PostgreSQL integration test skipped |
| `LOANTRACK_DB_INTEGRATION=true ./mvnw -Dtest=PostgresConnectionIntegrationTest test` with private datasource environment loaded | Success; Spring Boot/JPA context started and JDBC assertions passed for PostgreSQL 16.16, database `loantrack`, user `loantrack_app` |
| `./mvnw spring-boot:run` with private datasource environment loaded | Success; Spring Boot/JPA and Tomcat started on port 8080; process stopped after verification |
| `./mvnw package` | Success; 1 WebMVC slice test, no database connection |
| `./mvnw dependency:tree -Dincludes=org.postgresql:postgresql,org.hibernate.orm:hibernate-core,org.junit.jupiter:junit-jupiter,org.mockito:mockito-core` | Success; PostgreSQL JDBC 42.7.15, Hibernate 7.4.18.Final, JUnit Jupiter 6.1.3, Mockito 5.24.0 |
| `./mvnw dependency:tree -Dincludes=org.springframework.data:spring-data-jpa,org.hibernate.validator:hibernate-validator` | Success; Spring Data JPA 4.2.1 and Hibernate Validator 9.1.6.Final |

The ordinary test suite remains database-independent: when the integration flag and datasource variables are unset, the WebMVC test runs and the PostgreSQL integration test is skipped. The focused integration test and application startup require the local PostgreSQL service and private datasource environment variables.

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
- Block recording a payment when the number of completed payments is already equal to total installments. Enforce this in backend application logic.
- Payment amount may differ from monthly EMI amount; no equality check is applied.
- Recording a payment does not automatically change the next EMI due date. The user updates that date manually.
- Block loan deletion when payment history exists. Do not cascade-delete payments; use the restrictive foreign-key rule.
- A payment deletion requires confirmation and recalculates the dashboard values.

## Version policy

The backend is initialized with Java 21, Spring Boot 4.2.1, and Maven Wrapper 3.3.4 using Maven 3.10.2. Spring Boot manages its starters and transitive dependency versions; the resolved versions are recorded above. The frontend uses the exact versions recorded above and its `package-lock.json` for reproducible installs.

## Open implementation questions

There are no unresolved V1 implementation questions from the previously listed decisions.
