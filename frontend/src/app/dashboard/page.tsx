'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { ChevronRight, LayoutDashboard, Play, Sparkles } from 'lucide-react';
import { getToken } from '@/lib/auth';
import { listInterviews, startInterview, type InterviewSummary } from '@/lib/api';
import ApiKeyPanel from '@/components/ApiKeyPanel';
import Header from '@/components/Header';
import Button from '@/components/ui/Button';
import Alert from '@/components/ui/Alert';
import Badge from '@/components/ui/Badge';
import Skeleton from '@/components/ui/Skeleton';
import { Card } from '@/components/ui/Card';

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

  return (
    <>
      <Header />
      <main className="mx-auto max-w-4xl px-6 py-10">
        <motion.div
          initial={{ opacity: 0, y: 8 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.35 }}
          className="mb-6 flex flex-wrap items-center justify-between gap-4"
        >
          <div className="flex items-center gap-2.5">
            <LayoutDashboard className="h-5 w-5 text-brand-400" />
            <h1 className="text-xl font-semibold tracking-tight text-white">Your interviews</h1>
          </div>
          <Button onClick={handleStart} loading={starting}>
            {!starting && <Play className="h-4 w-4" />}
            {starting ? 'Starting…' : 'Start new interview'}
          </Button>
        </motion.div>

        <ApiKeyPanel />

        <Alert tone="error">{error}</Alert>

        {loading ? (
          <div className="space-y-3">
            {[0, 1, 2].map((i) => (
              <Skeleton key={i} className="h-20 rounded-xl" />
            ))}
          </div>
        ) : interviews.length === 0 ? (
          <motion.div
            initial={{ opacity: 0, scale: 0.98 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ duration: 0.3, delay: 0.1 }}
          >
            <Card className="flex flex-col items-center gap-3 border-dashed px-6 py-14 text-center">
              <div className="flex h-12 w-12 items-center justify-center rounded-full bg-brand-500/10">
                <Sparkles className="h-6 w-6 text-brand-400" />
              </div>
              <div>
                <p className="font-medium text-slate-200">No interviews yet</p>
                <p className="mt-1 text-sm text-slate-500">
                  Start your first practice session — draw a system design and get real-time AI follow-ups.
                </p>
              </div>
            </Card>
          </motion.div>
        ) : (
          <ul className="space-y-3">
            {interviews.map((interview, i) => (
              <motion.li
                key={interview.id}
                initial={{ opacity: 0, y: 8 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.25, delay: i * 0.05 }}
              >
                <a
                  href={interview.status === 'FINISHED' ? `/interview/${interview.id}/results` : `/interview/${interview.id}`}
                  className="block"
                >
                  <Card className="group flex items-center justify-between gap-4 px-5 py-4 transition-all hover:-translate-y-0.5 hover:border-brand-700/60 hover:shadow-glow">
                    <div className="min-w-0">
                      <p className="truncate font-medium text-slate-100">{interview.prompt}</p>
                      <div className="mt-1.5 flex items-center gap-2">
                        <Badge tone={interview.status === 'FINISHED' ? 'success' : 'brand'}>
                          {interview.status === 'FINISHED' ? 'Finished' : 'In progress'}
                        </Badge>
                        <span className="text-xs text-slate-500">
                          started {new Date(interview.startedAt).toLocaleString()}
                        </span>
                      </div>
                    </div>
                    <ChevronRight className="h-4 w-4 shrink-0 text-slate-600 transition-colors group-hover:text-brand-400" />
                  </Card>
                </a>
              </motion.li>
            ))}
          </ul>
        )}
      </main>
    </>
  );
}
