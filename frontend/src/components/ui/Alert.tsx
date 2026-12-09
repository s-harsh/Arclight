'use client';

import { AnimatePresence, motion } from 'framer-motion';
import { AlertTriangle, CheckCircle2, Info } from 'lucide-react';
import { cn } from '@/lib/cn';

type Tone = 'error' | 'success' | 'info';

const toneConfig: Record<Tone, { classes: string; icon: typeof AlertTriangle }> = {
  error: { classes: 'bg-red-950/60 text-red-300 ring-1 ring-inset ring-red-900', icon: AlertTriangle },
  success: {
    classes: 'bg-emerald-950/60 text-emerald-300 ring-1 ring-inset ring-emerald-900',
    icon: CheckCircle2,
  },
  info: { classes: 'bg-brand-950/60 text-brand-300 ring-1 ring-inset ring-brand-900', icon: Info },
};

export default function Alert({
  tone = 'error',
  children,
  className,
}: {
  tone?: Tone;
  children: React.ReactNode;
  className?: string;
}) {
  const { classes, icon: Icon } = toneConfig[tone];
  return (
    <AnimatePresence>
      {children && (
        <motion.div
          initial={{ opacity: 0, height: 0, marginBottom: 0 }}
          animate={{ opacity: 1, height: 'auto', marginBottom: 16 }}
          exit={{ opacity: 0, height: 0, marginBottom: 0 }}
          className={cn('flex items-start gap-2 overflow-hidden rounded-lg px-3 py-2.5 text-sm', classes, className)}
        >
          <Icon className="mt-0.5 h-4 w-4 shrink-0" />
          <span className="break-words">{children}</span>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
