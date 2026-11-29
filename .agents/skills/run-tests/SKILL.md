---
name: run-tests
description: How to run unit, targeted, or E2E tests in Ratibu2.0. Load when the task involves tests or verification.
---

# Run Tests

## Commands
- Full suite: `cd ratibu-backend && mvn test`
- Targeted: `cd ratibu-backend && mvn test -Dtest=BusinessServiceTest`
- Package + verify: `cd ratibu-backend && mvn clean verify`

## Rules
- Run the **targeted** test first, then the full suite before declaring done.
- Quote the actual Maven summary line (`Tests run: X, Failures: Y, Errors: Z, Skipped: W`).
- Never disable a failing test to go green — see `policies/testing.policy.yaml`.

## On failure
1. Read the failing assertion; do not guess.
2. Fix the smallest root cause.
3. Re-run the same command and quote the new summary.
