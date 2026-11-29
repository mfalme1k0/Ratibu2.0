---
name: add-aggregate
description: Use when adding a new DDD aggregate to Ratibu2.0. Scaffolds domain, application, infrastructure, API, tests and migration as one vertical slice.
---

# Add Aggregate Skill

## Preconditions
- Read the relevant section of `README.md` (Core Domain Model).
- Check the `Current Status` table — the aggregate must be listed as scaffolded or not yet implemented.

## Steps
1. **Domain** — aggregate root, value objects, domain events, repository interface. No Spring imports.
2. **Application** — use case class with `@Transactional` boundary.
3. **Infrastructure** — JPA entity, Spring Data repository, adapter implementing the domain repository interface.
4. **API** — REST controller + request/response DTOs; delegate to the application layer.
5. **Migration** — add `V{n+1}__{aggregate}.sql` under `db/migration`.
6. **Tests** — domain unit test for invariants + E2E test for the REST endpoint.

## Verification
- `mvn test -Dtest=*{Aggregate}*Test` passes.
- `grep -RIn 'org.springframework\\|jakarta.persistence' ratibu-backend/src/main/java --include='*/domain/*'` returns zero matches.
- `git diff` shows all five layers changed in one commit.
