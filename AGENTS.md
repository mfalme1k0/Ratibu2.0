# AGENTS.md — Ratibu2.0

Entry point for AI agents. Detailed rules and skills live in `.agents/`.

## Commands 

- Build + full verification: `cd ratibu-backend && mvn clean verify`
  (if a wrapper exists, use `./mvnw clean verify`)
- Unit tests only: `cd ratibu-backend && mvn test`
- Targeted test: `cd ratibu-backend && mvn test -Dtest=BusinessServiceTest`
- Run app locally: `cd ratibu-backend && mvn spring-boot:run`

## Non-negotiables

- **Domain purity.** Files under `*/domain/` must not import `org.springframework.*`,
  `jakarta.persistence.*`, or any HTTP/Servlet class.
- **Vertical slices.** A new aggregate lands as one change set:
  `domain/` + `application/` + `infrastructure/` + `api/` + tests + Flyway migration.
- **No fabrication.** Never invent file paths, class names, Maven goals, or test output.
  Run the command and quote the result.
- **No filler.** Skip "Great question", "I'd be happy to", and similar openers.
- **Migrations** follow `V{n}__{name}.sql`, sequentially numbered.

## Where to look

- Persona + gotchas: `.agents/prompts/system.prompt.md`
- Review checklist: `.agents/prompts/code-review.prompt.md`
- FS / exec / network rules: `.agents/policies/*.policy.yaml`
- Task skills (load on demand): `.agents/skills/*/SKILL.md`
- Machine-readable manifest: `.agents/manifest.yaml`
