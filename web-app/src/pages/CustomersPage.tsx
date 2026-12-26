import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Plus, Search, Pencil, Trash2, Phone, Award, Loader2 } from 'lucide-react';
import { customerService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Customer } from '../types';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

export function CustomersPage() {
  const { showToast } = useToast();
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Customer | null>(null);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Customer | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [points, setPoints] = useState('0');

  const loadCustomers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await customerService.getAll();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setCustomers(res.data.map((c) => ({ ...c, id: Number(c.id), points: Number(c.points) })));
      } else {
        setError(res.message || 'Failed to load customers');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadCustomers();
  }, [loadCustomers]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return customers;
    return customers.filter((c) => c.name.toLowerCase().includes(q) || c.phone.includes(q));
  }, [customers, search]);

  const openAdd = () => {
    setEditing(null);
    setName('');
    setPhone('');
    setPoints('0');
    setModalOpen(true);
  };

  const openEdit = (c: Customer) => {
    setEditing(c);
    setName(c.name);
    setPhone(c.phone);
    setPoints(String(c.points));
    setModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    const pts = Number(points);
    if (!name.trim() || !phone.trim() || !Number.isInteger(pts) || pts < 0) {
      showToast('Enter valid name, phone number, and points (>= 0).', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = editing
        ? await customerService.update({ id: editing.id, name: name.trim(), phone: phone.trim(), points: pts })
        : await customerService.add({ name: name.trim(), phone: phone.trim(), points: pts });

      if (res.status === 'success') {
        showToast(editing ? 'Customer updated' : 'Customer added', 'success');
        setModalOpen(false);
        await loadCustomers();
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
      const res = await customerService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Customer deleted', 'success');
        setDeleteTarget(null);
        await loadCustomers();
      } else {
        showToast(res.message || 'Delete failed', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="Customer Directory"
        subtitle={`${customers.length} registered customer(s)`}
        actions={
          <button onClick={openAdd} className="btn-primary">
            <Plus className="h-4 w-4" />
            Add Customer
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadCustomers} />}

      <div className="mb-4 max-w-md relative">
        <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
        <input
          type="text"
          className="input pl-9"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search customer name or phone..."
        />
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={5} cols={4} />
        ) : !filtered.length ? (
          <EmptyState
            title="No customers found"
            description="Add your first customer to track contact info and loyalty points."
            action={
              <button onClick={openAdd} className="btn-primary text-xs">
                <Plus className="h-4 w-4" />
                Add Customer
              </button>
            }
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Name</th>
                  <th className="px-5 py-3">Phone</th>
                  <th className="px-5 py-3 text-center">Loyalty Points</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {filtered.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{c.name}</td>
                    <td className="px-5 py-3">
                      <a href={`tel:${c.phone}`} className="inline-flex items-center gap-1.5 text-slate-600 dark:text-slate-300 hover:text-brand">
                        <Phone className="h-3.5 w-3.5" />
                        {c.phone}
                      </a>
                    </td>
                    <td className="px-5 py-3 text-center">
                      <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 dark:bg-amber-950/50 px-2.5 py-0.5 text-xs font-bold text-amber-700 dark:text-amber-300">
                        <Award className="h-3 w-3" />
                        {c.points} pts
                      </span>
                    </td>
                    <td className="px-5 py-3 text-right">
                      <div className="inline-flex items-center gap-1">
                        <button onClick={() => openEdit(c)} className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-brand dark:hover:bg-slate-800" aria-label="Edit customer">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => setDeleteTarget(c)} className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800" aria-label="Delete customer">
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={modalOpen} title={editing ? 'Edit Customer' : 'Add New Customer'} onClose={() => setModalOpen(false)}>
        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="label">Full Name *</label>
            <input type="text" className="input" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div>
            <label className="label">Phone Number *</label>
            <input type="tel" className="input" value={phone} onChange={(e) => setPhone(e.target.value)} required />
          </div>
          <div>
            <label className="label">Loyalty Points</label>
            <input type="number" min="0" step="1" className="input" value={points} onChange={(e) => setPoints(e.target.value)} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {editing ? 'Update Customer' : 'Save Customer'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Customer"
        message={`Delete "${deleteTarget?.name}" from your customer directory?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
