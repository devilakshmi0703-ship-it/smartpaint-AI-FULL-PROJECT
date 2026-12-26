import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Plus, Search, Pencil, Trash2, Loader2 } from 'lucide-react';
import { productService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Product } from '../types';
import { formatCurrency } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState, Badge } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

type FilterType = 'all' | 'low' | 'out';

export function InventoryPage() {
  const { showToast } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();
  const initialFilter = (searchParams.get('filter') as FilterType) || 'all';

  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState<FilterType>(
    ['all', 'low', 'out'].includes(initialFilter) ? initialFilter : 'all'
  );

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Product | null>(null);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Product | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [name, setName] = useState('');
  const [color, setColor] = useState('');
  const [price, setPrice] = useState('');
  const [quantity, setQuantity] = useState('');

  const loadProducts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await productService.getAll();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setProducts(
          res.data.map((p) => ({
            ...p,
            id: Number(p.id),
            price: Number(p.price),
            quantity: Number(p.quantity),
          }))
        );
      } else {
        setError(res.message || 'Failed to load inventory');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  const counts = useMemo(() => {
    const low = products.filter((p) => p.quantity > 0 && p.quantity <= (p.min_stock || 5)).length;
    const out = products.filter((p) => p.quantity <= 0).length;
    return { all: products.length, low, out };
  }, [products]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return products.filter((p) => {
      const minStock = p.min_stock || 5;
      if (filter === 'low' && !(p.quantity > 0 && p.quantity <= minStock)) return false;
      if (filter === 'out' && !(p.quantity <= 0)) return false;
      if (!q) return true;
      return `${p.name} ${p.color} ${p.brand || ''} ${p.category || ''}`.toLowerCase().includes(q);
    });
  }, [products, search, filter]);

  const openAdd = () => {
    setEditing(null);
    setName('');
    setColor('');
    setPrice('');
    setQuantity('');
    setModalOpen(true);
  };

  const openEdit = (p: Product) => {
    setEditing(p);
    setName(p.name);
    setColor(p.color);
    setPrice(String(p.price));
    setQuantity(String(p.quantity));
    setModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    const numPrice = Number(price);
    const numQty = Number(quantity);
    if (!name.trim() || !color.trim() || !Number.isFinite(numPrice) || numPrice <= 0 || !Number.isInteger(numQty) || numQty <= 0) {
      showToast('Please enter valid name, color, price (> 0), and quantity (>= 1).', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = editing
        ? await productService.update({ id: editing.id, name: name.trim(), color: color.trim(), price: numPrice, quantity: numQty })
        : await productService.add({ name: name.trim(), color: color.trim(), price: numPrice, quantity: numQty });

      if (res.status === 'success') {
        showToast(editing ? 'Product updated' : 'Product added', 'success');
        setModalOpen(false);
        await loadProducts();
      } else {
        showToast(res.message || 'Save failed', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      const res = await productService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Product deleted', 'success');
        setDeleteTarget(null);
        await loadProducts();
      } else {
        showToast(res.message || 'Delete failed', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const selectFilter = (next: FilterType) => {
    setFilter(next);
    if (next === 'all') setSearchParams({});
    else setSearchParams({ filter: next });
  };

  return (
    <div>
      <PageHeader
        title="Inventory Management"
        subtitle={`${counts.all} product(s) • ${counts.low} low stock • ${counts.out} out of stock`}
        actions={
          <button onClick={openAdd} className="btn-primary">
            <Plus className="h-4 w-4" />
            Add Product
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadProducts} />}

      {/* Search & Filters */}
      <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="relative flex-1 max-w-md">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search by product name or color..."
            className="input pl-9"
          />
        </div>
        <div className="flex flex-wrap gap-2">
          {([
            ['all', `All (${counts.all})`],
            ['low', `Low Stock (${counts.low})`],
            ['out', `Out of Stock (${counts.out})`],
          ] as [FilterType, string][]).map(([key, label]) => (
            <button
              key={key}
              onClick={() => selectFilter(key)}
              className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                filter === key
                  ? 'bg-brand text-white'
                  : 'bg-white dark:bg-surface-cardDark text-slate-600 dark:text-slate-300 border border-surface-strokeLight dark:border-surface-strokeDark hover:bg-slate-50 dark:hover:bg-slate-800'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {/* Table */}
      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={6} cols={5} />
        ) : !filtered.length ? (
          <EmptyState
            title="No products found"
            description="Try adjusting your search or filter, or add a new paint product."
            action={
              <button onClick={openAdd} className="btn-primary text-xs">
                <Plus className="h-4 w-4" />
                Add Product
              </button>
            }
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase tracking-wider text-slate-500 dark:text-slate-400">
                <tr>
                  <th className="px-5 py-3">ID</th>
                  <th className="px-5 py-3">Product Name</th>
                  <th className="px-5 py-3">Color</th>
                  <th className="px-5 py-3 text-right">Price</th>
                  <th className="px-5 py-3 text-center">Stock</th>
                  <th className="px-5 py-3 text-center">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {filtered.map((p) => {
                  const isOut = p.quantity <= 0;
                  const isLow = p.quantity > 0 && p.quantity <= (p.min_stock || 5);
                  return (
                    <tr key={p.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                      <td className="px-5 py-3 text-slate-500 dark:text-slate-400">#{p.id}</td>
                      <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{p.name}</td>
                      <td className="px-5 py-3">
                        <div className="flex items-center gap-2">
                          <span
                            className="h-3.5 w-3.5 rounded-full border border-slate-300 dark:border-slate-600 shrink-0"
                            style={{ backgroundColor: p.color_code || p.color }}
                          />
                          <span className="text-slate-700 dark:text-slate-300">{p.color}</span>
                        </div>
                      </td>
                      <td className="px-5 py-3 text-right font-semibold text-emerald-600 dark:text-emerald-400">
                        {formatCurrency(p.price)}
                      </td>
                      <td className="px-5 py-3 text-center font-semibold text-slate-800 dark:text-slate-100">
                        {p.quantity}
                      </td>
                      <td className="px-5 py-3 text-center">
                        {isOut ? (
                          <Badge variant="danger">Out of Stock</Badge>
                        ) : isLow ? (
                          <Badge variant="warning">Low Stock</Badge>
                        ) : (
                          <Badge variant="success">In Stock</Badge>
                        )}
                      </td>
                      <td className="px-5 py-3 text-right">
                        <div className="inline-flex items-center gap-1">
                          <button
                            onClick={() => openEdit(p)}
                            className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-brand dark:hover:bg-slate-800"
                            aria-label="Edit product"
                          >
                            <Pencil className="h-4 w-4" />
                          </button>
                          <button
                            onClick={() => setDeleteTarget(p)}
                            className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800"
                            aria-label="Delete product"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Add / Edit Modal */}
      <Modal
        open={modalOpen}
        title={editing ? `Edit Product #${editing.id}` : 'Add New Paint Product'}
        onClose={() => setModalOpen(false)}
      >
        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="label">Product Name *</label>
            <input type="text" className="input" value={name} onChange={(e) => setName(e.target.value)} placeholder="e.g., Asian Paints Royale" required />
          </div>
          <div>
            <label className="label">Color *</label>
            <input type="text" className="input" value={color} onChange={(e) => setColor(e.target.value)} placeholder="e.g., Ivory Whisper" required />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">Selling Price (₹) *</label>
              <input type="number" step="0.01" min="0.01" className="input" value={price} onChange={(e) => setPrice(e.target.value)} required />
            </div>
            <div>
              <label className="label">Quantity *</label>
              <input type="number" min="1" step="1" className="input" value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
            </div>
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>
              Cancel
            </button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {editing ? 'Update Product' : 'Save Product'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Product"
        message={`Are you sure you want to delete "${deleteTarget?.name}" from inventory?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
