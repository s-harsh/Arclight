import type { ShapeSummary, ConnectionSummary } from './api';

interface ExcalidrawLikeElement {
  id: string;
  type: string;
  isDeleted?: boolean;
  containerId?: string | null;
  text?: string;
  startBinding?: { elementId: string } | null;
  endBinding?: { elementId: string } | null;
}

const SHAPE_TYPES = new Set(['rectangle', 'ellipse', 'diamond']);

export function summarizeElements(elements: ExcalidrawLikeElement[]): {
  shapes: ShapeSummary[];
  connections: ConnectionSummary[];
} {
  const active = elements.filter((el) => !el.isDeleted);

  const labelByContainerId = new Map<string, string>();
  for (const el of active) {
    if (el.type === 'text' && el.containerId && el.text) {
      labelByContainerId.set(el.containerId, el.text);
    }
  }

  const shapes: ShapeSummary[] = active
    .filter((el) => SHAPE_TYPES.has(el.type))
    .map((el) => ({
      id: el.id,
      type: el.type,
      label: labelByContainerId.get(el.id) ?? '',
    }));

  const labelById = new Map(shapes.map((s) => [s.id, s.label || s.type]));

  const connections: ConnectionSummary[] = active
    .filter((el) => el.type === 'arrow' && el.startBinding?.elementId && el.endBinding?.elementId)
    .map((el) => ({
      fromLabel: labelById.get(el.startBinding!.elementId) ?? 'unknown',
      toLabel: labelById.get(el.endBinding!.elementId) ?? 'unknown',
    }));

  return { shapes, connections };
}
