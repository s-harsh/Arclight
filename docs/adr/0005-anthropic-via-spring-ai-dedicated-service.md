# ADR-0005: Anthropic via Spring AI, isolated in a dedicated `ai-service`

## Status

Accepted (2026-07-28)

## Context

The AI evaluation engine is the project's core differentiator, but the "ideal" version (RAG over system-design literature, a graph-based rule engine, multi-agent debate) is a significant undertaking on its own (see [ROADMAP.md](../ROADMAP.md)). We needed a starting point that produces real, useful output now — three capabilities: generate an interview prompt, generate a follow-up question grounded in the candidate's current diagram, and score a finished interview — without hard-coding assumptions that would block adding RAG or multi-agent evaluation later.

## Decision

- Use Anthropic Claude as the model provider, accessed through Spring AI's `ChatClient` abstraction (`spring-ai-starter-model-anthropic`) rather than calling the Anthropic SDK directly.
- Put all LLM interaction behind a single `ai-service` with three endpoints (`/ai/generate-prompt`, `/ai/follow-up`, `/ai/score`) and no other responsibilities — no database, no auth logic, no transcript ownership.
- `interview-service` owns the transcript/diagram-summary data and calls `ai-service` over REST; `ai-service` never sees raw Excalidraw JSON, only the diagram summary text it's handed.
- Scoring responses are requested as strict JSON and parsed defensively (markdown-fence stripping, fallback to zeroed scores + an explanatory message on parse failure) rather than assuming the model always returns clean JSON.

## Consequences

- Swapping providers (or supporting multiple) later means changing `ai-service`'s internals or config, not touching `interview-service` or the frontend.
- Adding RAG later means `ai-service` gains a retrieval step before prompt-building — the endpoint contracts (`/ai/follow-up`, `/ai/score`) shouldn't need to change, only what happens inside them.
- The defensive JSON parsing means a malformed model response degrades to a visible "scoring unavailable" state rather than a 500 or a crash — but it also means a genuinely bad score (all zeros) is currently indistinguishable from a parse failure from the API response alone. Worth revisiting if this matters later.
- No prompt/response caching, no cost tracking, and no rate limiting on the Anthropic calls yet — fine for local/demo use, a real gap before any shared/deployed use.
