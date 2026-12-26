import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Package,
  Boxes,
  Users,
  ClipboardList,
  Receipt,
  Palette,
  Paintbrush,
  TrendingUp,
  BarChart3,
  Truck,
  Wallet,
  UserCog,
  AlertTriangle,
  CheckCircle2,
  RefreshCw,
} from 'lucide-react';
import { dashboardService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useAuth } from '../store/AuthContext';
import type { DashboardStats } from '../types';
import { formatCurrency, formatDate } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState } from '../components/ui/Common';

const QUICK_MODULES = [
  { to: '/inventory', label: 'Inventory', icon: Package, color: 'text-brand dark:text-indigo-400' },
  { to: '/billing', label: 'Quick Bill', icon: Receipt, color: 'text-emerald-600 dark:text-emerald-400' },
  { to: '/ai/wall-visualizer', label: 'AI Wall Visualizer', icon: Paintbrush, color: 'text-purple-600 dark:text-purple-400' },
  { to: '/ai/color-predictor', label: 'AI Color Predictor', icon: Palette, color: 'text-pink-600 dark:text-pink-400' },
  { to: '/ai/business-forecast', label: 'AI Business Forecast', icon: TrendingUp, color: 'text-teal-600 dark:text-teal-400' },
  { to: '/analytics', label: 'Sales Analytics', icon: BarChart3, color: 'text-amber-600 dark:text-amber-400' },
  { to: '/customers', label: 'Customers', icon: Users, color: 'text-blue-600 dark:text-blue-400' },
  { to: '/purchase-orders', label: 'Purchase Orders', icon: ClipboardList, color: 'text-orange-600 dark:text-orange-400' },
  { to: '/suppliers', label: 'Suppliers', icon: Truck, color: 'text-cyan-600 dark:text-cyan-400' },
  { to: '/expenses', label: 'Expenses', icon: Wallet, color: 'text-red-600 dark:text-red-400' },
  { to: '/employees', label: 'Staff', icon: UserCog, color: 'text-emerald-600 dark:text-emerald-400' },
];

export function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadStats = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await dashboardService.getStats();
      if (res.status === 'success' && res.data) {
        setStats(res.data);
      } else {
        setError(res.message || 'Failed to load dashboard stats');
      }
    } catch (err) {
      setError(getErrorMessage(err, 'Could not fetch dashboard stats'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadStats();
  }, [loadStats]);

  return (
    <div>
      <PageHeader
        title={`Welcome, ${user?.name || 'Admin'}`}
        subtitle="Live business overview synced with your MySQL database"
        actions={
          <button onClick={loadStats} className="btn-secondary" disabled={loading}>
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadStats} />}

      {/* Hero Revenue Banner */}
      <div className="mb-6 rounded-2xl bg-brand p-6 text-white shadow-md">
        <div className="flex flex-col gap-5 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-xs font-medium uppercase tracking-wider text-indigo-200">Today&apos;s Sales</p>
            <p className="mt-1 text-3xl font-bold tracking-tight">
              {loading && !stats ? '—' : formatCurrency(stats?.sales_today ?? 0)}
            </p>
          </div>
          <div className="sm:text-right">
            <p className="text-xs font-medium uppercase tracking-wider text-indigo-200">Monthly Revenue</p>
            <p className="mt-1 text-2xl font-bold text-emerald-300">
              {loading && !stats ? '—' : formatCurrency(stats?.sales_monthly ?? 0)}
            </p>
          </div>
        </div>
        <div className="mt-5 flex flex-wrap items-center justify-between gap-2 border-t border-white/15 pt-4 text-xs">
          <span className="text-indigo-100">
            Total Sales: <strong className="text-white">{formatCurrency(stats?.sales_total ?? 0)}</strong>
          </span>
          <span className="text-red-200">
            Total Expenses: <strong className="text-white">{formatCurrency(stats?.total_expenses ?? 0)}</strong>
          </span>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="mb-6 grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div className="card p-4 flex items-center gap-3.5">
          <div className="rounded-xl bg-indigo-50 dark:bg-indigo-950/60 p-3">
            <Package className="h-5 w-5 text-brand dark:text-indigo-400" />
          </div>
          <div>
            <p className="text-2xl font-bold text-slate-900 dark:text-white">{stats?.total_products ?? 0}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">Products</p>
          </div>
        </div>
        <div className="card p-4 flex items-center gap-3.5">
          <div className="rounded-xl bg-emerald-50 dark:bg-emerald-950/60 p-3">
            <Boxes className="h-5 w-5 text-emerald-600 dark:text-emerald-400" />
          </div>
          <div>
            <p className="text-2xl font-bold text-slate-900 dark:text-white">{stats?.available_stock ?? 0}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">Stock Units</p>
          </div>
        </div>
        <div className="card p-4 flex items-center gap-3.5">
          <div className="rounded-xl bg-teal-50 dark:bg-teal-950/60 p-3">
            <Users className="h-5 w-5 text-teal-600 dark:text-teal-400" />
          </div>
          <div>
            <p className="text-2xl font-bold text-slate-900 dark:text-white">{stats?.total_customers ?? 0}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">Customers</p>
          </div>
        </div>
        <div className="card p-4 flex items-center gap-3.5">
          <div className="rounded-xl bg-amber-50 dark:bg-amber-950/60 p-3">
            <ClipboardList className="h-5 w-5 text-amber-600 dark:text-amber-400" />
          </div>
          <div>
            <p className="text-2xl font-bold text-slate-900 dark:text-white">{stats?.pending_orders ?? 0}</p>
            <p className="text-xs text-slate-500 dark:text-slate-400">Pending POs</p>
          </div>
        </div>
      </div>

      {/* Stock Alert */}
      {stats && (
        <Link
          to="/inventory?filter=low"
          className={`mb-6 flex items-center gap-3 rounded-xl border px-4 py-3 text-sm font-medium transition hover:opacity-90 ${
            stats.out_of_stock_count > 0 || stats.low_stock_count > 0
              ? 'border-red-200 bg-red-50 text-red-800 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-200'
              : 'border-emerald-200 bg-emerald-50 text-emerald-800 dark:border-emerald-900/60 dark:bg-emerald-950/40 dark:text-emerald-200'
          }`}
        >
          {stats.out_of_stock_count > 0 || stats.low_stock_count > 0 ? (
            <>
              <AlertTriangle className="h-4 w-4 shrink-0" />
              <span>
                Stock Alert: {stats.low_stock_count} low-stock and {stats.out_of_stock_count} out-of-stock product(s). Click to review.
              </span>
            </>
          ) : (
            <>
              <CheckCircle2 className="h-4 w-4 shrink-0" />
              <span>All {stats.total_products} inventory item(s) are well stocked.</span>
            </>
          )}
        </Link>
      )}

      {/* Quick Modules */}
      <div className="mb-6">
        <h2 className="mb-3 text-base font-semibold text-slate-900 dark:text-white">Quick Modules</h2>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
          {QUICK_MODULES.map((m) => {
            const Icon = m.icon;
            return (
              <Link
                key={m.to}
                to={m.to}
                className="card flex flex-col items-center justify-center gap-2 p-4 text-center transition hover:-translate-y-0.5 hover:border-brand/40 hover:shadow-md"
              >
                <Icon className={`h-6 w-6 ${m.color}`} />
                <span className="text-xs font-semibold text-slate-700 dark:text-slate-200">{m.label}</span>
              </Link>
            );
          })}
        </div>
      </div>

      {/* Recent Transactions */}
      <div className="card overflow-hidden">
        <div className="flex items-center justify-between border-b border-surface-strokeLight dark:border-surface-strokeDark px-5 py-4">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white">Recent Transactions</h2>
          <Link to="/orders" className="text-xs font-semibold text-brand dark:text-indigo-400 hover:underline">
            View All
          </Link>
        </div>
        {loading && !stats ? (
          <TableSkeleton rows={4} cols={4} />
        ) : !stats?.recent_sales?.length ? (
          <EmptyState
            title="No transactions yet"
            description="Create your first bill in Quick Bill to see sales activity here."
            action={
              <Link to="/billing" className="btn-primary text-xs">
                Open Quick Bill
              </Link>
            }
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase tracking-wider text-slate-500 dark:text-slate-400">
                <tr>
                  <th className="px-5 py-3">Bill #</th>
                  <th className="px-5 py-3">Item</th>
                  <th className="px-5 py-3">Qty</th>
                  <th className="px-5 py-3">Date</th>
                  <th className="px-5 py-3 text-right">Amount</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {stats.recent_sales.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-medium text-brand dark:text-indigo-300">#{s.id}</td>
                    <td className="px-5 py-3 font-medium text-slate-800 dark:text-slate-100">{s.item_name}</td>
                    <td className="px-5 py-3 text-slate-600 dark:text-slate-300">{s.quantity}</td>
                    <td className="px-5 py-3 text-slate-500 dark:text-slate-400">{formatDate(s.sale_date)}</td>
                    <td className="px-5 py-3 text-right font-semibold text-emerald-600 dark:text-emerald-400">
                      {formatCurrency(Number(s.total_price))}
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
