import { getToken } from './auth';
import { anthropicKeyHeader } from './anthropicKey';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080';

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message);
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });

  if (!response.ok) {
    let message = response.statusText;
    try {
      const body = await response.json();
      message = body.message ?? message;
    } catch {
      // ignore body parse failure
    }
    throw new ApiError(response.status, message);
  }

  if (response.status === 204 || response.headers.get('content-length') === '0') {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export interface AuthResponse {
  accessToken: string;
}

export interface UserProfile {
  id: string;
  email: string;
  name: string;
}

export function register(email: string, password: string, name: string): Promise<void> {
  return request('/auth/register', { method: 'POST', body: JSON.stringify({ email, password, name }) });
}

export function login(email: string, password: string): Promise<AuthResponse> {
  return request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) });
}

export function getMe(): Promise<UserProfile> {
  return request('/auth/me');
}

export interface StartInterviewResponse {
  interviewId: string;
  prompt: string;
  startedAt: string;
}

export interface ShapeSummary {
  id: string;
  type: string;
  label: string;
}

export interface ConnectionSummary {
  fromLabel: string;
  toLabel: string;
}

export interface SnapshotResponse {
  question: string;
}

export interface FinishInterviewResponse {
  scores: Record<string, number>;
  feedback: string;
}

export interface InterviewSummary {
  id: string;
  prompt: string;
  status: 'IN_PROGRESS' | 'FINISHED';
  startedAt: string;
  finishedAt: string | null;
}

export interface TranscriptMessage {
  role: 'QUESTION' | 'ANSWER';
  content: string;
  createdAt: string;
}

export interface InterviewDetail extends InterviewSummary {
  transcript: TranscriptMessage[];
  scores: Record<string, number>;
  feedback: string | null;
}

// These three calls are the ones that trigger ai-service calls (prompt generation, the
// follow-up question, and final scoring), so they're the ones that carry the visitor's
// bring-your-own Anthropic key, if one is set. sendAnswer never reaches ai-service.
export function startInterview(): Promise<StartInterviewResponse> {
  return request('/interviews', { method: 'POST', headers: anthropicKeyHeader() });
}

export function sendSnapshot(
  interviewId: string,
  excalidrawElements: unknown,
  shapes: ShapeSummary[],
  connections: ConnectionSummary[],
  note?: string,
): Promise<SnapshotResponse> {
  return request(`/interviews/${interviewId}/snapshot`, {
    method: 'POST',
    headers: anthropicKeyHeader(),
    body: JSON.stringify({ excalidrawElements, shapes, connections, note }),
  });
}

export function sendAnswer(interviewId: string, answerText: string): Promise<void> {
  return request(`/interviews/${interviewId}/answer`, {
    method: 'POST',
    body: JSON.stringify({ answerText }),
  });
}

export function finishInterview(interviewId: string): Promise<FinishInterviewResponse> {
  return request(`/interviews/${interviewId}/finish`, { method: 'POST', headers: anthropicKeyHeader() });
}

export function listInterviews(): Promise<InterviewSummary[]> {
  return request('/interviews');
}

export function getInterviewDetail(interviewId: string): Promise<InterviewDetail> {
  return request(`/interviews/${interviewId}`);
}
