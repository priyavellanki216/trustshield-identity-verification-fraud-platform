# Application and synthetic verification API

Base URL for local development: `http://localhost:8080`. Except for health and authentication, routes require a bearer token. Public registration creates an `OPERATIONS_USER` account. Audit access is restricted to `ADMIN` and `AUDITOR` roles.

All identity and verification values in this API are synthetic. The verification endpoint accepts simulated provider outcomes; it does not call an external identity service.

## Submit an application

`POST /api/applications` accepts an authenticated onboarding request. A successful request returns the created application with status `RECEIVED`.

```json
{
  "fullName": "Synthetic Example",
  "email": "synthetic@example.test",
  "phone": "+15550101010",
  "address": "100 Synthetic Way",
  "deviceId": "demo-device-01",
  "emailVerified": true,
  "phoneVerified": true,
  "identityMatch": true,
  "verificationFailures": 0
}
```

The endpoint trims the name and normalizes email to lowercase. Email is checked for an existing application. The legacy synthetic outcome fields in this request may be supplied, but they do not evaluate a decision: the application remains `RECEIVED` until `/verify` runs. Concurrent duplicate submission and normalized race-conflict behavior are not yet tested.

## Run synthetic verification

`POST /api/applications/{id}/verify` accepts six fields. All three identity-match values are required. `failedAttempts` must be between 0 and 20. Combined identity match is true only when name, date of birth, and address all match.

```json
{
  "nameMatches": false,
  "dateOfBirthMatches": true,
  "addressMatches": true,
  "emailVerified": true,
  "phoneVerified": true,
  "failedAttempts": 0
}
```

The web form starts each outcome unanswered and blocks submission until all five are explicitly selected. API callers must send Boolean values. The response contains the generated verification ID, application ID, synthetic provider code, submitted outcomes, risk score/category, decision, triggered rule codes, policy version, and evaluation timestamp. For the request above, V1 adds 45 points for identity mismatch and routes the result to `MANUAL_REVIEW`.

```json
{
  "verificationId": "00000000-0000-0000-0000-000000000000",
  "applicationId": "00000000-0000-0000-0000-000000000000",
  "providerCode": "SYNTHETIC_DEMO",
  "nameMatch": false,
  "dateOfBirthMatch": true,
  "addressMatch": true,
  "emailVerified": true,
  "phoneVerified": true,
  "failedAttempts": 0,
  "riskScore": 45,
  "riskCategory": "MEDIUM",
  "decision": "MANUAL_REVIEW",
  "triggeredRules": ["IDENTITY_MISMATCH"],
  "policyVersion": "V1",
  "evaluatedAt": "2027-01-01T00:00:00Z"
}
```

The UUID and timestamp above are illustrative. The service persists the result, the application decision and policy version, and a synthetic-verification audit event in one transaction. The audit actor comes from the authenticated principal.

Verification is allowed from `RECEIVED` and `ADDITIONAL_VERIFICATION_REQUIRED`. The service takes a pessimistic row lock during the decision transaction so concurrent attempts observe serialized state. It updates the application to the risk engine's decision. A finalized state cannot be verified again and returns HTTP 409. Invalid or missing check fields return HTTP 400 through request validation.

## Read application and history

- `GET /api/applications/{id}` returns the application.
- `GET /api/applications/{id}/verifications` returns attempt results newest-first.
- `GET /api/applications/{id}/audit` returns audit rows and requires `ADMIN` or `AUDITOR`.

Unknown application IDs return HTTP 404. The application list supports `q`, `flagged`, and Spring pageable query parameters. Status and independent risk-category filters are not yet exposed.

## Status and decision notes

`RECEIVED`, `ADDITIONAL_VERIFICATION_REQUIRED`, `VERIFIED`, and `MANUAL_REVIEW` are application states used by the workflow. `MANUAL_REVIEW` is only a persisted automated decision in this tranche. It does not create a separate review case or support assignment, notes, manual overrides, or reviewer resolution.

Policy `V1` is persisted with the result, but policy rules are hard-coded and cannot yet be configured through an API. The scoring rules and thresholds are described in `RISK_ENGINE_VALIDATION.md`.
