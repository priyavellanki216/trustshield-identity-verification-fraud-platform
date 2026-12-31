# TrustShield — Identity Verification & Fraud Risk Orchestration

TrustShield is an independently developed portfolio demonstration of a financial-services onboarding workflow. It uses synthetic applicant information, simulated identity-check flags, and a deterministic, explainable rule engine. It is not a real identity provider, production fraud model, or validated financial decision system.

## Current implementation

The first milestone includes a Java 21 / Spring Boot REST API, PostgreSQL persistence with Flyway, onboarding input validation and duplicate-email rejection, simulated identity consistency inputs, deterministic risk scoring with reason codes, application decisions, audit records, pageable/searchable applications, dashboard metrics, and an Angular operations page that calls those APIs. Backend business-rule tests cover clean, mismatched, repeated-failure, and shared-device cases.

## Run locally

Requires Java 21, Maven 3.9+, Node.js 22+, and PostgreSQL 16 (or Docker Compose). Copy `.env.example` to `.env` and change the development-only database password if needed. Start the stack using `docker compose up --build`; the dashboard is at `http://localhost:4200`, API health at `http://localhost:8080/api/health`. For local source development, start PostgreSQL separately, run `mvn spring-boot:run` from `backend`, and run `npm install && npm start` from `frontend`.

## API

- `GET /api/health`
- `POST /api/applications` — submit synthetic profile and simulated verification flags
- `GET /api/applications?q=&flagged=&page=&size=` — search/page records
- `GET /api/applications/{id}`
- `GET /api/applications/{id}/audit`
- `GET /api/dashboard/metrics`

OpenAPI UI configuration is planned; no interactive Swagger UI is included in this milestone.

## Risk rules

Rules are deterministic: identity mismatch (+45), repeated verification failures (+10 each, capped at +30 from this rule), unverified email (+10), unverified phone (+10), and repeated shared device activity (+25 after two prior applications). Scores are capped at 100; score bands are low (<30), medium (30–59), and high (60+). A score of 75+ routes to manual review; 40–74 requires additional verification; lower scores are verified unless identity mismatch requires manual review. This rule set is illustrative only.

## Security and limitations

This milestone has not completed the requested JWT/RBAC implementation. Endpoints currently permit access for demonstration; do not expose this service to the public internet or use real personal data. Basic security scaffolding and password encoder are present, but not a production authentication flow. Manual-review transitions, retryable asynchronous event processing, external SQS adapter, richer identity-verification history, full Angular route/screen coverage, Terraform deployment, and measured benchmark/coverage evidence are not implemented yet. Docker and CI files are provided but have not yet been executed in this environment. No AWS deployment is claimed.

## Verification

See `BUILD_STATUS.md` for commands actually run and results. Risk tests use JUnit 5. Coverage and performance results will only be published after measurement.

## Windows 10 / PowerShell and VS Code

Install Git, Java 21 JDK, Maven 3.9+, Node.js 22+, and PostgreSQL 16 (or Docker Desktop). Clone the repository and open it in VS Code:

```powershell
git clone https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform.git
cd trustshield-identity-verification-fraud-platform
code .
```

For the container route, copy `.env.example` to `.env` and run `docker compose up --build` from the repository root (requires Docker Desktop; this has not been verified here). For local source development, start PostgreSQL with database `trustshield`, user `trustshield`, and the password configured in `backend/src/main/resources/application.yml` or the corresponding environment variables. In a VS Code terminal run `cd backend; mvn spring-boot:run`; in another terminal run `cd frontend; npm install; npm start`. Visit `http://localhost:4200`. The Angular development server proxies `/api` requests to `http://localhost:8080`. The sample database password is development-only and must not be used in a deployed environment.
