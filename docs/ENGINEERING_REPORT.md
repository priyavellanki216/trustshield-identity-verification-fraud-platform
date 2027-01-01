# TrustShield engineering report

## Delivered implementation

TrustShield is a synthetic-data identity-onboarding portfolio application. The current codebase contains a Spring Boot REST API, PostgreSQL/Flyway persistence, an Angular operations interface, a deterministic risk engine, audit records, and a small JWT-based authentication flow.

Public registration stores a BCrypt password hash and issues a 15-minute HMAC-signed access token. The role is fixed to `OPERATIONS_USER`; the API ignores any attempted client-supplied role field. Authenticated operations users can list and submit applications. Audit routes require `ADMIN` or `AUDITOR`. A migration adds persisted user accounts. The Angular page provides login/registration, bearer-token API calls, sign-out, and a flagged-only application query.

The risk engine consumes synthetic profile and verification booleans. Its policy is explicit in `docs/RISK_ENGINE_VALIDATION.md`. It is deterministic and explainable, but it is not trained or calibrated on fraud outcomes.

## Verification results

The latest local command `cd backend && mvn -B verify` completed successfully. Surefire reported 516 tests with no failures, errors, or skipped tests. This includes the 504-case reference-matrix suite and MockMvc authentication/API tests against an H2 test database. JaCoCo analyzed 19 production classes and reported 78.85% whole-backend line coverage, 72.73% branch coverage, and 100% line and branch coverage for `RiskEngine`.

The Angular command `cd frontend && npm ci && npm run build` completed successfully. The live API ran against PostgreSQL 16.16 with Flyway schema version 3. Sixteen HTTP/database smoke assertions passed, including authentication failure status codes, least-privilege signup, duplicate registration, role restrictions, persisted synthetic onboarding/audit rows, and an 85-character audit actor.

`npm audit` reported 36 findings in the locked frontend dependency graph: two low, 16 moderate, 15 high, and three critical. The three critical items are transitive Angular build-tool dependencies. The suggested clean remediation entails an Angular major upgrade, which was not attempted in this verification pass.

## Security and data limits

The API enforces short-lived JWTs and route-level role authorization. It has no refresh flow, revocation/rotation, login rate limiting, administrative account provisioning, disabled-account enforcement, or application-level ownership checks. Concurrent duplicate application inserts can reach the unique database constraint without a tested, normalized 409 response. Browser tokens are held in `sessionStorage`, which is vulnerable to script access if an XSS flaw is introduced. A production deployment would need a security review and a stronger session design.

All applicant information used in this implementation is synthetic. Identity checks are simulated input flags. There is no connection to KYC vendors, sanctions screening, device-intelligence providers, or external fraud systems. There are no fraud labels, accuracy estimates, fairness measurements, or approved decision thresholds. The `/verify` endpoint remains a no-op.

## Infrastructure and delivery limits

The latest push-triggered GitHub Actions run [53088173396](https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform/actions/runs/53088173396) passed its backend and frontend jobs for commit `39c3eeb15038142e6dd45b1d7fdfb6ed39bafa13` and uploaded backend test/coverage/scenario evidence. A fresh GitHub clone of that commit also passed `mvn -B verify` (516 tests) and `npm ci && npm run build`. GitHub attached maintenance annotations for actions using the deprecated Node.js 20 runtime and recommends `setup-java@v5`; the run still passed. Docker Compose was not exercised. Redis is installed locally but unused. Terraform, AWS CLI, SQS integration, and cloud deployment were not run or completed. No runtime performance benchmark or browser screenshot was produced.

## Prioritized remaining work

1. Review and upgrade the Angular/toolchain dependencies to clear the npm audit findings; rerun UI and build tests after each supported migration.
2. Make concurrent, case-normalized duplicate application submissions return a consistent 409 and add a database-backed race test.
3. Add login throttling, token revocation/rotation, account disablement, privileged-account provisioning, and an explicit browser CSRF/session strategy.
4. Add object-level authorization and immutable, access-controlled audit retention before any multi-tenant or real-data use.
5. Replace simulated checks with a sandboxed external-provider adapter and documented consent/error handling only when credentials and contracts are authorized.
6. Implement asynchronous event processing with idempotency and retry/dead-letter behavior; do not claim a working queue until tested.
7. Run Docker Compose, browser acceptance, and Windows verification; add Terraform/AWS only in an authorized test account.
8. Define a labeled synthetic validation design and performance workload before reporting model metrics or throughput.

## Artifact index

- `BUILD_STATUS.md` — actual commands, results, and status checklist.
- `docs/INITIAL_AUDIT.md` — audit findings for the pre-change implementation.
- `docs/RISK_ENGINE_VALIDATION.md` — V1 rules, independent reference fixture, and limits.
- `benchmarks/risk-engine/` — generator, expected input fixture, observed results, and summary.
- `docs/INTERVIEW_PREP.md` — concise resume bullets and technical discussion points.
