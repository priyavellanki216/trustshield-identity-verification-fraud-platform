# Build and verification status

Recorded 2027-01-01 in the Manus cloud sandbox. Results below describe synthetic local tests and the exact current source tree; they are not production evidence.

## Verified locally

- **Backend:** `cd backend && mvn -B verify` — PASS. Surefire reported 516 tests, 0 failures, 0 errors, and 0 skipped. This includes the 504-case deterministic risk matrix, authentication/JWT tests, and MockMvc API integration tests using H2 in PostgreSQL compatibility mode.
- **Risk matrix:** 504/504 expected Java outcomes passed. Results are `VERIFIED` 64, `ADDITIONAL_VERIFICATION_REQUIRED` 170, and `MANUAL_REVIEW` 270. All 252 identity-mismatch combinations produced manual review. See `benchmarks/risk-engine/scenario-summary.json` and `docs/RISK_ENGINE_VALIDATION.md`.
- **Coverage:** JaCoCo analyzed 19 production classes. Whole backend: 123/156 lines (78.85%) and 32/44 branches (72.73%). `RiskEngine`: 2/2 lines (100%) and 20/20 branches (100%). Coverage is line/branch execution coverage, not a correctness or quality score.
- **Frontend:** `cd frontend && npm ci && npm run build` — PASS. Angular production bundle was generated. Build output reported 225.06 kB raw and 59.58 kB estimated transfer for the initial chunks.
- **Dependency audit:** `npm audit` — FAIL for a clean dependency posture: 36 findings (2 low, 16 moderate, 15 high, 3 critical). The critical findings are transitive frontend build-tool dependencies. The suggested remediation crosses Angular major versions; no automatic force-upgrade was applied.
- **PostgreSQL runtime:** PostgreSQL 16.16 accepted connections; Flyway validated and applied migrations V1–V3. Spring Boot started with a sandbox-only JWT secret and no generated in-memory Basic-auth password.
- **Live HTTP smoke tests:** 16/16 passed against the PostgreSQL-backed local API. Checked health 200; anonymous, invalid-token, and bad-password requests 401; operations-role audit access 403; public signup fixed to `OPERATIONS_USER` even when a `role=ADMIN` extra JSON field was sent; duplicate registration 409; weak password 400; valid login and bearer-protected listing 200; authenticated synthetic onboarding 200; matching application/audit rows in PostgreSQL; and successful audit persistence for an 85-character actor email.
- **Secret hygiene:** final source scan found no high-confidence private-key, cloud-key, or GitHub-token patterns. The only database/JWT values are local example placeholders; test credentials and runtime signing keys are synthetic and were not committed.

## Publication and remaining unverified scope

- **GitHub Actions:** latest run [53088173396](https://github.com/priyavellanki216/trustshield-identity-verification-fraud-platform/actions/runs/53088173396) passed both backend and frontend jobs for commit `39c3eeb15038142e6dd45b1d7fdfb6ed39bafa13`. GitHub attached maintenance annotations because `checkout@v4`, `setup-node@v4`, `setup-java@v4`, and `upload-artifact@v4` use a deprecated Node.js 20 runtime; it also recommends migrating `setup-java` to v5.
- **Docker/Compose:** unavailable in the execution environment; the Compose route was not run.
- **Fresh clone:** cloned final verified source commit `39c3eeb15038142e6dd45b1d7fdfb6ed39bafa13` from GitHub into a new temporary directory. `mvn -B verify` passed with 516 tests, then `npm ci && npm run build` passed.
- **Browser UI/screenshots:** Angular production compilation passed, but no browser automation, visual acceptance test, or screenshot capture ran.
- **Git publication:** implementation and follow-up documentation commits were pushed fast-forward-only to the authorized `main` branch. No history was rewritten; the verified implementation commit is `71a87552c23504bd8882f05d4276edb10623c3c7`.
- **Windows:** commands are documented, but no Windows host was available to execute them.
- **Redis:** local Redis answered `PONG`; the application does not currently use it.
- **Terraform/AWS/SQS:** Terraform and AWS CLI are unavailable. No cloud account deployment, infrastructure apply, SQS adapter, external identity provider, or cloud-hosted environment was tested.
- **Performance:** no load or latency benchmark was run. The 504 cases are input/output regression scenarios, not performance measurements.
- **Fraud outcomes:** no real identity verification, labeled customer data, fraud outcome labels, model calibration, fairness review, or fraud-accuracy metric exists.

## Current checklist

| Item | Status |
|---|---|
| Backend tests and package | PASS |
| 504-scenario policy-V1 regression matrix | PASS |
| Frontend production build | PASS |
| Local PostgreSQL migration and API smoke tests | PASS |
| Angular dependency audit clean | FAIL |
| GitHub Actions backend and frontend run | PASS (with maintenance annotations) |
| Fresh clone build/test of published SHA | PASS |
| Push to authorized repository `main` | PASS |
| Docker/Compose runtime | BLOCKED (Docker unavailable) |
| Browser/visual acceptance and screenshots | NOT EXECUTED |
| Windows execution | NOT EXECUTED |
| Redis integration | NOT APPLICABLE (not used by app) |
| Terraform/AWS deployment | NOT EXECUTED |
| Production fraud accuracy | NOT APPLICABLE (synthetic demo only) |
