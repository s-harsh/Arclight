'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { getToken, clearToken } from '@/lib/auth';
import { listInterviews, startInterview, type InterviewSummary } from '@/lib/api';
import ApiKeyPanel from '@/components/ApiKeyPanel';

export default function DashboardPage() {
  const router = useRouter();
  const [interviews, setInterviews] = useState<InterviewSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!getToken()) {
      router.replace('/login');
      return;
    }
    listInterviews()
      .then(setInterviews)
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load interviews'))
      .finally(() => setLoading(false));
  }, [router]);

  async function handleStart() {
    setStarting(true);
    setError(null);
    try {
      const { interviewId } = await startInterview();
      router.push(`/interview/${interviewId}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to start interview');
      setStarting(false);
    }
  }

  function handleLogout() {
    clearToken();
    router.replace('/login');
  }

  return (
    <main className="mx-auto max-w-3xl px-6 py-12">
      <div className="mb-8 flex items-center justify-between">
        <h1 className="text-2xl font-semibold">Your interviews</h1>
        <button onClick={handleLogout} className="text-sm text-slate-400 hover:text-slate-200">
          Log out
        </button>
      </div>

      <ApiKeyPanel />

      {error && <p className="mb-4 rounded bg-red-950 px-3 py-2 text-sm text-red-300">{error}</p>}

      <button
        onClick={handleStart}
        disabled={starting}
        className="mb-8 rounded bg-indigo-600 px-4 py-2 font-medium hover:bg-indigo-500 disabled:opacity-50"
      >
        {starting ? 'Starting…' : 'Start New Interview'}
      </button>

      {loading ? (
        <p className="text-slate-400">Loading…</p>
      ) : interviews.length === 0 ? (
        <p className="text-slate-400">No interviews yet — start your first one above.</p>
      ) : (
        <ul className="space-y-3">
          {interviews.map((interview) => (
            <li key={interview.id} className="rounded-lg bg-slate-900 p-4">
              <a
                href={interview.status === 'FINISHED' ? `/interview/${interview.id}/results` : `/interview/${interview.id}`}
                className="block"
              >
                <p className="font-medium">{interview.prompt}</p>
                <p className="text-sm text-slate-400">
                  {interview.status === 'FINISHED' ? 'Finished' : 'In progress'} · started{' '}
                  {new Date(interview.startedAt).toLocaleString()}
                </p>
              </a>
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
