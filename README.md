# Arclight

AI-Powered System Design Interview Platform for Modern Backend Engineers

This is the thin end-to-end vertical slice: log in, get an AI-generated system design prompt, draw an architecture on a whiteboard, get AI follow-up questions grounded in what you drew, answer them, and get a basic AI-generated score with feedback.

The full multi-phase vision (RAG, anti-cheat, Kubernetes, multi-region, enterprise portal, etc.) is intentionally **not** built yet — see [`ROADMAP.md`](ROADMAP.md) for why and what's next.

## Screenshots

| Login | Dashboard |
|---|---|
| ![Login](docs/screenshots/login.jpg) | ![Dashboard](docs/screenshots/dashboard.jpg) |

## Documentation

- [`docs/architecture/overview.md`](docs/architecture/overview.md) — component diagram + why it's shaped this way
- [`docs/architecture/interview-flow.md`](docs/architecture/interview-flow.md) — sequence diagram of the candidate journey
- [`docs/adr/`](docs/adr/) — Architecture Decision Records for the non-obvious calls (why 4 services not 20, why shared Postgres, why stateless JWT, why Claude via Spring AI)
- [`ROADMAP.md`](ROADMAP.md) — phased plan for everything not built yet

## Architecture

| Service | Port | Responsibility |
|---|---|---|
| `gateway` | 8080 | Spring Cloud Gateway — routes `/auth/**` and `/interviews/**`, validates JWTs |
| `identity-service` | 8081 | Register / login / JWT issuance |
| `interview-service` | 8082 | Interview session lifecycle, transcript, calls `ai-service` |
| `ai-service` | 8083 | Claude (Anthropic) via Spring AI — prompt generation, follow-up questions, scoring |
| `frontend` | 3000 | Next.js + Excalidraw whiteboard |
| `postgres` | 5432 | Shared instance, separate schemas per service (`identity`, `interview`) |

## Running locally

1. Copy `.env.example` to `.env` and fill in `ANTHROPIC_API_KEY` (get one from the Anthropic Console). Change `JWT_SECRET` for anything beyond local dev.
2. `docker compose up --build`
3. Open http://localhost:3000, register an account, and start an interview.

## Running tests

Each backend service has its own Maven build:

```
cd backend/identity-service && mvn test
cd backend/gateway && mvn test
cd backend/ai-service && mvn test
cd backend/interview-service && mvn test
```

(No local Maven install? Run the same command inside the `maven:3.9-eclipse-temurin-21` Docker image, mounting the service directory.)

Frontend:

```
cd frontend && npm install && npm run build
```
