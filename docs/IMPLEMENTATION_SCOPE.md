# Implementation scope for the synthetic verification tranche

This feature branch completes the previously no-op verification endpoint and persists synthetic verification history. It does not complete the full 39-section project specification. This status is based on the repository implementation and the evidence recorded in `../BUILD_STATUS.md`.

## Completed and verified in this tranche

- Verification request validation for name, date-of-birth, address, email, and phone outcomes, plus bounded failed-attempt counts.
- A workflow state guard that permits verification from `RECEIVED` and `ADDITIONAL_VERIFICATION_REQUIRED` and rejects finalized states.
- A pessimistic database row lock that serializes concurrent verification attempts; the integration test verifies one successful result and one HTTP 409.
- Reuse of deterministic policy V1, with an explainable score, category, decision, and triggered rule codes.
- Persisted verification results, timestamps, V1 policy version, application status, and actor-attributed audit events.
- An authenticated history endpoint that returns attempts newest-first.
- Angular verification form with five unanswered-by-default required selectors, response display, and 4 component-class unit tests.
- Backend API tests, the independent 504-case risk matrix, and a disposable PostgreSQL V3-to-V4 upgrade/API smoke.
- Feature-branch GitHub Actions backend and frontend jobs, PR-specific checks, and a fresh-clone backend/frontend verification at the published feature SHA.

## Partial implementation or outstanding specification

| Specification area | Current state |
|---|---|
| Onboarding data model | Existing name, email, phone, address, device and outcome flags remain. Separate first/last name, date of birth as profile data, applicant reference IDs, masking, safe update endpoint, and general optimistic locking are absent. Verification itself uses a pessimistic row lock. |
| Versioned fraud policies | Each result stores policy version `V1`; there is no configurable policy/rule schema, administration API, policy activation history, or policy-edit UI. |
| Manual review | The automated decision persists as `MANUAL_REVIEW`. No case record, assignment, reviewer notes, reasoned override, resolution history, or optimistic case update exists. |
| API coverage | Create, list/search/page, read, verify, verification history, audit, metrics, health, and auth routes exist. Independent status/risk filters and a published OpenAPI contract are absent. |
| Authentication and authorization | BCrypt, JWT expiry, least-privilege public signup, and route-level role restrictions exist. Refresh/revocation, login throttling, account administration, object-level access, CORS review, and a complete authorization matrix remain. |
| Angular operations | Login/registration, applications, search, flagged view, and synthetic verification are present. Check outcomes start unanswered and are required. The full multi-route application, case queue/investigation, policy administration, user management, and browser end-to-end checks remain. |
| Redis | Not integrated. |
| Async reliability | No outbox, durable worker, idempotency key, duplicate-event guard, retry/backoff, dead-letter handling, or restart recovery. |
| Infrastructure | Docker/Compose, Terraform, AWS, SQS, Windows execution, and browser acceptance have not been validated in this tranche. |
| Performance and model evidence | No load/latency benchmark, real-provider integration, fraud labels, calibration, fairness review, or accuracy metric. |
| Dependency security | `npm audit` reports 37 findings, including three critical findings. No major-version dependency migration was attempted. |

## Release status

Feature commit `6da5a6025c1443f08b1194f8e83be1608f2a59e2` was pushed to `feat/synthetic-verification-workflow`; the remote SHA matched. Feature-branch Actions and PR #1 backend/frontend checks passed. A new clone of that remote SHA passed Maven verification (523 tests), `npm ci`, all four frontend unit tests, and the production build. PR #1 targets `main` and is mergeable; integration was still pending when this report was updated. The full attached specification remains incomplete.
