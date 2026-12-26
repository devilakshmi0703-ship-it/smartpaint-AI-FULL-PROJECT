import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { RefreshCw, Palette } from 'lucide-react';
import { billingService, productService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { analyzeBusinessForecast } from '../utils/aiEngines';
import type { Product, Sale } from '../types';
import { formatCurrency } from '../utils/format';
import { PageHeader, ErrorBanner, LoadingSpinner } from '../components/ui/Common';
import { SimpleBarChart } from '../components/charts/SimpleBarChart';

export function BusinessForecastPage() {
  const [sales, setSales] = useState<Sale[]>([]);
  const [inventory, setInventory] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [salesRes, prodRes] = await Promise.all([billingService.getOrders(), productService.getAll()]);
      if (salesRes.status === 'success' && Array.isArray(salesRes.data)) {
        setSales(salesRes.data.map((s) => ({ ...s, id: Number(s.id), quantity: Number(s.quantity), total_price: Number(s.total_price) })));
      }
      if (prodRes.status === 'success' && Array.isArray(prodRes.data)) {
        setInventory(prodRes.data.map((p) => ({ ...p, id: Number(p.id), price: Number(p.price), quantity: Number(p.quantity) })));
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

  const report = useMemo(() => analyzeBusinessForecast(sales, inventory), [sales, inventory]);

  const chartData = useMemo(() => {
    if (!report.hasSufficientData) return [];
    const recent = report.dailySeries.slice(-6).map((d) => ({
      label: d.date.slice(5),
      value: d.total,
      color: '#1A237E',
    }));
    recent.push({ label: 'Fcst/d', value: report.forecast7d / 7, color: '#2E7D32' });
    return recent;
  }, [report]);

  return (
    <div>
      <PageHeader
        title="AI Business Forecast"
        subtitle="OLS linear regression + EWMA forecasting powered by your real sales history"
        actions={
          <div className="flex gap-2">
            <Link to="/ai/color-predictor" className="btn-secondary">
              <Palette className="h-4 w-4" />
              Color AI
            </Link>
            <button onClick={loadData} className="btn-primary" disabled={loading}>
              <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
              Refresh Forecast
            </button>
          </div>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadData} />}

      {loading ? (
        <LoadingSpinner label="Analyzing historical sales & stock velocity..." />
      ) : (
        <div className="space-y-6">
          {/* Hero Forecast Banner */}
          <div className="rounded-2xl bg-brand p-6 text-white shadow-md">
            <p className="text-xs uppercase tracking-wider text-indigo-200">30-Day Revenue Forecast</p>
            <p className="mt-1 text-3xl font-bold">
              {report.hasSufficientData ? formatCurrency(report.forecast30d) : 'Need more data'}
            </p>
            <div className="mt-4 flex flex-wrap gap-6 text-sm">
              <span className="text-emerald-300">
                7-Day: <strong>{report.hasSufficientData ? formatCurrency(report.forecast7d) : 'N/A'}</strong>
              </span>
              <span className="text-indigo-100">
                Confidence: <strong>{report.hasSufficientData ? `${report.confidencePct.toFixed(0)}%` : 'N/A'}</strong>
              </span>
              <span className="text-amber-300">
                Trend: <strong>{report.trendLabel}</strong>
              </span>
            </div>
          </div>

          {/* Explanation */}
          <div className="card p-4 text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
            {report.explanation}
          </div>

          {/* Chart */}
          <div className="card p-5">
            <h2 className="mb-3 text-sm font-semibold text-slate-900 dark:text-white">
              Historical Daily Revenue &amp; Forecast
            </h2>
            <SimpleBarChart data={chartData} emptyText="Not enough historical days yet" />
          </div>

          {/* Reorder & Velocity */}
          <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
            <div className="card p-5">
              <h2 className="mb-3 text-sm font-semibold text-amber-600 dark:text-amber-400">
                Stock Replenishment Suggestions
              </h2>
              {!report.hasSufficientData ? (
                <p className="text-sm text-slate-400">Record bills across 2+ days to unlock replenishment suggestions.</p>
              ) : !report.reorderSuggestions.length ? (
                <p className="text-sm text-emerald-600 dark:text-emerald-400">All tracked products have sufficient stock for 14+ days.</p>
              ) : (
                <ul className="space-y-2.5 text-sm">
                  {report.reorderSuggestions.map((p) => (
                    <li key={p.name} className="rounded-lg border border-surface-strokeLight dark:border-surface-strokeDark p-3">
                      <div className="font-semibold text-slate-900 dark:text-white">
                        {p.daysLeft <= 5 && <span className="text-red-600 mr-1">[URGENT]</span>}
                        {p.name}
                      </div>
                      <p className="text-xs text-slate-500 mt-0.5">
                        {p.currentStock} left (~{Math.min(99, p.daysLeft)} days) • Order {p.suggestedReorder} units (est. {formatCurrency(p.estCost)})
                      </p>
                    </li>
                  ))}
                </ul>
              )}
            </div>

            <div className="card p-5 space-y-4">
              <div>
                <h2 className="mb-2 text-sm font-semibold text-slate-900 dark:text-white">Fast-Moving Products</h2>
                {!report.fastMoving.length ? (
                  <p className="text-xs text-slate-400">None identified yet.</p>
                ) : (
                  <ul className="space-y-1.5 text-sm">
                    {report.fastMoving.slice(0, 5).map((p) => (
                      <li key={p.name} className="flex justify-between">
                        <span className="text-slate-700 dark:text-slate-200">{p.name}</span>
                        <span className="text-xs font-semibold text-emerald-600">{p.soldQty} sold ({p.dailyRate.toFixed(1)}/d)</span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>

              <div className="border-t border-surface-strokeLight dark:border-surface-strokeDark pt-3">
                <h2 className="mb-2 text-sm font-semibold text-slate-900 dark:text-white">Slow-Moving / Dead Stock</h2>
                {!report.slowMoving.length ? (
                  <p className="text-xs text-slate-400">None identified yet.</p>
                ) : (
                  <ul className="space-y-1.5 text-sm">
                    {report.slowMoving.slice(0, 5).map((p) => (
                      <li key={p.name} className="flex justify-between">
                        <span className="text-slate-700 dark:text-slate-200">{p.name}</span>
                        <span className="text-xs text-slate-500">{p.soldQty} sold ({p.category})</span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
