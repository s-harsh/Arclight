# ADR-0004: Stateless JWT auth, validated at two layers

## Status

Accepted (2026-07-28)

## Context

We needed an auth mechanism for the MVP slice. The long-term vision calls for OAuth2, MFA, passwordless login, Redis-backed session/token blacklisting, and device management. Building all of that before there's a second real client (mobile app, third-party integration) or a revocation requirement would be speculative.

We also had to decide where JWTs get validated: only at the `gateway` edge, or independently in each downstream service.

## Decision

- Auth is email/password only for now; `identity-service` issues a single HS256-signed JWT (access token, 60 minute expiry, no refresh token yet) on login.
- The signing secret is shared via `JWT_SECRET` across `identity-service`, `interview-service`, and `gateway`.
- `gateway` does a coarse, fail-fast signature check on `/interviews/**` routes before forwarding.
- `interview-service` independently re-validates the same JWT and extracts the user id itself — it does not trust a header set by the gateway.

## Consequences

- No logout/revocation is possible yet (no blacklist) — a leaked token is valid until it expires. Acceptable for local/portfolio use, **not** acceptable as-is if this is ever deployed with real user data. Redis-backed blacklisting is in [ROADMAP.md](../ROADMAP.md), not built.
- Double validation costs a small amount of duplicated code (two near-identical `JwtAuthenticationFilter` classes) in exchange for defense-in-depth: if `interview-service`'s port were ever exposed directly (misconfiguration, port mapping mistake), it's still protected on its own.
- OAuth2/MFA/passwordless are deferred until there's an actual second identity provider or a real security requirement driving them, not because they're hard.
