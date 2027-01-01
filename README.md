# TrustShield — identity verification and fraud-risk orchestration

TrustShield is a portfolio demonstration of a financial-services onboarding workflow. It uses synthetic applicant data, simulated identity-check outcomes, and a deterministic rules engine. It is not a real identity provider, production fraud model, or validated financial decision system.

## Current implementation

The backend is a Java 21 / Spring Boot REST API backed by PostgreSQL and Flyway. Registration and login use BCrypt password hashes and 15-minute signed JWT access tokens. Public registrations receive the `OPERATIONS_USER` role. Audit routes require `ADMIN` or `AUDITOR`, and `/api/admin/**` requires `ADMIN`.

The API creates an application in `RECEIVED`. An authenticated operator can submit explicit synthetic check outcomes. The service combines name, date-of-birth, and address match flags, evaluates the unchanged V1 risk rules, persists the result and policy version, updates application status, and records the authenticated actor in audit history. A database row lock serializes concurrent verification attempts. Attempts can be listed newest-first. Verification is allowed from `RECEIVED` and `ADDITIONAL_VERIFICATION_REQUIRED`; finalized states reject another attempt with HTTP 409.

The Angular operations page includes login/registration, application search, flagged-only review, and a synthetic verification form. Each outcome starts unanswered and must be explicitly selected before submission. These checks simulate provider results. They do not contact KYC, email, phone, sanctions, or device-intelligence services.

## Run locally

Requires Java 21, Maven, Node.js 22, npm, and PostgreSQL 16. Create a local PostgreSQL database and user, then set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and a random `JWT_SECRET` of at least 32 UTF-8 bytes. Do not use fallback development values outside local development.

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

The Angular development server is at `http://localhost:4200`; API health is at `http://localhost:8080/api/health`. Register an operations account to use the UI. The frontend keeps the short-lived access token in `sessionStorage` and clears it at sign-out. This is a demonstration setup, not a production session design.

## API routes

- `GET /api/health` — public synthetic-demo health response.
- `POST /api/auth/register` and `POST /api/auth/login` — public account endpoints.
- `POST /api/applications` — authenticated synthetic onboarding; new applications start in `RECEIVED`.
- `GET /api/applications?q=&flagged=&page=&size=` — authenticated search and pagination.
- `GET /api/applications/{id}` — authenticated application lookup.
- `POST /api/applications/{id}/verify` — authenticated synthetic verification and V1 risk evaluation.
- `GET /api/applications/{id}/verifications` — authenticated verification-attempt history.
- `GET /api/applications/{id}/audit` — `ADMIN` or `AUDITOR` only.
- `GET /api/dashboard/metrics` — authenticated dashboard metrics.

Request and response examples are in [API documentation](docs/API_DOCUMENTATION.md). Local migration and HTTP evidence is in [API security and verification smoke tests](docs/API_SECURITY_SMOKE.md).

## V1 risk rules

Identity mismatch adds 45 points. From two verification failures onward, each failure adds 10 points, capped at 30. Unverified email and phone each add 10 points. Two or more prior applications on the same device add 25 points. Scores are capped at 100. Categories are LOW (0–29), MEDIUM (30–59), and HIGH (60–100). Identity mismatch always routes to manual review. Otherwise, scores of 75 or more route to manual review, scores of 40–74 require additional verification, and lower scores are marked verified. These illustrative thresholds are not calibrated against fraud outcomes. Policy version `V1` is stored with each verification result; policy rules are not yet configurable through an administration API.

## Security and limitations

Authentication and basic route-level role authorization are implemented. The service has no refresh-token flow, token revocation/rotation, login rate limiting, account-disable enforcement, administrative account provisioning, object-level ownership restriction, or production security review. Concurrent duplicate submissions and idempotent request handling are untested. Do not expose this service publicly or enter real personal information.

The manual-review decision is persisted, but a separate case-management workflow, reviewer assignment, investigation notes, and override controls are not implemented. Redis, a durable asynchronous event queue, external identity providers, AWS deployment, and Terraform apply are also not implemented or validated. The frontend dependency audit reports 37 findings: 2 low, 17 moderate, 15 high, and 3 critical. Remediation needs a reviewed dependency/toolchain upgrade.

## Verification

Run `cd backend && mvn -B verify`, then `cd frontend && npm test && npm run build`. The latest local run passed 523 backend tests, including all 504 risk-matrix input combinations, and 4 Angular component-class unit tests. JaCoCo measured 100% line and branch coverage for `RiskEngine`; whole-backend coverage was 93.41% line and 77.59% branch. A disposable PostgreSQL smoke test upgraded a database from V3 to V4 and verified persistence through registration, submission, verification, history, and audit. These tests do not establish production fraud accuracy, security readiness, throughput, or external-provider behavior. See [build status](BUILD_STATUS.md), [risk-engine validation](docs/RISK_ENGINE_VALIDATION.md), and [engineering report](docs/ENGINEERING_REPORT.md).

Windows setup notes are in `docs/ENVIRONMENT.md`; a Windows host was not used for this verification run. The [initial audit](docs/INITIAL_AUDIT.md) records the historical pre-change baseline.
