'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import ExcalidrawBoard from '@/components/ExcalidrawBoard';
import { summarizeElements } from '@/lib/diagram';
import { getToken } from '@/lib/auth';
import {
  finishInterview,
  getInterviewDetail,
  sendAnswer,
  sendSnapshot,
  type TranscriptMessage,
} from '@/lib/api';

export default function InterviewPage() {
  const router = useRouter();
  const params = useParams<{ id: string }>();
  const interviewId = params.id;

  const [prompt, setPrompt] = useState<string | null>(null);
  const [status, setStatus] = useState<'IN_PROGRESS' | 'FINISHED' | null>(null);
  const [transcript, setTranscript] = useState<TranscriptMessage[]>([]);
  const [answerText, setAnswerText] = useState('');
  const [note, setNote] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [startedAt, setStartedAt] = useState<string | null>(null);
  const [elapsedSeconds, setElapsedSeconds] = useState(0);

  const elementsRef = useRef<readonly unknown[]>([]);

  useEffect(() => {
    if (!getToken()) {
      router.replace('/login');
      return;
    }
    getInterviewDetail(interviewId)
      .then((detail) => {
        setPrompt(detail.prompt);
        setStatus(detail.status);
        setTranscript(detail.transcript);
        setStartedAt(detail.startedAt);
        if (detail.status === 'FINISHED') {
          router.replace(`/interview/${interviewId}/results`);
        }
      })
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load interview'));
  }, [interviewId, router]);

  useEffect(() => {
    if (!startedAt) return;
    const start = new Date(startedAt).getTime();
    const timer = window.setInterval(() => {
      setElapsedSeconds(Math.floor((Date.now() - start) / 1000));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [startedAt]);

  const handleElementsChange = useCallback((elements: readonly unknown[]) => {
    elementsRef.current = elements;
  }, []);

  const openQuestion =
    transcript.length > 0 && transcript[transcript.length - 1].role === 'QUESTION'
      ? transcript[transcript.length - 1].content
      : null;

  async function handleSnapshot() {
    setBusy(true);
    setError(null);
    try {
      const { shapes, connections } = summarizeElements(elementsRef.current as never);
      const { question } = await sendSnapshot(interviewId, elementsRef.current, shapes, connections, note);
      setTranscript((prev) => [...prev, { role: 'QUESTION', content: question, createdAt: new Date().toISOString() }]);
      setNote('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to get next question');
    } finally {
      setBusy(false);
    }
  }

  async function handleAnswer() {
    if (!answerText.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await sendAnswer(interviewId, answerText);
      setTranscript((prev) => [...prev, { role: 'ANSWER', content: answerText, createdAt: new Date().toISOString() }]);
      setAnswerText('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to submit answer');
    } finally {
      setBusy(false);
    }
  }

  async function handleFinish() {
    setBusy(true);
    setError(null);
    try {
      await finishInterview(interviewId);
      router.push(`/interview/${interviewId}/results`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to finish interview');
      setBusy(false);
    }
  }

  const minutes = String(Math.floor(elapsedSeconds / 60)).padStart(2, '0');
  const seconds = String(elapsedSeconds % 60).padStart(2, '0');

  return (
    <main className="flex h-screen">
      <div className="flex-1 border-r border-slate-800">
        <ExcalidrawBoard onChange={handleElementsChange} />
      </div>

      <aside className="flex w-96 flex-col gap-4 overflow-y-auto p-4">
        <div>
          <p className="text-xs uppercase tracking-wide text-slate-500">Prompt</p>
          <p className="font-medium">{prompt ?? 'Loading…'}</p>
        </div>

        <div className="text-sm text-slate-400">
          Elapsed: {minutes}:{seconds}
        </div>

        {error && <p className="rounded bg-red-950 px-3 py-2 text-sm text-red-300">{error}</p>}

        <div className="flex-1 space-y-3 overflow-y-auto rounded-lg bg-slate-900 p-3">
          {transcript.length === 0 && (
            <p className="text-sm text-slate-500">
              Draw your initial architecture, then click &quot;Save snapshot &amp; get next question&quot; below.
            </p>
          )}
          {transcript.map((message, idx) => (
            <div
              key={idx}
              className={
                message.role === 'QUESTION'
                  ? 'rounded bg-indigo-950 px-3 py-2 text-sm'
                  : 'ml-4 rounded bg-slate-800 px-3 py-2 text-sm'
              }
            >
              <p className="mb-1 text-xs uppercase tracking-wide text-slate-500">
                {message.role === 'QUESTION' ? 'Interviewer' : 'You'}
              </p>
              {message.content}
            </div>
          ))}
        </div>

        {openQuestion && (
          <div className="space-y-2">
            <textarea
              value={answerText}
              onChange={(e) => setAnswerText(e.target.value)}
              placeholder="Type your answer…"
              className="w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-sm outline-none focus:border-indigo-500"
              rows={3}
            />
            <button
              onClick={handleAnswer}
              disabled={busy || !answerText.trim()}
              className="w-full rounded bg-indigo-600 py-2 text-sm font-medium hover:bg-indigo-500 disabled:opacity-50"
            >
              Submit answer
            </button>
          </div>
        )}

        <textarea
          value={note}
          onChange={(e) => setNote(e.target.value)}
          placeholder="Optional note about your current diagram…"
          className="w-full rounded border border-slate-700 bg-slate-800 px-3 py-2 text-sm outline-none focus:border-indigo-500"
          rows={2}
        />

        <button
          onClick={handleSnapshot}
          disabled={busy}
          className="w-full rounded bg-slate-700 py-2 text-sm font-medium hover:bg-slate-600 disabled:opacity-50"
        >
          Save snapshot &amp; get next question
        </button>

        <button
          onClick={handleFinish}
          disabled={busy}
          className="w-full rounded bg-emerald-700 py-2 text-sm font-medium hover:bg-emerald-600 disabled:opacity-50"
        >
          Finish interview
        </button>
      </aside>
    </main>
  );
}
