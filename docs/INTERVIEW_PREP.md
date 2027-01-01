# TrustShield interview preparation

## Five quantified Google XYZ resume bullets

- Built a Java 21 / Spring Boot onboarding API backed by PostgreSQL and Flyway, measured by 516 passing JUnit executions, by implementing persisted applications, schema migrations, validation, and audit records.
- Added password-hash authentication and 15-minute JWT authorization, measured by passing integration checks for 401/403/409 responses and least-privilege signup, by combining BCrypt, signed tokens, and route-level role rules.
- Established an independent deterministic risk-policy regression baseline, measured by 504/504 synthetic input combinations matching expected scores, decisions, categories, and rules, by generating Python reference fixtures and comparing them in parameterized Java tests.
- Achieved 100% measured line and branch coverage for the risk engine, measured by JaCoCo's 2/2 lines and 20/20 branches, by testing all reference-matrix inputs and boundary combinations.
- Delivered an Angular operations client, measured by a successful production build with a 225.06 kB raw initial bundle, by implementing authentication controls, bearer requests, application search, and a flagged-only review query.

These bullets describe a portfolio demonstration. They do not assert production adoption, fraud accuracy, or financial impact.

## Three one-page resume bullets

- Built a Java/Spring Boot and PostgreSQL onboarding demo with BCrypt/JWT authentication, role-based API rules, Flyway migrations, and audit records; verified with 516 passing tests and 16 local PostgreSQL smoke checks.
- Created a deterministic, explainable risk engine and independently generated 504-case regression matrix; measured 100% line and branch coverage for the engine using JaCoCo.
- Implemented an Angular operations dashboard with sign-in, bearer-token API integration, application search, and flagged-only review; production build completed successfully.

## Technical discussion prompts

### What does the score mean?

It is the output of a fixed, documented rule set applied to synthetic inputs. It is neither a probability nor a calibrated estimate of fraud. The thresholds exist for software demonstration and regression testing only.

### Why use a Python reference generator as well as Java tests?

The Java tests compare application behavior with expected values produced independently from the Java engine. That reduces the risk that the test simply repeats the production implementation. The policy is still hand-authored, so this verifies conformance to the reference specification rather than real-world effectiveness.

### How are roles assigned?

Registration does not accept a role in its DTO. The service assigns `OPERATIONS_USER` directly. Audit paths require `ADMIN` or `AUDITOR`. A production system would need a controlled privileged-user provisioning and recovery process.

### What does the 504-case suite cover?

It covers the Cartesian product of verified email, verified phone, identity match, 0–20 verification failures, and 0/1/2 prior applications on a device. It asserts scores, categories, decisions, reason codes, bounds, and deterministic repetition. It does not cover every HTTP path, concurrency, real data, or load.

### Why is backend coverage not 100%?

JaCoCo measured 123 of 156 executable lines and 32 of 44 branches across 19 production classes. The risk engine has 100% line and branch coverage, while controllers and other infrastructure code remain less covered. These figures indicate execution coverage, not proof of correctness.

### What are the largest remaining security gaps?

The service lacks token revocation/rotation, rate limiting, account disablement, controlled administrator provisioning, ownership-level authorization, and a production browser session strategy. `sessionStorage` can be read by injected scripts. Before public use, I would remediate dependency advisories and commission a security review.

### What dependencies are still exposed to advisory risk?

`npm audit` reported 36 findings, including three critical transitive Angular build-tool advisories. The tool suggested fixes requiring a major Angular upgrade. The current package set was not force-upgraded because the migration requires its own compatibility and UI verification work.

### Which infrastructure claims can be made?

The local PostgreSQL 16.16 integration and Flyway migrations were exercised. GitHub Actions, Docker Compose, Windows, Terraform, AWS, browser automation, SQS, and performance benchmarks were not executed. Redis responded locally but the application does not use it.

### How would you productionize the design?

First establish legal and vendor requirements for real identity checks and minimize sensitive data retention. Then implement strong identity-provider adapters, authorization boundaries, rate limiting, token revocation, secure sessions, audit controls, privacy and fairness review, operational monitoring, threat modeling, and measured offline/online validation. Do not tune a fraud model without labeled outcomes and governance.

## Thirty-second project summary

TrustShield is a synthetic onboarding portfolio app with a Spring Boot/PostgreSQL API, Angular operations UI, and an explainable deterministic risk policy. I added short-lived JWT authentication with least-privilege registration, and verified the rule engine against an independently generated 504-scenario matrix. The backend test suite and frontend build pass. It remains a demonstration: no live identity provider, fraud accuracy measurement, public deployment, or performance claim is included.
