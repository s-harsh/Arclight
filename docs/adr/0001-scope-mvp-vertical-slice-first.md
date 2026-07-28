# ADR-0001: Scope to one MVP vertical slice before the full platform vision

## Status

Accepted (2026-07-28)

## Context

The original product vision for this project (internally called "ArchitectAI") describes an enterprise platform: ~20 microservices, RAG over a curated knowledge base, real-time collaborative whiteboarding, anti-cheat, multi-region deployment, an enterprise org/hiring portal, Kubernetes/Istio/ArgoCD, and more. That's a genuinely good multi-month-to-multi-year roadmap for a team.

Built literally as described before anything runs, it produces months of work with no working demo — a common failure mode for ambitious solo/portfolio projects: a large, partially-built codebase that's hard to reason about, impossible to demo, and never actually ships.

## Decision

Build the thinnest possible end-to-end vertical slice first: a candidate logs in, receives an AI-generated system design prompt, draws an architecture, gets AI follow-up questions grounded in the diagram, answers them, and receives a basic AI-generated score. Everything else in the vision (RAG, anti-cheat, Kafka, Kubernetes, multi-region, enterprise portal) is explicitly deferred, not cut.

## Consequences

- The current codebase (`gateway`, `identity-service`, `interview-service`, `ai-service`, `frontend`) is intentionally small relative to the long-term vision. That's by design, not a shortfall.
- Every subsequent ADR in this project should be judged against this one: does it help ship the next working slice, or does it front-load architecture for a scale we don't have yet?
- The full vision is preserved in [`../ROADMAP.md`](../ROADMAP.md) as future phases, so it isn't lost — it's sequenced.
- This means some things a "real" enterprise platform would have (mTLS between services, a service mesh, per-service databases) are deliberately absent right now. See [ADR-0002](0002-microservice-boundaries.md) and [ADR-0003](0003-shared-postgres-per-service-schemas.md) for the specific trade-offs.
