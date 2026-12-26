import { useCallback, useEffect, useMemo, useState } from 'react';
import { Download, Printer } from 'lucide-react';
import { billingService, expenseService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import type { Expense, Sale } from '../types';
import { daysAgoISO, exportToCsv, formatCurrency, formatDate, todayISO } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton } from '../components/ui/Common';
import { SimpleBarChart } from '../components/charts/SimpleBarChart';

type Period = 'all' | 'today' | 'week' | 'month' | 'year';

export function AnalyticsPage() {
  const [sales, setSales] = useState<Sale[]>([]);
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [period, setPeriod] = useState<Period>('all');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [salesRes, expRes] = await Promise.all([billingService.getOrders(), expenseService.getAll()]);
      if (salesRes.status === 'success' && Array.isArray(salesRes.data)) {
        setSales(salesRes.data.map((s) => ({ ...s, id: Number(s.id), quantity: Number(s.quantity), total_price: Number(s.total_price) })));
      }
      if (expRes.status === 'success' && Array.isArray(expRes.data)) {
        setExpenses(expRes.data.map((e) => ({ ...e, id: Number(e.id), amount: Number(e.amount) })));
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const { filteredSales, filteredExpenses, revenue, totalExp, topProducts } = useMemo(() => {
    const today = todayISO();
    const weekAgo = daysAgoISO(6);
    const monthAgo = daysAgoISO(29);
    const yearStart = `${today.slice(0, 4)}-01-01`;

    const inPeriod = (dateStr?: string) => {
      const d = (dateStr || '').slice(0, 10);
      if (period === 'today') return d === today;
      if (period === 'week') return d >= weekAgo && d <= today;
      if (period === 'month') return d >= monthAgo && d <= today;
      if (period === 'year') return d >= yearStart && d <= today;
      return true;
    };

    const fs = sales.filter((s) => inPeriod(s.sale_date));
    const fe = expenses.filter((e) => inPeriod(e.date));
    const rev = fs.reduce((acc, s) => acc + s.total_price, 0);
    const exp = fe.reduce((acc, e) => acc + e.amount, 0);

    const map = new Map<string, { revenue: number; qty: number }>();
    for (const s of fs) {
      const prev = map.get(s.item_name) || { revenue: 0, qty: 0 };
      map.set(s.item_name, { revenue: prev.revenue + s.total_price, qty: prev.qty + s.quantity });
    }
    const top = Array.from(map.entries())
      .map(([name, vals]) => ({ name, ...vals }))
      .sort((a, b) => b.revenue - a.revenue);

    return { filteredSales: fs, filteredExpenses: fe, revenue: rev, totalExp: exp, topProducts: top };
  }, [sales, expenses, period]);

  const handleExportCsv = () => {
    exportToCsv(
      `SmartPaint_Sales_${period}_${todayISO()}.csv`,
      ['Bill ID', 'Item', 'Quantity', 'Total Price', 'Date'],
      filteredSales.map((s) => [s.id, s.item_name, s.quantity, s.total_price.toFixed(2), s.sale_date])
    );
  };

  return (
    <div>
      <PageHeader
        title="Sales Report & Analytics"
        subtitle="Revenue, expenses, net profit & top-selling products"
        actions={
          <div className="no-print flex gap-2">
            <button onClick={() => window.print()} className="btn-secondary">
              <Printer className="h-4 w-4" />
              Print / PDF
            </button>
            <button onClick={handleExportCsv} className="btn-primary bg-emerald-600 hover:bg-emerald-700" disabled={!filteredSales.length}>
              <Download className="h-4 w-4" />
              Export CSV
            </button>
          </div>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadData} />}

      {/* Period Filters */}
      <div className="no-print mb-5 flex flex-wrap gap-2">
        {([
          ['all', 'All Time'],
          ['today', 'Today'],
          ['week', 'Last 7 Days'],
          ['month', 'Last 30 Days'],
          ['year', 'This Year'],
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

      {/* Summary Banner */}
      <div className="mb-6 grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="card bg-brand text-white p-5">
          <p className="text-xs uppercase tracking-wider text-indigo-200">Total Revenue</p>
          <p className="mt-1 text-2xl font-bold">{formatCurrency(revenue)}</p>
          <p className="mt-1 text-xs text-indigo-200">{filteredSales.length} bill(s)</p>
        </div>
        <div className="card p-5">
          <p className="text-xs uppercase tracking-wider text-slate-500">Period Expenses</p>
          <p className="mt-1 text-2xl font-bold text-red-600 dark:text-red-400">{formatCurrency(totalExp)}</p>
          <p className="mt-1 text-xs text-slate-400">{filteredExpenses.length} expense(s)</p>
        </div>
        <div className="card p-5">
          <p className="text-xs uppercase tracking-wider text-slate-500">Net (Revenue - Expenses)</p>
          <p className={`mt-1 text-2xl font-bold ${revenue - totalExp >= 0 ? 'text-emerald-600 dark:text-emerald-400' : 'text-red-600 dark:text-red-400'}`}>
            {formatCurrency(revenue - totalExp)}
          </p>
          <p className="mt-1 text-xs text-slate-400">Filtered to selected period</p>
        </div>
      </div>

      {/* Chart & Best Sellers */}
      <div className="mb-6 grid grid-cols-1 gap-5 lg:grid-cols-3">
        <div className="card p-5 lg:col-span-2">
          <h2 className="mb-3 text-sm font-semibold text-slate-900 dark:text-white">
            Top Selling Products (Revenue)
          </h2>
          <SimpleBarChart
            data={topProducts.slice(0, 6).map((p) => ({ label: p.name, value: p.revenue }))}
            emptyText="Record sales in Quick Bill to view chart"
          />
        </div>
        <div className="card p-5">
          <h2 className="mb-3 text-sm font-semibold text-slate-900 dark:text-white">Best Sellers</h2>
          {!topProducts.length ? (
            <p className="text-sm text-slate-400">No sales in this period.</p>
          ) : (
            <div className="space-y-3">
              {topProducts.slice(0, 6).map((p) => (
                <div key={p.name} className="flex items-center justify-between text-sm">
                  <div className="min-w-0 pr-3">
                    <p className="truncate font-medium text-slate-800 dark:text-slate-100">{p.name}</p>
                    <p className="text-xs text-slate-400">{p.qty} units sold</p>
                  </div>
                  <span className="font-semibold text-emerald-600 dark:text-emerald-400 whitespace-nowrap">
                    {formatCurrency(p.revenue)}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Transactions */}
      <div className="card overflow-hidden">
        <div className="border-b border-surface-strokeLight dark:border-surface-strokeDark px-5 py-3.5">
          <h2 className="text-sm font-semibold text-slate-900 dark:text-white">Transactions</h2>
        </div>
        {loading ? (
          <TableSkeleton rows={5} cols={4} />
        ) : !filteredSales.length ? (
          <p className="p-8 text-center text-sm text-slate-400">No transactions recorded for this period.</p>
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
                {filteredSales.map((s) => (
                  <tr key={s.id}>
                    <td className="px-5 py-3 text-slate-500">#{s.id}</td>
                    <td className="px-5 py-3 font-medium text-slate-900 dark:text-white">{s.item_name}</td>
                    <td className="px-5 py-3 text-center">{s.quantity}</td>
                    <td className="px-5 py-3 text-slate-500">{formatDate(s.sale_date)}</td>
                    <td className="px-5 py-3 text-right font-semibold text-emerald-600 dark:text-emerald-400">
                      {formatCurrency(s.total_price)}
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
