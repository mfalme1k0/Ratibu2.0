---
name: quality-gate
description: Use before committing or opening a PR. Runs architecture, test, and style checks specific to Ratibu2.0.
---

# Quality Gate

## Checks (run in order)
1. **Architecture** — `grep -RIn 'org.springframework\\|jakarta.persistence' ratibu-backend/src/main/java --include='*/domain/*'` must return zero matches.
2. **Vertical slice** — every changed aggregate touches `domain/`, `application/`, `infrastructure/`, `api/`.
3. **Tests** — `mvn test` passes; new behaviour has at least one unit test and one E2E test.
4. **Migrations** — if the schema changed, a new `V{n}__*.sql` exists and is sequentially numbered.
5. **No placeholders** — no `TODO`/`FIXME` in changed files; no `System.out.println` in `src/main`.

## On failure
Fix the issue; re-run the failing check; only then proceed.
