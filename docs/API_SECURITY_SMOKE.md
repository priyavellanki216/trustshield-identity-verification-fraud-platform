# Local API security and persistence smoke tests

## Historical V1–V3 authentication smoke

Executed against the PostgreSQL-backed API in an isolated sandbox on 2027-01-01. The service used a sandbox-only JWT secret. Every request used synthetic accounts and application data. Flyway applied migrations through V3.

All 16 assertions passed:

| Assertion | Expected | Result |
|---|---:|---|
| Public health endpoint | 200 | PASS |
| Anonymous application listing | 401 | PASS |
| Invalid bearer token | 401 | PASS |
| Unknown-account login | 401 | PASS |
| Registration | 200 | PASS |
| Client-supplied `role=ADMIN` ignored | `OPERATIONS_USER` | PASS |
| Authenticated application listing | 200 | PASS |
| Operations-role audit access | 403 | PASS |
| Duplicate registration | 409 | PASS |
| Password below minimum length | 400 | PASS |
| Valid login | 200 | PASS |
| Authenticated synthetic onboarding | 200 | PASS |
| Application and audit rows persisted together | 1 matching join | PASS |
| 85-character email account registration | 200 | PASS |
| Long-email actor synthetic onboarding | 200 | PASS |
| Long audit actor persisted after V3 schema expansion | 1 matching row | PASS |

The signup path cannot self-assign a privileged role. Anonymous access, invalid tokens, and bad passwords return 401. Migration V3 expands audit actor storage to match account email length.

## V3-to-V4 synthetic verification smoke

A later run used a disposable PostgreSQL database and generated credentials. The database started empty. The application first applied V1–V3 with a Flyway target, then restarted with normal migration settings and Hibernate schema validation. Flyway upgraded it to V4 before the API started. The temporary account, signing key, database, and rows were removed after the test.

The HTTP checks passed:

| Check | Result |
|---|---|
| Health response returned 200 | PASS |
| Registration created a least-privilege operations account | PASS |
| Application submission created status `RECEIVED` | PASS |
| Verification returned provider code `SYNTHETIC_DEMO` | PASS |
| Name mismatch produced score 45, `MANUAL_REVIEW`, and policy `V1` | PASS |
| Application read reflected the persisted status and policy | PASS |
| Verification-history endpoint returned the persisted result | PASS |
| Re-verification of the finalized application returned 409 | PASS |
| Two concurrent verification requests returned one 200 and one 409 | PASS |
| Concurrent attempt history contained exactly one result | PASS |

Direct PostgreSQL queries confirmed Flyway version 4, two applications, two persisted verification results, and four workflow audit events (`APPLICATION_SUBMITTED` and `SYNTHETIC_VERIFICATION_COMPLETED`). The concurrent requests targeted the second application. Exactly one result and one audit event were committed for that race. The service started only after the V4 schema passed Hibernate validation.

## Scope

These are local synthetic checks. A two-request verification race passed against PostgreSQL, but no concurrency stress/load test, penetration test, browser acceptance test, production security review, or external identity-provider integration was performed. The service was not deployed publicly. The automated test suite and risk-rule matrix are summarized in `../BUILD_STATUS.md` and `RISK_ENGINE_VALIDATION.md`.
