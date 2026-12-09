# Architecture Decision Records

Each ADR captures a decision, the alternatives considered, and why we didn't pick them — so a future contributor (including future-us) doesn't have to reverse-engineer the reasoning from code, or worse, relitigate a decision that was already made deliberately.

Format: [Michael Nygard's ADR template](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions) — Context, Decision, Consequences.

| ADR | Title |
|---|---|
| [0001](0001-scope-mvp-vertical-slice-first.md) | Scope to one MVP vertical slice before the full platform vision |
| [0002](0002-microservice-boundaries.md) | Four services now, not twenty |
| [0003](0003-shared-postgres-per-service-schemas.md) | Shared Postgres instance, one schema per service |
| [0004](0004-stateless-jwt-auth.md) | Stateless JWT auth, validated at two layers |
| [0005](0005-anthropic-via-spring-ai-dedicated-service.md) | Anthropic via Spring AI, isolated in a dedicated `ai-service` |
| [0006](0006-bring-your-own-anthropic-key.md) | Bring-your-own Anthropic API key for the public demo |

New ADRs get the next sequential number and get added to this table.
