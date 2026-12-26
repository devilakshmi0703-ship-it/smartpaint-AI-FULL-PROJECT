import { useCallback, useEffect, useMemo, useState } from 'react';
import { RefreshCw, Search } from 'lucide-react';
import { billingService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import type { Sale } from '../types';
import { daysAgoISO, formatCurrency, formatDate, todayISO } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState } from '../components/ui/Common';

type Period = 'all' | 'today' | 'week' | 'month';

export function OrdersPage() {
  const [orders, setOrders] = useState<Sale[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [period, setPeriod] = useState<Period>('all');
  const [search, setSearch] = useState('');

  const loadOrders = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await billingService.getOrders();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setOrders(
          res.data.map((o) => ({
            ...o,
            id: Number(o.id),
            quantity: Number(o.quantity),
            total_price: Number(o.total_price),
          }))
        );
      } else {
        setError(res.message || 'Failed to load orders');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    const today = todayISO();
    const weekAgo = daysAgoISO(6);
    const monthAgo = daysAgoISO(29);
    return orders.filter((o) => {
      const d = (o.sale_date || '').slice(0, 10);
      if (period === 'today' && d !== today) return false;
      if (period === 'week' && d < weekAgo) return false;
      if (period === 'month' && d < monthAgo) return false;
      if (q && !o.item_name.toLowerCase().includes(q) && !String(o.id).includes(q)) return false;
      return true;
    });
  }, [orders, period, search]);

  const totalAmount = filtered.reduce((sum, o) => sum + o.total_price, 0);

  return (
    <div>
      <PageHeader
        title="Order History"
        subtitle={`${filtered.length} bill(s) • Total: ${formatCurrency(totalAmount)}`}
        actions={
          <button onClick={loadOrders} className="btn-secondary" disabled={loading}>
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadOrders} />}

      <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="relative flex-1 max-w-md">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            className="input pl-9"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search bill # or item name..."
          />
        </div>
        <div className="flex flex-wrap gap-2">
          {([
            ['all', 'All Time'],
            ['today', 'Today'],
            ['week', 'This Week'],
            ['month', 'This Month'],
          ] as [Period, string][]).map(([key, label]) => (
            <button
              key={key}
              onClick={() => setPeriod(key)}
              className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                period === key
                  ? 'bg-brand text-white'
                  : 'bg-white dark:bg-surface-cardDark text-slate-600 dark:text-slate-300 border border-surface-strokeLight dark:border-surface-strokeDark'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={6} cols={5} />
        ) : !filtered.length ? (
          <EmptyState title="No bills found" description="No transactions match the selected filter." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Bill #</th>
                  <th className="px-5 py-3">Item</th>
                  <th className="px-5 py-3 text-center">Qty</th>
                  <th className="px-5 py-3">Date</th>
                  <th className="px-5 py-3 text-right">Amount</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {filtered.map((o) => (
                  <tr key={o.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-medium text-brand dark:text-indigo-300">#{o.id}</td>
                    <td className="px-5 py-3 font-medium text-slate-900 dark:text-white">{o.item_name}</td>
                    <td className="px-5 py-3 text-center">{o.quantity}</td>
                    <td className="px-5 py-3 text-slate-500 dark:text-slate-400">{formatDate(o.sale_date)}</td>
                    <td className="px-5 py-3 text-right font-semibold text-emerald-600 dark:text-emerald-400">
                      {formatCurrency(o.total_price)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
