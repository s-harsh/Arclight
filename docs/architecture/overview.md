# Architecture Overview

This describes the system **as it is actually deployed today**, not the aspirational end-state. See [`../ROADMAP.md`](../ROADMAP.md) for what's planned but not built.

## Component diagram

```mermaid
flowchart TB
    Browser["Browser<br/>(Next.js + Excalidraw)"]

    subgraph Edge["Edge"]
        Gateway["gateway<br/>Spring Cloud Gateway :8080<br/>JWT check + CORS + routing"]
    end

    subgraph Services["Backend services"]
        Identity["identity-service :8081<br/>register / login / JWT issuance"]
        Interview["interview-service :8082<br/>session lifecycle, transcript,<br/>diagram summarization"]
        Ai["ai-service :8083<br/>Claude via Spring AI<br/>prompt gen / follow-up / scoring"]
    end

    subgraph Data["Data"]
        Postgres[("PostgreSQL<br/>schema: identity<br/>schema: interview")]
        Claude["Anthropic API<br/>(external)"]
    end

    Browser -->|"HTTPS, JWT in Authorization header"| Gateway
    Gateway -->|"/auth/**"| Identity
    Gateway -->|"/interviews/**, JWT re-validated"| Interview
    Interview -->|"REST"| Ai
    Ai -->|"HTTPS"| Claude
    Identity --> Postgres
    Interview --> Postgres
```

## Why it looks like this

- **Single entry point.** The browser only ever talks to `gateway`. `ai-service` has no route through the gateway at all — it's unreachable except from `interview-service` inside the Docker network. See [ADR-0002](../adr/0002-microservice-boundaries.md).
- **JWT checked twice.** The gateway does a coarse check (fail fast, don't waste a hop) and `interview-service` independently re-validates the same token (defense in depth — it doesn't trust the gateway blindly). See [ADR-0004](../adr/0004-stateless-jwt-auth.md).
- **One Postgres instance, two schemas.** Not one database per service. See [ADR-0003](../adr/0003-shared-postgres-per-service-schemas.md).
- **AI calls are isolated behind `ai-service`.** Business logic (transcript, ownership, scoring persistence) never talks to Anthropic directly — only `ai-service` does. See [ADR-0005](../adr/0005-anthropic-via-spring-ai-dedicated-service.md).

## What's deliberately not here yet

No Kafka, no Redis, no vector DB, no Kubernetes, no multi-region, no RAG, no anti-cheat. These aren't oversights — seeing [ADR-0001](../adr/0001-scope-mvp-vertical-slice-first.md) for why, and [`../ROADMAP.md`](../ROADMAP.md) for when.
