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

`backend/src/main/resources/application.yml` contains non-secret configuration and reads connection settings from `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`. Hibernate uses `ddl-auto=validate`; it does not create or update tables. The application has not connected to PostgreSQL. The payment foreign-key deletion behavior remains unresolved, so no database schema has been applied.

The initial test uses a WebMVC test slice, which does not start the JPA application context or require PostgreSQL. JPA/database-backed tests and running the full application require PostgreSQL and must wait until it is available.

## Verified backend commands

These commands were executed from `backend/`:

| Command | Result |
|---|---|
| `java -version` | OpenJDK 21.0.13.1 |
| `./mvnw -version` | Maven Wrapper 3.3.4; Maven 3.10.2; Java 21.0.13.1 |
| `./mvnw test` | Success; 1 WebMVC slice test, no database connection |
| `./mvnw package` | Success; 1 WebMVC slice test, no database connection |
| `./mvnw dependency:tree -Dincludes=org.postgresql:postgresql,org.hibernate.orm:hibernate-core,org.junit.jupiter:junit-jupiter,org.mockito:mockito-core` | Success; PostgreSQL JDBC 42.7.15, Hibernate 7.4.18.Final, JUnit Jupiter 6.1.3, Mockito 5.24.0 |
| `./mvnw dependency:tree -Dincludes=org.springframework.data:spring-data-jpa,org.hibernate.validator:hibernate-validator` | Success; Spring Data JPA 4.2.1 and Hibernate Validator 9.1.6.Final |

The successful test and package commands are database-independent in this scaffold because the only test is the WebMVC slice smoke test. No full JPA context is started.

`./mvnw spring-boot:run` is not verified and requires a running PostgreSQL database plus the datasource environment variables. No database-dependent test command has been run.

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

The backend is initialized with Java 21, Spring Boot 4.2.1, and Maven Wrapper 3.3.4 using Maven 3.10.2. Spring Boot manages its starters and transitive dependency versions; the resolved versions are recorded above. Frontend versions remain to be recorded when the frontend is initialized.

## Open implementation questions

The following implementation details remain open:

1. **Installment-count limit:** Whether payment entry is blocked once recorded EMIs reach the total installment count.
2. **Next EMI due date updates:** Whether the next due date is updated manually or changed in some way after a payment is recorded; no automatic recurring schedule is included.
3. **Loan deletion with payment history:** How associated payment records are handled when loan details are deleted.
4. **Payment amount and monthly EMI:** Whether a payment must equal the monthly EMI amount. No equality constraint is included.
5. **Remaining setup choices:** Frontend versions and any setup/test commands not yet verified.
