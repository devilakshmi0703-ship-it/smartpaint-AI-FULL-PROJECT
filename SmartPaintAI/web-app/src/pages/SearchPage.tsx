import { useEffect, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { Search, Package, Users, Truck, UserCog } from 'lucide-react';
import { searchService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import type { SearchResults } from '../types';
import { formatCurrency } from '../utils/format';
import { PageHeader, ErrorBanner, LoadingSpinner, EmptyState } from '../components/ui/Common';

export function SearchPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialQ = searchParams.get('q') || '';

  const [query, setQuery] = useState(initialQ);
  const [results, setResults] = useState<SearchResults | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const trimmed = query.trim();
    if (!trimmed) {
      setResults(null);
      setError('');
      return;
    }

    const timer = window.setTimeout(async () => {
      setLoading(true);
      setError('');
      setSearchParams({ q: trimmed }, { replace: true });
      try {
        const res = await searchService.globalSearch(trimmed);
        if (res.status === 'success' && res.data) {
          setResults(res.data);
        } else {
          setError(res.message || 'Search failed');
        }
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    }, 300);

    return () => window.clearTimeout(timer);
  }, [query, setSearchParams]);

  const totalCount =
    (results?.products?.length || 0) +
    (results?.customers?.length || 0) +
    (results?.suppliers?.length || 0) +
    (results?.employees?.length || 0);

  return (
    <div>
      <PageHeader title="Global Search" subtitle="Search across products, customers, suppliers, and staff" />

      <div className="mb-6 relative max-w-xl">
        <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
        <input
          type="text"
          className="input pl-10 py-3"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Type a paint name, color, customer, phone, supplier, or role..."
          autoFocus
        />
      </div>

      {error && <ErrorBanner message={error} />}
      {loading && <LoadingSpinner label="Searching database..." />}

      {!loading && !query.trim() && (
        <EmptyState title="Start typing to search" description="Queries are matched live against your MySQL inventory, customers, suppliers, and staff tables." />
      )}

      {!loading && results && totalCount === 0 && (
        <EmptyState title="No matches found" description={`No records matched "${query.trim()}".`} />
      )}

      {!loading && results && totalCount > 0 && (
        <div className="space-y-5">
          {results.products.length > 0 && (
            <section className="card p-5">
              <div className="mb-3 flex items-center justify-between">
                <h2 className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
                  <Package className="h-4 w-4 text-brand" /> Products ({results.products.length})
                </h2>
                <Link to="/inventory" className="text-xs font-medium text-brand hover:underline">Open Inventory</Link>
              </div>
              <div className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark text-sm">
                {results.products.map((p) => (
                  <div key={p.id} className="flex items-center justify-between py-2.5">
                    <div>
                      <p className="font-medium text-slate-900 dark:text-white">{p.name}</p>
                      <p className="text-xs text-slate-500">{p.color} • {p.quantity} in stock</p>
                    </div>
                    <span className="font-semibold text-emerald-600 dark:text-emerald-400">{formatCurrency(p.price)}</span>
                  </div>
                ))}
              </div>
            </section>
          )}

          {results.customers.length > 0 && (
            <section className="card p-5">
              <div className="mb-3 flex items-center justify-between">
                <h2 className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
                  <Users className="h-4 w-4 text-teal-600" /> Customers ({results.customers.length})
                </h2>
                <Link to="/customers" className="text-xs font-medium text-brand hover:underline">Open Customers</Link>
              </div>
              <div className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark text-sm">
                {results.customers.map((c) => (
                  <div key={c.id} className="flex items-center justify-between py-2.5">
                    <div>
                      <p className="font-medium text-slate-900 dark:text-white">{c.name}</p>
                      <p className="text-xs text-slate-500">{c.phone}</p>
                    </div>
                    <span className="text-xs font-semibold text-amber-600">{c.points} pts</span>
                  </div>
                ))}
              </div>
            </section>
          )}

          {results.suppliers.length > 0 && (
            <section className="card p-5">
              <div className="mb-3 flex items-center justify-between">
                <h2 className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
                  <Truck className="h-4 w-4 text-cyan-600" /> Suppliers ({results.suppliers.length})
                </h2>
                <Link to="/suppliers" className="text-xs font-medium text-brand hover:underline">Open Suppliers</Link>
              </div>
              <div className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark text-sm">
                {results.suppliers.map((s) => (
                  <div key={s.id} className="flex items-center justify-between py-2.5">
                    <div>
                      <p className="font-medium text-slate-900 dark:text-white">{s.name}</p>
                      <p className="text-xs text-slate-500">{s.category}</p>
                    </div>
                    <span className="text-xs text-slate-500">{s.contact}</span>
                  </div>
                ))}
              </div>
            </section>
          )}

          {results.employees.length > 0 && (
            <section className="card p-5">
              <div className="mb-3 flex items-center justify-between">
                <h2 className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
                  <UserCog className="h-4 w-4 text-emerald-600" /> Staff ({results.employees.length})
                </h2>
                <Link to="/employees" className="text-xs font-medium text-brand hover:underline">Open Staff</Link>
              </div>
              <div className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark text-sm">
                {results.employees.map((e) => (
                  <div key={e.id} className="flex items-center justify-between py-2.5">
                    <div>
                      <p className="font-medium text-slate-900 dark:text-white">{e.name}</p>
                      <p className="text-xs text-slate-500">{e.role}</p>
                    </div>
                    <span className="text-xs font-medium text-slate-600 dark:text-slate-300">{e.status}</span>
                  </div>
                ))}
              </div>
            </section>
          )}
        </div>
      )}
    </div>
  );
}
