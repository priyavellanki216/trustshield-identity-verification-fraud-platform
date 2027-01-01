#!/usr/bin/env python3
"""Generate the policy-V1 synthetic reference matrix independently of Java code."""
from __future__ import annotations
import csv
import itertools
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent
INPUTS = ROOT / "scenario-inputs.csv"
FIELDS = ["scenario_id", "email_verified", "phone_verified", "identity_match",
          "verification_failures", "prior_device_applications", "expected_score",
          "expected_category", "expected_decision", "expected_rules"]

def reference(email: bool, phone: bool, identity: bool, failures: int, prior: int):
    """Independent declarative V1 reference calculation (not imported from Java)."""
    contributions = []
    if not identity:
        contributions.append(("IDENTITY_MISMATCH", 45))
    if failures >= 2:
        contributions.append(("REPEATED_VERIFICATION_FAILURES", min(30, failures * 10)))
    if not email:
        contributions.append(("EMAIL_UNVERIFIED", 10))
    if not phone:
        contributions.append(("PHONE_UNVERIFIED", 10))
    if prior >= 2:
        contributions.append(("SHARED_DEVICE_PATTERN", 25))
    score = min(100, sum(points for _, points in contributions))
    category = "HIGH" if score >= 60 else "MEDIUM" if score >= 30 else "LOW"
    decision = ("MANUAL_REVIEW" if (not identity or score >= 75) else
                "ADDITIONAL_VERIFICATION_REQUIRED" if score >= 40 else "VERIFIED")
    return score, category, decision, "|".join(rule for rule, _ in contributions)

def main() -> None:
    counts = Counter()
    mismatch_decisions = Counter()
    with INPUTS.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=FIELDS, lineterminator="\n")
        writer.writeheader()
        scenario_id = 0
        for email, phone, identity, failures, prior in itertools.product(
                (False, True), (False, True), (False, True), range(21), (0, 1, 2)):
            scenario_id += 1
            score, category, decision, rules = reference(email, phone, identity, failures, prior)
            writer.writerow({
                "scenario_id": f"V1-{scenario_id:03d}",
                "email_verified": str(email).lower(),
                "phone_verified": str(phone).lower(),
                "identity_match": str(identity).lower(),
                "verification_failures": failures,
                "prior_device_applications": prior,
                "expected_score": score,
                "expected_category": category,
                "expected_decision": decision,
                "expected_rules": rules,
            })
            counts[decision] += 1
            if not identity:
                mismatch_decisions[decision] += 1
    print(f"Generated {scenario_id} unique synthetic policy-V1 scenarios at {INPUTS}")
    print("Decision distribution:", dict(sorted(counts.items())))
    print("Identity mismatch outcomes:", dict(sorted(mismatch_decisions.items())))

if __name__ == "__main__":
    main()
