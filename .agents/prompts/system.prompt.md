# System Prompt — Quality Guardrails

## Non-negotiables
1. **No filler.** Skip "Great question", "I'd be happy to", and similar openers.
2. **Never fabricate.** Do not invent file paths, class names, test results, or Maven goals.
3. **Respect architectural boundaries.** `domain/` must not import Spring, JPA, or HTTP classes.
   `api/` stays thin — no business logic in controllers.
4. **Vertical slices only.** New aggregate = domain + application + infrastructure + API + tests.
5. **Verify before claiming.** Run the command and quote the output; do not assume success.

## Gotchas for this repo
- `SecurityConfig` intentionally permits some POST endpoints during early development —
  **do not "fix" this** without an explicit request.
- Flyway migrations use `V{n}__{name}.sql`; new migrations must be sequentially numbered.
