# Risk engine synthetic regression evidence

- `generate_scenarios.py`: independent reference-policy generator.
- `scenario-inputs.csv`: 504 synthetic input combinations plus independently derived V1 expected outputs.
- `scenario-results.csv`: written by the Java JUnit matrix test from actual `RiskEngine` evaluations.
- `scenario-summary.json`: actual observed decision counts and pass/fail totals written by the same test.

Recreate the inputs from repository root using `python3 benchmarks/risk-engine/generate_scenarios.py`. Run actual comparisons with `cd backend && mvn -B test`. Do not label this rules-unit validation as model accuracy, production performance, or end-to-end workflow validation.
