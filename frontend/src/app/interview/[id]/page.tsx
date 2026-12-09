'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { Bot, Camera, Clock, Flag, Send, User } from 'lucide-react';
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
import Button from '@/components/ui/Button';
import Alert from '@/components/ui/Alert';
import Skeleton from '@/components/ui/Skeleton';
import { Boxes } from 'lucide-react';

function Bubble({ message }: { message: TranscriptMessage }) {
  const isQuestion = message.role === 'QUESTION';
  return (
    <motion.div
      initial={{ opacity: 0, y: 6 }}
      animate={{ opacity: 1, y: 0 }}
      className={`flex gap-2 ${isQuestion ? '' : 'flex-row-reverse'}`}
    >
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
    </motion.div>
  );
}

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
  const transcriptEndRef = useRef<HTMLDivElement>(null);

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

  useEffect(() => {
    transcriptEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [transcript]);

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
    <main className="flex h-screen bg-slate-950">
      <div className="relative flex-1 border-r border-slate-800">
        <div className="absolute left-4 top-4 z-10 flex items-center gap-2 rounded-lg border border-slate-800 bg-slate-900/90 px-3 py-1.5 text-xs text-slate-400 backdrop-blur">
          <Link href="/dashboard" className="flex items-center gap-1.5 hover:text-slate-200">
            <Boxes className="h-3.5 w-3.5 text-brand-400" />
            ArchitectAI
          </Link>
        </div>
        <ExcalidrawBoard onChange={handleElementsChange} />
      </div>

      <aside className="flex w-[26rem] flex-col gap-4 overflow-hidden p-4">
        <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-4">
          <p className="mb-1 text-[11px] font-medium uppercase tracking-wider text-slate-500">Prompt</p>
          {prompt ? (
            <p className="text-sm font-medium leading-snug text-slate-100">{prompt}</p>
          ) : (
            <Skeleton className="h-5 w-full" />
          )}
          <div className="mt-3 flex items-center gap-1.5 text-xs text-slate-500">
            <Clock className="h-3.5 w-3.5" />
            {minutes}:{seconds} elapsed
          </div>
        </div>

        <Alert tone="error">{error}</Alert>

        <div className="flex-1 space-y-3 overflow-y-auto rounded-xl border border-slate-800 bg-slate-900/40 p-3">
          {transcript.length === 0 && (
            <p className="px-1 text-sm leading-relaxed text-slate-500">
              Draw your initial architecture on the whiteboard, then click &ldquo;Save snapshot &amp; get next
              question&rdquo; below to start the conversation.
            </p>
          )}
          {transcript.map((message, idx) => (
            <Bubble key={idx} message={message} />
          ))}
          <div ref={transcriptEndRef} />
        </div>

        {openQuestion && (
          <div className="space-y-2">
            <textarea
              value={answerText}
              onChange={(e) => setAnswerText(e.target.value)}
              placeholder="Type your answer…"
              rows={3}
              className="w-full rounded-lg border border-slate-700 bg-slate-800/80 px-3 py-2 text-sm text-slate-100 outline-none transition-colors placeholder:text-slate-500 focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20"
            />
            <Button onClick={handleAnswer} disabled={busy || !answerText.trim()} fullWidth>
              <Send className="h-4 w-4" />
              Submit answer
            </Button>
          </div>
        )}

        <div className="space-y-2 border-t border-slate-800 pt-3">
          <textarea
            value={note}
            onChange={(e) => setNote(e.target.value)}
            placeholder="Optional note about your current diagram…"
            rows={2}
            className="w-full rounded-lg border border-slate-700 bg-slate-800/80 px-3 py-2 text-sm text-slate-100 outline-none transition-colors placeholder:text-slate-500 focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20"
          />
          <div className="flex gap-2">
            <Button variant="secondary" onClick={handleSnapshot} loading={busy} fullWidth>
              {!busy && <Camera className="h-4 w-4" />}
              Save snapshot
            </Button>
            <Button variant="success" onClick={handleFinish} disabled={busy} fullWidth>
              <Flag className="h-4 w-4" />
              Finish
            </Button>
          </div>
        </div>
      </aside>
    </main>
  );
}
