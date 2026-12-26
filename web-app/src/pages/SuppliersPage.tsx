import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Plus, Search, Pencil, Trash2, Phone, Loader2 } from 'lucide-react';
import { supplierService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Supplier } from '../types';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState, Badge } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

export function SuppliersPage() {
  const { showToast } = useToast();
  const [suppliers, setSuppliers] = useState<Supplier[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Supplier | null>(null);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Supplier | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [name, setName] = useState('');
  const [contact, setContact] = useState('');
  const [category, setCategory] = useState('Interior');

  const loadSuppliers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await supplierService.getAll();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setSuppliers(res.data.map((s) => ({ ...s, id: Number(s.id) })));
      } else {
        setError(res.message || 'Failed to load suppliers');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSuppliers();
  }, [loadSuppliers]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return suppliers;
    return suppliers.filter((s) =>
      `${s.name} ${s.contact} ${s.category}`.toLowerCase().includes(q)
    );
  }, [suppliers, search]);

  const openAdd = () => {
    setEditing(null);
    setName('');
    setContact('');
    setCategory('Interior');
    setModalOpen(true);
  };

  const openEdit = (s: Supplier) => {
    setEditing(s);
    setName(s.name);
    setContact(s.contact);
    setCategory(s.category);
    setModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !contact.trim() || !category.trim()) {
      showToast('Name, contact, and category are required.', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = editing
        ? await supplierService.update({ id: editing.id, name: name.trim(), contact: contact.trim(), category: category.trim() })
        : await supplierService.add({ name: name.trim(), contact: contact.trim(), category: category.trim() });

      if (res.status === 'success') {
        showToast(editing ? 'Supplier updated' : 'Supplier added', 'success');
        setModalOpen(false);
        await loadSuppliers();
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
      const res = await supplierService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Supplier deleted', 'success');
        setDeleteTarget(null);
        await loadSuppliers();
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
        title="Supplier Directory"
        subtitle={`${suppliers.length} supplier(s)`}
        actions={
          <button onClick={openAdd} className="btn-primary">
            <Plus className="h-4 w-4" />
            Add Supplier
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadSuppliers} />}

      <div className="mb-4 max-w-md relative">
        <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
        <input
          type="text"
          className="input pl-9"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search supplier name, contact, or category..."
        />
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={5} cols={4} />
        ) : !filtered.length ? (
          <EmptyState title="No suppliers found" description="Add your paint suppliers to streamline purchase orders." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Supplier Name</th>
                  <th className="px-5 py-3">Contact</th>
                  <th className="px-5 py-3">Category</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {filtered.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{s.name}</td>
                    <td className="px-5 py-3">
                      <a href={`tel:${s.contact}`} className="inline-flex items-center gap-1.5 text-emerald-600 dark:text-emerald-400 hover:underline">
                        <Phone className="h-3.5 w-3.5" />
                        {s.contact}
                      </a>
                    </td>
                    <td className="px-5 py-3"><Badge variant="info">{s.category}</Badge></td>
                    <td className="px-5 py-3 text-right">
                      <div className="inline-flex items-center gap-1">
                        <button onClick={() => openEdit(s)} className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-brand dark:hover:bg-slate-800" aria-label="Edit supplier">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => setDeleteTarget(s)} className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800" aria-label="Delete supplier">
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

      <Modal open={modalOpen} title={editing ? 'Edit Supplier' : 'Add Supplier'} onClose={() => setModalOpen(false)}>
        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="label">Supplier Name *</label>
            <input type="text" className="input" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div>
            <label className="label">Contact Phone *</label>
            <input type="tel" className="input" value={contact} onChange={(e) => setContact(e.target.value)} required />
          </div>
          <div>
            <label className="label">Category *</label>
            <input type="text" className="input" value={category} onChange={(e) => setCategory(e.target.value)} placeholder="e.g., Interior / Exterior" required />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {editing ? 'Update Supplier' : 'Save Supplier'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Supplier"
        message={`Delete supplier "${deleteTarget?.name}"?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
