# ADR-0002: Four services now, not twenty

## Status

Accepted (2026-07-28)

## Context

The long-term vision names ~20 services (identity, user, interview, whiteboard, AI evaluation, RAG, embedding, vector search, scoring, recommendation, notification, media recording, anti-cheat, audit, billing, analytics, organization, question bank, monitoring, and more). We considered three shapes for the MVP slice: a single monolith, the full ~20-service decomposition, and something in between.

A monolith would be faster to build but wouldn't demonstrate distributed-systems judgment, which is one of the explicit goals of this project as a portfolio piece. The full 20-service decomposition would mean most services exist to satisfy a service count rather than a real bounded context — e.g., a "recommendation-service" with no recommendation logic yet, or a "billing-service" with no billing feature to justify it existing as a separate deployable.

## Decision

Split along the boundaries that already have distinct responsibilities and would need to scale/fail independently, and no further:

- `gateway` — single entry point, JWT edge-check, routing, CORS.
- `identity-service` — owns user accounts and JWT issuance.
- `interview-service` — owns interview session lifecycle and transcript state.
- `ai-service` — owns all LLM interaction; stateless; swappable provider.

Each is an independently deployable Spring Boot app with its own `pom.xml` and Dockerfile, communicating over REST (not gRPC/Kafka yet — see [ROADMAP.md](../ROADMAP.md)).

## Consequences

- `ai-service` has no database and no business logic beyond prompt-building and response-parsing — this is intentional, so the LLM provider (currently Anthropic via Spring AI) can be swapped without touching `interview-service`.
- New bounded contexts (RAG, whiteboard collaboration, anti-cheat, notifications, billing) get their own service **when there's a real feature that needs one**, not before. The names in the original vision doc are a menu of future candidates, not a build checklist.
- `interview-service` re-validates JWTs independently rather than trusting a header set by `gateway` — see [ADR-0004](0004-stateless-jwt-auth.md). This is the one place we paid a "real microservices" tax now rather than deferring it, because it's cheap and it's a security-relevant default worth having from day one.
