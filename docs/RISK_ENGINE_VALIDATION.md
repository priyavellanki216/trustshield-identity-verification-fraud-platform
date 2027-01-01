# Risk engine policy-V1 validation

## Reference matrix and observed outcomes

`benchmarks/risk-engine/generate_scenarios.py` independently produces the complete Cartesian product across email verified (2), phone verified (2), identity match (2), verification failures (0 through 20 inclusive), and prior device applications (0, 1, 2): 504 unique synthetic input combinations. The Python reference specification writes expected score, category, decision, and ordered reason codes to `scenario-inputs.csv`; it does not import or call the Java implementation.

The JUnit parameterized suite reads that fixture and asserts Java score, category, decision, reason-code list, deterministic repeat evaluation, and score bounds for every case. The successful `mvn -B verify` run generated 504 observed result rows. All 504 cases passed. The expected and actual decision counts were `VERIFIED`: 64, `ADDITIONAL_VERIFICATION_REQUIRED`: 170, and `MANUAL_REVIEW`: 270. All 252 identity-mismatch cases routed to manual review. The results are stored in `scenario-results.csv` and `scenario-summary.json`.

## V1 scoring reference

- Identity mismatch: +45.
- From two verification failures: +10 per failure, capped at +30.
- Unverified email: +10.
- Unverified phone: +10.
- At least two prior same-device applications: +25.
- Score cap: 100.
- Categories: LOW 0–29; MEDIUM 30–59; HIGH 60–100.
- Identity mismatch always routes to manual review. Otherwise, score >=75 routes to manual review, 40–74 requires additional verification, and lower scores are marked verified.

## Coverage and boundaries

JaCoCo measured `RiskEngine` at 2/2 executable lines and 20/20 branches covered. This is code coverage for the deterministic rules, not validation of fraud accuracy or real identity decisions. Across all 19 production classes, coverage was 123/156 lines (78.85%) and 32/44 branches (72.73%).

These are synthetic input combinations, not customer records, independent fraud observations, API/database integration cases, browser checks, performance benchmarks, or production evidence. The engine does not persist a policy version or per-rule contribution amounts. `V1` identifies this documented regression baseline only.
