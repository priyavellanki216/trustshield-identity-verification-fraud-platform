# Onboarding workflow

```mermaid
flowchart TD
  A[Validated application request] --> B{Email already exists?}
  B -- Yes --> C[409 Conflict]
  B -- No --> D[Evaluate synthetic verification signals]
  D --> E[Apply deterministic risk rules]
  E --> F[Assign VERIFIED / ADDITIONAL_VERIFICATION_REQUIRED / MANUAL_REVIEW]
  F --> G[Persist application and audit event]
  G --> H[Return persisted application]
```
