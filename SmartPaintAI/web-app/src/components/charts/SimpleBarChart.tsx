import { formatShortCurrency } from '../../utils/format';

export interface BarDatum {
  label: string;
  value: number;
  color?: string;
}

const DEFAULT_COLORS = ['#1A237E', '#00796B', '#2E7D32', '#EF6C00', '#6A1B9A', '#FF4081'];

export function SimpleBarChart({
  data,
  prefix = '₹',
  emptyText = 'No chart data yet',
}: {
  data: BarDatum[];
  prefix?: string;
  emptyText?: string;
}) {
  if (!data.length) {
    return (
      <div className="flex h-48 items-center justify-center rounded-lg border border-dashed border-surface-strokeLight dark:border-surface-strokeDark text-sm text-slate-400">
        {emptyText}
      </div>
    );
  }

  const maxVal = Math.max(...data.map((d) => d.value), 1);

  return (
    <div className="w-full overflow-x-auto">
      <div className="flex h-56 min-w-[320px] items-end justify-around gap-3 border-b border-surface-strokeLight dark:border-surface-strokeDark px-2 pt-6 pb-2">
        {data.map((d, i) => {
          const pct = Math.max(d.value > 0 ? 4 : 0, Math.round((d.value / maxVal) * 100));
          const color = d.color || DEFAULT_COLORS[i % DEFAULT_COLORS.length];
          return (
            <div key={`${d.label}-${i}`} className="group flex flex-1 max-w-[84px] flex-col items-center gap-1.5 h-full justify-end">
              <span className="text-[11px] font-semibold text-slate-600 dark:text-slate-300 whitespace-nowrap">
                {prefix === '₹' ? formatShortCurrency(d.value) : `${prefix}${d.value.toFixed(0)}`}
              </span>
              <div className="relative flex w-full flex-1 items-end justify-center">
                <div
                  className="w-full max-w-[44px] rounded-t-md transition-all duration-300 group-hover:opacity-85"
                  style={{ height: `${pct}%`, backgroundColor: color }}
                  title={`${d.label}: ${prefix}${d.value.toFixed(2)}`}
                />
              </div>
              <span
                className="w-full truncate text-center text-[11px] text-slate-500 dark:text-slate-400"
                title={d.label}
              >
                {d.label}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}
