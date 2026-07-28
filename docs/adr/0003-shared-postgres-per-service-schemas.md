# ADR-0003: Shared Postgres instance, one schema per service

## Status

Accepted (2026-07-28)

## Context

Strict microservice practice says each service owns its own database. Running one Postgres container per service (`identity-service`, `interview-service`, and eventually more) is straightforward in Docker Compose, but adds operational overhead (more containers, more connection pools, more migration pipelines) that doesn't buy anything at the current scale — there's no cross-service query load, no independent scaling need, and no team-ownership boundary to enforce yet.

## Decision

Run a single `postgres` container. Give each service its own schema (`identity`, `interview`) and its own Flyway migration history. Each service's JPA/Hibernate config is pinned to its schema (`default_schema` in `application.yml`) and no service's code ever references another service's tables.

## Consequences

- Splitting into separate database instances later is a deployment/config change (new container, new connection string, restore from a schema-scoped dump), not a data-model redesign — the schema boundary already enforces the ownership boundary.
- We get real logical isolation (no service can accidentally join across another's tables — Hibernate doesn't even know the other schema exists) without the container/ops overhead of physical isolation.
- This is a scale-appropriate simplification, not a shortcut: if `interview-service` and `identity-service` ever need independent scaling, backup policies, or failure isolation, that's the trigger to split them — not before.
