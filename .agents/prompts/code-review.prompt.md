# Code Review Checklist — Ratibu2.0

## Architecture
- [ ] `domain/` has zero Spring / JPA / HTTP imports.
- [ ] `application/` orchestrates use cases; no REST annotations, no JPA queries.
- [ ] `infrastructure/` adapts repositories and JPA entities; no business rules.
- [ ] `api/` is thin: DTOs in, delegate to application, DTOs out.

## Vertical slice
- [ ] New aggregate touches all five layers in the same change set.
- [ ] Flyway migration present if the schema changed, sequentially numbered.

## Tests
- [ ] New behaviour has at least one domain unit test and one E2E/API test.
- [ ] No `@Disabled` added to silence failures.
- [ ] Assertions not weakened or removed to "make it green".

## Hygiene
- [ ] No `TODO`, `FIXME`, or `XXX` left in changed files.
- [ ] No debug `System.out.println` / `printStackTrace` in production code.
- [ ] No filler prose in commit messages or PR descriptions.
