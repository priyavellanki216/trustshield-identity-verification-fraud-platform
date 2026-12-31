# Architecture (milestone 1)

```mermaid
flowchart LR
  Operator[Operations user] --> UI[Angular dashboard]
  UI --> API[Spring Boot REST API]
  API --> AppSvc[Onboarding and risk service]
  AppSvc --> Rule[Deterministic rule engine]
  AppSvc --> PG[(PostgreSQL)]
  AppSvc --> Audit[Audit record]
  PG --> Flyway[Flyway migration]
```

The initial system is a modular monolith. `ApplicationController` defines API boundaries, `ApplicationService` owns transactional onboarding/orchestration, `RiskEngine` is a pure deterministic component, and Spring Data repositories persist application and audit records. The verification signals are request inputs representing a simulated provider; no external provider is called. PostgreSQL is the local persistence target. The deployment diagram is intentionally limited to local Docker Compose; AWS deployment has not been built or verified.
