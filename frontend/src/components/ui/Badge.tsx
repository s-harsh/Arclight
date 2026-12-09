import { HTMLAttributes } from 'react';
import { cn } from '@/lib/cn';

type Tone = 'brand' | 'success' | 'neutral' | 'warning';

const toneClasses: Record<Tone, string> = {
  brand: 'bg-brand-500/15 text-brand-300 ring-1 ring-inset ring-brand-500/30',
  success: 'bg-emerald-500/15 text-emerald-300 ring-1 ring-inset ring-emerald-500/30',
  neutral: 'bg-slate-700/40 text-slate-300 ring-1 ring-inset ring-slate-600/40',
  warning: 'bg-amber-500/15 text-amber-300 ring-1 ring-inset ring-amber-500/30',
};

interface BadgeProps extends HTMLAttributes<HTMLSpanElement> {
  tone?: Tone;
}

export default function Badge({ className, tone = 'neutral', ...props }: BadgeProps) {
  return (
    <span
      className={cn(
        'inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-medium',
        toneClasses[tone],
        className
      )}
      {...props}
    />
  );
}
