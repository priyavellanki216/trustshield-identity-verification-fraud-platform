# Local API security and persistence smoke test

Executed against the final Spring Boot build on 2027-01-01 in an isolated sandbox. The API connected to local PostgreSQL 16.16 with a sandbox-only JWT secret. Flyway applied schema through V3. Every request used synthetic accounts and synthetic application data.

## Results

All 16 assertions passed:

| Assertion | Expected | Result |
|---|---:|---|
| Public health endpoint | 200 | PASS |
| Anonymous application listing | 401 | PASS |
| Invalid bearer token | 401 | PASS |
| Unknown-account login | 401 | PASS |
| Registration | 200 | PASS |
| Client-supplied `role=ADMIN` is ignored | `OPERATIONS_USER` | PASS |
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

The test confirmed the earlier error-dispatch status regression was fixed. Anonymous access, invalid tokens, and bad passwords now return 401. The public signup path cannot self-assign a privileged role. The V3 migration expands audit actor storage to match account email length and is covered by both H2 integration testing and this PostgreSQL runtime check.

## Scope

This is a local synthetic smoke test. It is not a penetration test, concurrency test, browser acceptance test, production security review, or proof of identity-provider behavior. The service was not deployed publicly. The full automated backend suite is recorded in `BUILD_STATUS.md`; the risk-rule matrix details are in `RISK_ENGINE_VALIDATION.md`.
