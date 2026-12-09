'use client';

import { useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Check, ChevronDown, KeyRound, ShieldCheck } from 'lucide-react';
import { getAnthropicKey, setAnthropicKey, clearAnthropicKey } from '@/lib/anthropicKey';
import Button from '@/components/ui/Button';
import Input from '@/components/ui/Input';
import { Card, CardBody } from '@/components/ui/Card';
import Badge from '@/components/ui/Badge';

export default function ApiKeyPanel() {
  const [value, setValue] = useState('');
  const [saved, setSaved] = useState(false);
  const [expanded, setExpanded] = useState(false);

  useEffect(() => {
    const existing = getAnthropicKey();
    if (existing) {
      setValue(existing);
      setSaved(true);
    } else {
      setExpanded(true);
    }
  }, []);

  function handleSave() {
    const trimmed = value.trim();
    if (!trimmed) return;
    setAnthropicKey(trimmed);
    setSaved(true);
    setExpanded(false);
  }

  function handleClear() {
    clearAnthropicKey();
    setValue('');
    setSaved(false);
    setExpanded(true);
  }

  const masked = value ? `${value.slice(0, 7)}${'•'.repeat(Math.max(0, value.length - 11))}${value.slice(-4)}` : '';

  return (
    <Card className="mb-6">
      <button
        type="button"
        onClick={() => setExpanded((v) => !v)}
        className="flex w-full items-center justify-between gap-3 px-5 py-4 text-left"
      >
        <div className="flex items-center gap-3">
          <div
            className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-lg ${
              saved ? 'bg-emerald-500/15 text-emerald-400' : 'bg-slate-800 text-slate-400'
            }`}
          >
            <KeyRound className="h-4.5 w-4.5" />
          </div>
          <div>
            <p className="flex items-center gap-2 text-sm font-medium text-slate-100">
              Anthropic API key
              {saved ? (
                <Badge tone="success">
                  <Check className="h-3 w-3" /> Connected
                </Badge>
              ) : (
                <Badge tone="warning">Required for AI</Badge>
              )}
            </p>
            <p className="text-xs text-slate-500">{saved ? masked : 'No key set — add yours to generate real content'}</p>
          </div>
        </div>
        <ChevronDown className={`h-4 w-4 shrink-0 text-slate-500 transition-transform ${expanded ? 'rotate-180' : ''}`} />
      </button>

      <AnimatePresence initial={false}>
        {expanded && (
          <motion.div
            initial={{ height: 0, opacity: 0 }}
            animate={{ height: 'auto', opacity: 1 }}
            exit={{ height: 0, opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="overflow-hidden"
          >
            <CardBody className="pt-0">
              <div className="mb-3 flex items-start gap-2 rounded-lg bg-slate-800/50 px-3 py-2.5 text-xs text-slate-400">
                <ShieldCheck className="mt-0.5 h-3.5 w-3.5 shrink-0 text-brand-400" />
                <span>
                  This is a free public demo with no server-side AI key. Your key is stored only in this browser and
                  sent directly with your requests — it is never stored on our servers, logged, or shared.
                </span>
              </div>
              <div className="flex gap-2">
                <Input
                  type="password"
                  value={value}
                  onChange={(e) => setValue(e.target.value)}
                  placeholder="sk-ant-…"
                  autoComplete="off"
                  className="flex-1"
                />
                <Button onClick={handleSave} disabled={!value.trim()}>
                  Save
                </Button>
                {saved && (
                  <Button variant="secondary" onClick={handleClear}>
                    Clear
                  </Button>
                )}
              </div>
            </CardBody>
          </motion.div>
        )}
      </AnimatePresence>
    </Card>
  );
}
