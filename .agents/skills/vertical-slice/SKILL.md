---
name: vertical-slice
description: Reference for the five-layer slice layout in Ratibu2.0. Load when scaffolding or reviewing a new aggregate.
---

# Vertical Slice Reference

| Layer | Package suffix | Responsibility | May import |
|-------|----------------|----------------|-----------|
| Domain | `*.domain` | Aggregate root, value objects, domain events, repository interface | JDK only |
| Application | `*.application` | Use cases, transaction boundaries | domain |
| Infrastructure | `*.infrastructure` | JPA entities, Spring Data repos, adapters | domain, Spring Data |
| API | `*.api` | REST controllers, DTOs | application |

## Rules
- Dependencies point inward: `api → application → domain`, `infrastructure → domain`.
- No layer may import from a sibling aggregate's `infrastructure` or `api`.
- Cross-aggregate collaboration goes through the other aggregate's `application` port.
