'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { getToken } from '@/lib/auth';
import { getInterviewDetail, type InterviewDetail } from '@/lib/api';

export default function ResultsPage() {
  const router = useRouter();
  const params = useParams<{ id: string }>();
  const interviewId = params.id;

  const [detail, setDetail] = useState<InterviewDetail | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!getToken()) {
      router.replace('/login');
      return;
    }
    getInterviewDetail(interviewId)
      .then(setDetail)
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load results'));
  }, [interviewId, router]);

  if (error) {
    return (
      <main className="mx-auto max-w-2xl px-6 py-12">
        <p className="rounded bg-red-950 px-3 py-2 text-sm text-red-300">{error}</p>
      </main>
    );
  }

  if (!detail) {
    return (
      <main className="mx-auto max-w-2xl px-6 py-12">
        <p className="text-slate-400">Loading…</p>
      </main>
    );
  }

  return (
    <main className="mx-auto max-w-2xl px-6 py-12">
      <Link href="/dashboard" className="text-sm text-indigo-400 hover:underline">
        &larr; Back to dashboard
      </Link>
      <h1 className="mt-4 text-2xl font-semibold">{detail.prompt}</h1>
      <p className="mb-6 text-sm text-slate-400">
        {detail.status === 'FINISHED' ? 'Finished' : 'In progress'}
        {detail.finishedAt ? ` · ${new Date(detail.finishedAt).toLocaleString()}` : ''}
      </p>

      {Object.keys(detail.scores).length > 0 && (
        <div className="mb-6 grid grid-cols-2 gap-3">
          {Object.entries(detail.scores).map(([dimension, score]) => (
            <div key={dimension} className="rounded-lg bg-slate-900 p-4">
              <p className="text-xs uppercase tracking-wide text-slate-500">{dimension}</p>
              <p className="text-3xl font-semibold">{score}</p>
            </div>
          ))}
        </div>
      )}

      {detail.feedback && (
        <div className="mb-6 rounded-lg bg-slate-900 p-4">
          <p className="mb-1 text-xs uppercase tracking-wide text-slate-500">Feedback</p>
          <p className="text-sm">{detail.feedback}</p>
        </div>
      )}

      <div className="space-y-3">
        <p className="text-xs uppercase tracking-wide text-slate-500">Transcript</p>
        {detail.transcript.map((message, idx) => (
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
    </main>
  );
}
