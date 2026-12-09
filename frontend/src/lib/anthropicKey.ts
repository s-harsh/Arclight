// Bring-your-own-key: this demo deployment has no server-side ANTHROPIC_API_KEY (the owner
// doesn't want to pay for a public demo's usage). A visitor can paste in their OWN Anthropic
// API key here instead. It is stored ONLY in this browser's localStorage and is sent directly,
// per-request, as the X-Anthropic-Api-Key header on calls that generate interview content
// (start / snapshot-and-follow-up / finish-and-score). It is never sent anywhere else, never
// logged, and never stored on our servers — see docs/adr/0006-bring-your-own-anthropic-key.md.
const ANTHROPIC_KEY_STORAGE_KEY = 'architectai_anthropic_key';

export function getAnthropicKey(): string | null {
  if (typeof window === 'undefined') return null;
  try {
    return window.localStorage.getItem(ANTHROPIC_KEY_STORAGE_KEY);
  } catch {
    return null;
  }
}

export function setAnthropicKey(key: string): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(ANTHROPIC_KEY_STORAGE_KEY, key);
  } catch {
    // ignore storage failures (e.g. private browsing)
  }
}

export function clearAnthropicKey(): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.removeItem(ANTHROPIC_KEY_STORAGE_KEY);
  } catch {
    // ignore storage failures
  }
}

/** Header object to spread into a fetch call's headers; empty object when no key is set. */
export function anthropicKeyHeader(): Record<string, string> {
  const key = getAnthropicKey();
  return key ? { 'X-Anthropic-Api-Key': key } : {};
}
