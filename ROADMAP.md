# Roadmap

This names the full long-term vision for Arclight and is honest about what's built vs. aspirational. Nothing below "Phase 0" is implemented yet — see [`docs/architecture/overview.md`](docs/architecture/overview.md) for what actually runs today. Phases aren't scheduled dates; each one starts when the previous one is working and demoable, per [ADR-0001](docs/adr/0001-scope-mvp-vertical-slice-first.md).

## Phase 0 — MVP vertical slice (done)

- [x] Auth: register/login, JWT issuance
- [x] Gateway with JWT-checked routing + CORS
- [x] AI-generated interview prompt
- [x] Excalidraw whiteboard
- [x] AI follow-up questions grounded in the diagram
- [x] AI scoring + feedback at finish
- [x] Docker Compose local dev
- [x] Docs pass: architecture diagrams, ADRs, this roadmap

## Phase 1 — Make the evaluation actually good

The current `ai-service` is a thin LLM wrapper. This phase is about the thing the project is actually supposed to be differentiated on:

- [ ] RAG: embed system-design reference material (DDIA, public engineering blogs, Kafka/Redis docs) into a vector store; ground follow-up questions and scoring in retrieved passages instead of the model's unaided knowledge
- [ ] Graph-based rule engine: parse the diagram into a real graph (nodes/edges from shapes/connections) and run deterministic checks (SPOFs, missing cache, missing retries) *before* handing off to the LLM for narrative feedback — catches things an LLM might hallucinate past
- [ ] Score explainability: show *which* rule or retrieved passage produced each score component, not just a number

## Phase 2 — Real-time & richer interview experience

- [ ] Persist and replay whiteboard history (not just latest snapshot)
- [ ] Voice input for answers (currently text-only)
- [ ] Multiple interview templates/companies/difficulty tiers, not one fixed prompt generator
- [ ] Resume-aware personalization

## Phase 3 — Event-driven backbone

- [ ] Introduce Kafka for the things that are actually asynchronous (e.g., "interview finished" triggering scoring + notification + analytics as independent consumers) rather than `interview-service` calling `ai-service` synchronously for everything
- [ ] Split out a `notification-service` and `analytics-service` once there's a real notification/analytics need driving them

## Phase 4 — Production hardening

- [ ] Refresh tokens + Redis-backed revocation/blacklist (see [ADR-0004](docs/adr/0004-stateless-jwt-auth.md))
- [ ] OAuth2 (Google/GitHub), MFA
- [ ] Rate limiting, audit logging
- [ ] Observability: Prometheus metrics, structured logs, distributed tracing (OpenTelemetry) across all services
- [ ] CI pipeline (build + test on every push), then CD

## Phase 5 — Deployment at scale

- [ ] Kubernetes + Helm charts
- [ ] Split Postgres schemas into per-service instances if/when there's a real scaling or isolation need (see [ADR-0003](docs/adr/0003-shared-postgres-per-service-schemas.md))
- [ ] Terraform for cloud infra
- [ ] Multi-region / active-active — only if there's a concrete reason (latency, compliance) to justify the operational cost

## Phase 6 — Enterprise & anti-cheat

- [ ] Company/org accounts, candidate invites, hiring dashboards
- [ ] Anti-cheat signals (tab-switch detection, behavioral analysis) — with honest limits documented, since browser sandboxing means no anti-cheat system can detect everything
- [ ] AI debate mode (two AI interviewers disagreeing, candidate defends a position)

## Explicitly not committed to

Some ideas from the original vision doc (Neo4j graph DB, gRPC between services, service mesh/Istio, chaos engineering) are interesting but don't have a phase assigned yet — they're candidates, not commitments, until a concrete need for them shows up in whatever phase is active.
