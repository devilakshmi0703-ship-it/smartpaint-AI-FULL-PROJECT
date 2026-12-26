import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, CheckCircle2, Trash2, Loader2 } from 'lucide-react';
import { productService, purchaseOrderService, supplierService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Product, PurchaseOrder, Supplier } from '../types';
import { formatCurrency, formatDate, todayISO } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState, Badge } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

export function PurchaseOrdersPage() {
  const { showToast } = useToast();
  const [orders, setOrders] = useState<PurchaseOrder[]>([]);
  const [suppliers, setSuppliers] = useState<Supplier[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [receivingId, setReceivingId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<PurchaseOrder | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [supplierName, setSupplierName] = useState('');
  const [itemName, setItemName] = useState('');
  const [quantity, setQuantity] = useState('10');
  const [totalCost, setTotalCost] = useState('');
  const [orderDate, setOrderDate] = useState(todayISO());

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [poRes, supRes, prodRes] = await Promise.all([
        purchaseOrderService.getAll(),
        supplierService.getAll(),
        productService.getAll(),
      ]);
      if (poRes.status === 'success' && Array.isArray(poRes.data)) {
        setOrders(poRes.data.map((o) => ({ ...o, id: Number(o.id), quantity: Number(o.quantity), total_cost: Number(o.total_cost) })));
      }
      if (supRes.status === 'success' && Array.isArray(supRes.data)) setSuppliers(supRes.data);
      if (prodRes.status === 'success' && Array.isArray(prodRes.data)) setProducts(prodRes.data);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    const qty = Number(quantity);
    const cost = Number(totalCost);
    if (!supplierName.trim() || !itemName.trim() || !Number.isInteger(qty) || qty <= 0 || !Number.isFinite(cost) || cost < 0) {
      showToast('Please enter valid supplier, product, quantity, and total cost.', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = await purchaseOrderService.add({
        supplier_name: supplierName.trim(),
        item_name: itemName.trim(),
        quantity: qty,
        total_cost: cost,
        order_date: orderDate || todayISO(),
        status: 'Pending',
      });
      if (res.status === 'success') {
        showToast('Purchase order created', 'success');
        setModalOpen(false);
        setSupplierName('');
        setItemName('');
        setQuantity('10');
        setTotalCost('');
        await loadAll();
      } else {
        showToast(res.message || 'Failed to create PO', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleMarkReceived = async (po: PurchaseOrder) => {
    setReceivingId(po.id);
    try {
      const res = await purchaseOrderService.markReceived(po.id);
      if (res.status === 'success') {
        showToast(`PO #${po.id} received & matching stock updated!`, 'success');
        await loadAll();
      } else {
        showToast(res.message || 'Could not update PO', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setReceivingId(null);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      const res = await purchaseOrderService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Purchase order deleted', 'success');
        setDeleteTarget(null);
        await loadAll();
      } else {
        showToast(res.message || 'Delete failed', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const pendingCount = orders.filter((o) => o.status.toLowerCase() === 'pending').length;

  return (
    <div>
      <PageHeader
        title="Purchase Orders"
        subtitle={`${orders.length} order(s) • ${pendingCount} pending`}
        actions={
          <button onClick={() => setModalOpen(true)} className="btn-primary">
            <Plus className="h-4 w-4" />
            New Purchase Order
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadAll} />}

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={5} cols={6} />
        ) : !orders.length ? (
          <EmptyState title="No purchase orders yet" description="Create a PO to replenish paint stock from your suppliers." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">PO #</th>
                  <th className="px-5 py-3">Supplier</th>
                  <th className="px-5 py-3">Item</th>
                  <th className="px-5 py-3 text-center">Qty</th>
                  <th className="px-5 py-3 text-right">Total Cost</th>
                  <th className="px-5 py-3">Date</th>
                  <th className="px-5 py-3 text-center">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {orders.map((po) => {
                  const isReceived = po.status.toLowerCase() === 'received';
                  return (
                    <tr key={po.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                      <td className="px-5 py-3 text-slate-500">#{po.id}</td>
                      <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{po.supplier_name}</td>
                      <td className="px-5 py-3 text-slate-700 dark:text-slate-300">{po.item_name}</td>
                      <td className="px-5 py-3 text-center">{po.quantity}</td>
                      <td className="px-5 py-3 text-right font-semibold">{formatCurrency(po.total_cost)}</td>
                      <td className="px-5 py-3 text-slate-500">{formatDate(po.order_date)}</td>
                      <td className="px-5 py-3 text-center">
                        <Badge variant={isReceived ? 'success' : po.status.toLowerCase() === 'cancelled' ? 'danger' : 'warning'}>
                          {po.status}
                        </Badge>
                      </td>
                      <td className="px-5 py-3 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          {!isReceived && (
                            <button
                              onClick={() => handleMarkReceived(po)}
                              disabled={receivingId === po.id}
                              className="inline-flex items-center gap-1 rounded-lg bg-emerald-600 px-2.5 py-1 text-xs font-medium text-white hover:bg-emerald-700 disabled:opacity-60"
                            >
                              {receivingId === po.id ? <Loader2 className="h-3 w-3 animate-spin" /> : <CheckCircle2 className="h-3 w-3" />}
                              Receive
                            </button>
                          )}
                          <button
                            onClick={() => setDeleteTarget(po)}
                            className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800"
                            aria-label="Delete purchase order"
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

      <Modal open={modalOpen} title="Create Purchase Order" onClose={() => setModalOpen(false)}>
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="label">Supplier Name *</label>
            <input list="po-suppliers" type="text" className="input" value={supplierName} onChange={(e) => setSupplierName(e.target.value)} required />
            <datalist id="po-suppliers">
              {suppliers.map((s) => <option key={s.id} value={s.name} />)}
            </datalist>
          </div>
          <div>
            <label className="label">Product Name *</label>
            <input list="po-products" type="text" className="input" value={itemName} onChange={(e) => setItemName(e.target.value)} required />
            <datalist id="po-products">
              {products.map((p) => <option key={p.id} value={p.name} />)}
            </datalist>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">Quantity *</label>
              <input type="number" min="1" step="1" className="input" value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
            </div>
            <div>
              <label className="label">Total Cost (₹) *</label>
              <input type="number" min="0" step="0.01" className="input" value={totalCost} onChange={(e) => setTotalCost(e.target.value)} required />
            </div>
          </div>
          <div>
            <label className="label">Order Date</label>
            <input type="date" className="input" value={orderDate} onChange={(e) => setOrderDate(e.target.value)} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              Save Order
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Purchase Order"
        message={`Delete PO #${deleteTarget?.id} for "${deleteTarget?.item_name}"?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
