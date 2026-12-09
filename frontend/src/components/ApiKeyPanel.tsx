'use client';

import { useEffect, useState } from 'react';
import { getAnthropicKey, setAnthropicKey, clearAnthropicKey } from '@/lib/anthropicKey';

export default function ApiKeyPanel() {
  const [value, setValue] = useState('');
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    const existing = getAnthropicKey();
    if (existing) {
      setValue(existing);
      setSaved(true);
    }
  }, []);

  function handleSave() {
    const trimmed = value.trim();
    if (!trimmed) return;
    setAnthropicKey(trimmed);
    setSaved(true);
  }

  function handleClear() {
    clearAnthropicKey();
    setValue('');
    setSaved(false);
  }

  return (
    <div className="mb-8 rounded-lg border border-slate-800 bg-slate-900 p-4">
      <p className="mb-1 text-sm font-medium">Your Anthropic API key (optional)</p>
      <p className="mb-3 text-xs text-slate-400">
        This is a free public demo with no server-side AI key. Paste your own Anthropic API key
        to generate real interview content with it. Your key is stored only in your browser and
        sent directly with your requests to generate interview content — it is never stored on
        our servers, logged, or shared.
      </p>
      <div className="flex gap-2">
        <input
          type="password"
          value={value}
          onChange={(e) => {
            setValue(e.target.value);
            setSaved(false);
          }}
          placeholder="sk-ant-..."
          autoComplete="off"
          className="flex-1 rounded border border-slate-700 bg-slate-800 px-3 py-2 text-sm outline-none focus:border-indigo-500"
        />
        <button
          onClick={handleSave}
          disabled={!value.trim()}
          className="rounded bg-indigo-600 px-3 py-2 text-sm font-medium hover:bg-indigo-500 disabled:opacity-50"
        >
          Save
        </button>
        {saved && (
          <button
            onClick={handleClear}
            className="rounded bg-slate-700 px-3 py-2 text-sm font-medium hover:bg-slate-600"
          >
            Clear
          </button>
        )}
      </div>
      <p className="mt-2 text-xs text-slate-500">
        {saved
          ? 'Key saved in this browser — it will be used for new interview actions.'
          : 'No key set — "Start New Interview" will use demo mode and likely show an AI-unavailable error.'}
      </p>
    </div>
  );
}
