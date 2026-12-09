'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, Bot, MessageSquareText, User } from 'lucide-react';
import { getToken } from '@/lib/auth';
import { getInterviewDetail, type InterviewDetail, type TranscriptMessage } from '@/lib/api';
import Header from '@/components/Header';
import Badge from '@/components/ui/Badge';
import Alert from '@/components/ui/Alert';
import Skeleton from '@/components/ui/Skeleton';
import { Card, CardBody, CardHeader } from '@/components/ui/Card';

function scoreTone(score: number) {
  if (score >= 75) return { bar: 'bg-emerald-500', text: 'text-emerald-400' };
  if (score >= 50) return { bar: 'bg-amber-500', text: 'text-amber-400' };
  return { bar: 'bg-red-500', text: 'text-red-400' };
}

function ScoreBar({ dimension, score, delay }: { dimension: string; score: number; delay: number }) {
  const tone = scoreTone(score);
  return (
    <div>
      <div className="mb-1.5 flex items-baseline justify-between">
        <p className="text-xs font-medium uppercase tracking-wider text-slate-500">{dimension}</p>
        <p className={`text-lg font-semibold ${tone.text}`}>{score}</p>
      </div>
      <div className="h-2 overflow-hidden rounded-full bg-slate-800">
        <motion.div
          initial={{ width: 0 }}
          animate={{ width: `${score}%` }}
          transition={{ duration: 0.6, delay, ease: 'easeOut' }}
          className={`h-full rounded-full ${tone.bar}`}
        />
      </div>
    </div>
  );
}

function Bubble({ message }: { message: TranscriptMessage }) {
  const isQuestion = message.role === 'QUESTION';
  return (
    <div className={`flex gap-2 ${isQuestion ? '' : 'flex-row-reverse'}`}>
      <div
        className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-full ${
          isQuestion ? 'bg-brand-500/20 text-brand-300' : 'bg-slate-700 text-slate-300'
        }`}
      >
        {isQuestion ? <Bot className="h-3.5 w-3.5" /> : <User className="h-3.5 w-3.5" />}
      </div>
      <div
        className={`max-w-[85%] rounded-xl px-3 py-2 text-sm leading-relaxed ${
          isQuestion ? 'bg-brand-950/70 text-brand-100' : 'bg-slate-800 text-slate-200'
        }`}
      >
        {message.content}
      </div>
    </div>
  );
}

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

  return (
    <>
      <Header />
      <main className="mx-auto max-w-2xl px-6 py-10">
        <Link
          href="/dashboard"
          className="mb-6 inline-flex items-center gap-1.5 text-sm text-slate-400 transition-colors hover:text-brand-300"
        >
          <ArrowLeft className="h-3.5 w-3.5" />
          Back to dashboard
        </Link>

        <Alert tone="error">{error}</Alert>

        {!detail && !error && (
          <div className="space-y-4">
            <Skeleton className="h-8 w-3/4" />
            <Skeleton className="h-4 w-1/2" />
            <div className="grid grid-cols-2 gap-3">
              <Skeleton className="h-24 rounded-xl" />
              <Skeleton className="h-24 rounded-xl" />
            </div>
          </div>
        )}

        {detail && (
          <motion.div initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.3 }}>
            <h1 className="text-xl font-semibold leading-snug tracking-tight text-white">{detail.prompt}</h1>
            <div className="mt-2 mb-6 flex items-center gap-2">
              <Badge tone={detail.status === 'FINISHED' ? 'success' : 'brand'}>
                {detail.status === 'FINISHED' ? 'Finished' : 'In progress'}
              </Badge>
              {detail.finishedAt && (
                <span className="text-xs text-slate-500">{new Date(detail.finishedAt).toLocaleString()}</span>
              )}
            </div>

            {Object.keys(detail.scores).length > 0 && (
              <Card className="mb-6">
                <CardBody className="grid grid-cols-2 gap-x-6 gap-y-4">
                  {Object.entries(detail.scores).map(([dimension, score], i) => (
                    <ScoreBar key={dimension} dimension={dimension} score={score} delay={i * 0.08} />
                  ))}
                </CardBody>
              </Card>
            )}

            {detail.feedback && (
              <Card className="mb-6">
                <CardHeader className="flex items-center gap-2 py-3">
                  <MessageSquareText className="h-4 w-4 text-brand-400" />
                  <p className="text-xs font-medium uppercase tracking-wider text-slate-400">Feedback</p>
                </CardHeader>
                <CardBody>
                  <p className="text-sm leading-relaxed text-slate-200">{detail.feedback}</p>
                </CardBody>
              </Card>
            )}

            <p className="mb-3 text-xs font-medium uppercase tracking-wider text-slate-500">Transcript</p>
            <div className="space-y-3">
              {detail.transcript.map((message, idx) => (
                <Bubble key={idx} message={message} />
              ))}
            </div>
          </motion.div>
        )}
      </main>
    </>
  );
}
