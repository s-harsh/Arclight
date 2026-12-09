# ADR-0006: Bring-your-own Anthropic API key for the public demo

## Status

Accepted (2026-12-09)

## Context

This project is deployed as a free, public demo. The owner does not want to pay for everyone's Anthropic usage, so no `ANTHROPIC_API_KEY` is configured server-side on the demo deployment. Without one, "Start New Interview" and every other AI-backed action fail with a deliberately clean 503 ("The AI service is unavailable or misconfigured") — see ADR-0005 and `interview-service`'s `GlobalExceptionHandler`. That fix is correct for an unconfigured server, but it also means the demo's core feature is permanently non-functional for every visitor.

We wanted a way for a visitor to use the feature with their *own* Anthropic API key, without the server ever custodying that key — no database row, no log line, no audit event, nothing that outlives the single request it's used in. This is the same trust model as a client supplying their own `Authorization` header: we forward it, we don't keep it.

Spring AI's Anthropic starter autoconfigures a single `ChatClient`/`AnthropicChatModel`/`AnthropicApi` bean graph from `spring.ai.anthropic.api-key` at startup. There is no supported way to swap that bean's key per HTTP request — it's a process-wide singleton.

## Decision

- The frontend stores the visitor's key in `localStorage` only (`architectai_anthropic_key`, see `frontend/src/lib/anthropicKey.ts`), with an explicit on-page disclosure of where it's stored and sent. It is attached as an `X-Anthropic-Api-Key` header on the three calls that actually trigger AI generation: starting an interview, submitting a diagram snapshot (follow-up question), and finishing an interview (scoring). It is never sent on any other request.
- `gateway` requires no change: it validates the JWT and otherwise passes requests through untouched, and its CORS config already allows arbitrary request headers (`allowedHeaders: "*"`), so the custom header reaches `interview-service` as-is.
- `interview-service`'s `RestClientConfig` reads the incoming request's `X-Anthropic-Api-Key` header (via `RequestContextHolder`, the same per-request mechanism already used to forward the caller's bearer token) and re-attaches it as an outgoing header to `ai-service`, request-scoped, never persisted.
- `ai-service`'s `InterviewAiService` bypasses the autoconfigured singleton `ChatClient` whenever a caller-supplied key is present: it builds a throwaway `AnthropicApi` (via `AnthropicApi.builder().apiKey(userKey).build()`), wraps it in a throwaway `AnthropicChatModel` (same model/temperature/max-tokens as the server's own configuration), and wraps *that* in a `ChatClient.create(chatModel)` for that one call only. Nothing about this path is cached, pooled, or reused across requests. When no caller key is present, it falls back to the original autoconfigured `ChatClient`, which is backed by the server's own `ANTHROPIC_API_KEY` if set — preserving today's "unavailable or misconfigured" 503 when neither exists.
- The key is never written to a log statement, a Kafka/audit event (there are none for AI calls), a database entity, or a repository. `ai-service`'s new `GlobalExceptionHandler` relays Anthropic's own error body upward (e.g. `authentication_error: invalid x-api-key`) so a visitor can tell a bad key was actually used and rejected — but Anthropic's error responses never echo the key itself, so this relay is safe.

## Consequences

- No rate limiting, cost tracking, or quota protects a visitor's own key from being drained by other visitors' usage of the demo accidentally using it — out of scope; the key lives only in that visitor's browser and is only ever sent on requests their own browser session makes.
- Every request carrying a user key pays the cost of constructing a new `AnthropicApi`/`AnthropicChatModel`/`ChatClient` (a handful of object allocations, no network setup) instead of reusing a singleton. Negligible relative to the Anthropic API round-trip itself.
- If Spring AI later ships a supported way to parameterize an existing `ChatModel`'s credentials per-call, this per-request construction can be simplified — but as of Spring AI 1.0.3 there isn't one.
- The 503-not-502 contract from ADR-0005 is unchanged: `interview-service` still always returns 503 to the frontend for any AI-service failure. Only the message detail changed, to include the real upstream error when `ai-service` returned one (as opposed to a bare connection failure).
