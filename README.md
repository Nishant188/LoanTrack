# LoanTrack — Full-Stack Application & End-to-End DevOps/DevSecOps Learning Project

A production-style personal loan tracking application that will be developed, containerized, automated, secured, deployed, and monitored using modern development and DevOps practices.

LoanTrack combines a deliberately small, single-user full-stack application with a practical portfolio journey through the software delivery lifecycle. The application is not a microservices system: V1 is designed around one backend application. Java and Spring Boot are a familiar starting point, and the delivery, automation, infrastructure, and operational skills developed here are transferable to microservice-based environments.

## Why am I building LoanTrack?

I previously worked at Wipro in a Java and Spring Boot environment on a telecom connectivity project. I chose Java 21 and Spring Boot because I already have professional exposure to this ecosystem.

I want to build an actual application and understand the complete software delivery lifecycle rather than learning DevOps tools only through isolated tutorials. My primary career objective is to get a job as a **DevOps Engineer**, with **DevSecOps Engineer** as my secondary target. Platform Engineering is supporting knowledge, not my exclusive career target.

Through LoanTrack, I aim to develop practical skills in application development, automation, cloud infrastructure, containerization, orchestration, security, monitoring, and troubleshooting.

## LoanTrack V1

V1 is a single-user tracker for one personal loan. The user can add, view, edit, and delete loan details; record completed EMI payments; view payment history; and see a dashboard with the principal amount, total repayment, total paid, remaining payable, and EMI progress.

The approved calculations and rules are:

- Total paid is the sum of recorded completed payments.
- Remaining payable is total repayment minus total paid.
- EMIs paid and remaining are based on the count of completed EMI payments and total installments.
- Block payment entry when the number of completed payments has reached the installment limit; enforce this in backend application logic.
- Payment amounts may differ from the monthly EMI, must be positive, and cannot exceed remaining payable.
- The next EMI due date is updated manually; recording a payment does not change it.
- Loan deletion is blocked while payment history exists; payment history is not cascade-deleted.
- Monetary calculations use Java `BigDecimal`; monetary database columns use PostgreSQL `NUMERIC(12,2)`.
- Currency is INR (₹), and dates are displayed as DD-MM-YYYY.

V1 does not include multiple loans, gold or car loan workflows, advanced interest calculations, prepayments, reports, notifications, payment-status workflows, partial payments, or an automatic EMI calendar.

## Current implementation

The repository contains the initial application scaffolds and PostgreSQL schema, not a completed loan tracking application:

- **Backend:** Java 21 and Spring Boot 4.2.1 are initialized in `backend/`. The PostgreSQL connection integration test is environment-gated and read-only. Loan and Payment entities, repositories, controllers, APIs, product workflows, and dashboard logic have not been implemented.
- **Frontend:** React and Vite are initialized in `frontend/`, with Tailwind CSS configured. The app is only a minimal LoanTrack placeholder; there are no product screens, forms, business logic, or API calls.
- **Database:** The approved PostgreSQL loan and payment schema is in `database/schema.sql`. Hibernate uses `ddl-auto=validate`; database schema creation is not delegated to Hibernate.
- **DevOps / DevSecOps platform:** Containerization, CI/CD, AWS infrastructure, orchestration, security scanning, and monitoring described below are future learning and implementation activities. They are not currently configured or deployed.

## Why this technology stack?

| Technology | Why it is selected | Current status |
|---|---|---|
| Java 21 + Spring Boot | Enterprise-style backend development, building on my Wipro experience | Backend scaffold initialized |
| React + Vite | Modern frontend development with a fast local feedback loop | Minimal frontend scaffold initialized |
| Tailwind CSS | Utility-first styling for the frontend | Configured; no product UI yet |
| PostgreSQL | Relational database and persistence management | Approved schema applied locally |
| Docker | Application containerization | Planned |
| Docker Compose | Local multi-container development environment | Planned |
| Jenkins / GitHub Actions | CI/CD automation for building, testing, and delivery | Tools and pipeline not yet selected or configured |
| AWS | Cloud infrastructure and deployment | Planned; no cloud resources provisioned |
| Terraform | Infrastructure as Code for repeatable infrastructure | Planned |
| Kubernetes / AWS EKS | Container orchestration and managed Kubernetes | Planned; EKS remains subject to cost and feasibility checks |
| Helm | Kubernetes application packaging and configuration | Planned |
| SonarQube / SonarCloud | Code quality and static analysis | Planned |
| Trivy | Container and vulnerability scanning | Planned |
| Prometheus + Grafana | Monitoring and observability | Planned |

## DevOps and DevSecOps learning objectives

1. **Linux administration and troubleshooting** — work confidently with the operating system and diagnose issues.
2. **Git and GitHub workflows** — practice version control, collaboration, and repository workflows.
3. **Application development and automated testing** — build the application incrementally and verify behavior with tests.
4. **Docker and Docker Compose** — package the application and run its local components together.
5. **CI/CD with Jenkins and GitHub Actions** — automate build, test, quality, and delivery steps; evaluate these tools as the project evolves.
6. **AWS cloud infrastructure** — learn the cloud services and operational practices needed for deployment.
7. **Terraform and Infrastructure as Code** — provision and maintain infrastructure through version-controlled definitions.
8. **Kubernetes and Helm** — deploy, configure, and operate containerized applications.
9. **DevSecOps** — integrate code quality, dependency scanning, image scanning, secrets management, and secure development practices.
10. **Monitoring, logging, alerting, and troubleshooting** — observe application and infrastructure behavior and investigate problems.
11. **Production operations, backup, and recovery** — learn operational readiness, data protection, and recovery practices.

Security will be integrated progressively into development and the software delivery pipeline, rather than treated only as a final phase.

## Project roadmap

These are planned phases; their inclusion does not mean the corresponding tools or infrastructure have already been implemented.

1. **Phase 1: Application Development** — complete the approved single-loan V1 application and its tests.
2. **Phase 2: Containerization** — package the application and establish a local multi-container workflow.
3. **Phase 3: CI/CD Automation** — automate verification and delivery using an evaluated CI/CD option.
4. **Phase 4: AWS Infrastructure and Terraform** — plan and provision cloud infrastructure as code.
5. **Phase 5: Kubernetes and Helm** — package and operate the application on Kubernetes.
6. **Phase 6: Monitoring and Observability** — add the planned monitoring and observability capabilities.
7. **Phase 7: DevSecOps** — deepen and verify security controls across the delivery lifecycle; security practices will already be integrated progressively in earlier phases.
8. **Phase 8: Production-Style Deployment** — bring the delivery and operational practices together for a production-style deployment.

The final deployment target is **AWS EKS**, subject to cost and feasibility checks.

## Future Target Architecture

The following is a future learning target, not the current implementation:

**Developer → GitHub → CI/CD Pipeline → Build and Test → Code Quality and Security Scanning → Docker Image → AWS ECR → Terraform-managed AWS Infrastructure → Kubernetes/EKS → Frontend, Backend and PostgreSQL → Prometheus/Grafana**

![LoanTrack end-to-end DevOps and DevSecOps learning roadmap and target AWS architecture](docs/images/loantrack-platform-engineering-vision.png)

## Local development

### Frontend

The React JavaScript scaffold uses React 19.3.1, Vite 8.4.6, and Tailwind CSS 4.3.5. Run from the repository root:

```sh
cd frontend && npm ci
cd frontend && npm run build
cd frontend && npm run dev
```

The development server currently serves only the LoanTrack placeholder. No backend API calls are implemented.

### Backend

The backend uses Java 21, Spring Boot 4.2.1, and Maven Wrapper 3.3.4 (Maven 3.10.2). The following commands were verified from the repository root:

```sh
cd backend && ./mvnw -version
cd backend && ./mvnw test
cd backend && ./mvnw package
```

The ordinary test suite is database-independent. The focused PostgreSQL integration test and application startup require PostgreSQL and private datasource environment variables; see the [technical design](docs/TECHNICAL_DESIGN.md). Do not place credentials in source code or Git.

## Project documentation

- [Agent and contributor guidance](AGENTS.md)
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [Technical design](docs/TECHNICAL_DESIGN.md)
- [Database design](docs/DATABASE_DESIGN.md)
- [Development plan](docs/DEVELOPMENT_PLAN.md)
- [PostgreSQL schema](database/schema.sql)

## Career objective

My ultimate goal is to become a job-ready DevOps Engineer with strong DevSecOps capabilities. LoanTrack will serve as my practical portfolio project, demonstrating my ability to take an application from source code through automated testing, containerization, infrastructure provisioning, secure deployment, monitoring, and troubleshooting.
