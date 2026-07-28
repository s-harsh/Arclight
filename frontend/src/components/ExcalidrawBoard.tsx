'use client';

import dynamic from 'next/dynamic';
import '@excalidraw/excalidraw/index.css';

const Excalidraw = dynamic(
  async () => (await import('@excalidraw/excalidraw')).Excalidraw,
  { ssr: false },
);

interface ExcalidrawBoardProps {
  onChange: (elements: readonly unknown[]) => void;
}

export default function ExcalidrawBoard({ onChange }: ExcalidrawBoardProps) {
  return (
    <div className="h-full w-full">
      <Excalidraw onChange={(elements) => onChange(elements)} />
    </div>
  );
}
