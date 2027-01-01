# TrustShield — identity verification and fraud-risk orchestration

TrustShield is a portfolio demonstration of a financial-services onboarding workflow. It uses synthetic applicant data, simulated identity-check flags, and a deterministic rules engine. It is not a real identity provider, production fraud model, or validated financial decision system.

## Current implementation

The backend is a Java 21 / Spring Boot REST API. It persists applications and audit records through PostgreSQL and Flyway. Registration and login use BCrypt password hashes and 15-minute signed JWT access tokens. New public registrations always receive `OPERATIONS_USER`; audit routes require `ADMIN` or `AUDITOR`, and `/api/admin/**` requires `ADMIN`. The frontend is an Angular operations page with login/registration, bearer-token requests, application search, and a flagged-only review view.

The risk engine applies the documented V1 deterministic rules and emits score, category, reason codes, and a decision. Duplicate application emails are rejected. The 504-case synthetic reference matrix is independently generated and compared to the Java engine.

## Run locally

Requires Java 21, Maven, Node.js 22, npm, and PostgreSQL 16. Docker Compose is provided but was not run in this environment. Create a PostgreSQL database and user, then set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and a random `JWT_SECRET` of at least 32 UTF-8 bytes. Do not use the fallback development values outside local development.

```sh
cd backend
export DB_URL=jdbc:postgresql://localhost:5432/trustshield
export DB_USER=trustshield
export DB_PASSWORD='local-only-password'
export JWT_SECRET="$(openssl rand -base64 48)"
mvn spring-boot:run
```

In another terminal:

```sh
cd frontend
npm ci
npm start
```

The Angular development server is at `http://localhost:4200`; API health is at `http://localhost:8080/api/health`. Use the registration page to create an operations account. The UI stores the short-lived access token in `sessionStorage`; sign-out clears it. This is a demonstration setup, not a production session design.

## API routes

- `GET /api/health` — public synthetic-demo health response.
- `POST /api/auth/register` and `POST /api/auth/login` — public account endpoints.
- `POST /api/applications` — authenticated synthetic onboarding.
- `GET /api/applications?q=&flagged=&page=&size=` — authenticated search and pagination.
- `GET /api/applications/{id}` — authenticated application lookup.
- `GET /api/applications/{id}/audit` — `ADMIN` or `AUDITOR` only.
- `GET /api/dashboard/metrics` — authenticated dashboard metrics.

See [build and verification status](BUILD_STATUS.md), [risk-engine validation](docs/RISK_ENGINE_VALIDATION.md), and [engineering report](docs/ENGINEERING_REPORT.md).

## V1 risk rules

Identity mismatch adds 45 points. From two verification failures onward, each failure adds 10 points, capped at 30. Unverified email and phone each add 10 points. Two or more prior applications on the same device add 25 points. Scores are capped at 100. Categories are LOW (0–29), MEDIUM (30–59), and HIGH (60–100). Identity mismatch always routes to manual review. Otherwise, scores of 75 or more route to manual review, scores of 40–74 require additional verification, and lower scores are marked verified. These rules are illustrative and have no measured fraud accuracy.

## Security and limitations

Authentication and basic role-based route authorization are implemented. There is no refresh-token flow, token revocation/rotation, login rate limiting, account-disable enforcement, administrative account provisioning, object-level ownership restriction, CSRF model for browser sessions, or production security review. Concurrent duplicate application submissions may hit the database uniqueness constraint without a normalized conflict response; concurrency handling is untested. Public signup cannot grant privileged roles. Do not expose this service publicly or enter real personal information.

Verification flags are caller-supplied simulations. The `/verify` route remains a documented no-op. No external identity provider, message queue, AWS deployment, Terraform apply, or production model exists. Redis is not used by the application. The frontend dependency lock currently reports 36 npm audit findings, including three critical transitive build-tool advisories. Resolve them through a reviewed Angular/toolchain upgrade before public deployment.

## Verification

From `backend/`, run `mvn -B verify`. From `frontend/`, run `npm ci && npm run build`. The latest local run completed 516 JUnit executions with zero failures, errors, or skips. The synthetic V1 matrix accounts for 504 scenarios. JaCoCo measured 100% line and branch coverage for `RiskEngine`; whole-backend line coverage was 78.85% and branch coverage was 72.73% in the same run. The live local PostgreSQL HTTP smoke run passed 16 of 16 checks. None of these results establish production fraud accuracy, security readiness, throughput, or external-service behavior.

Windows setup commands and limits are documented in `docs/ENVIRONMENT.md` and `BUILD_STATUS.md`. See `docs/INTERVIEW_PREP.md` for project discussion and resume wording.
