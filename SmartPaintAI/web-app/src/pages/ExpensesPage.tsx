import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Pencil, Trash2, Loader2 } from 'lucide-react';
import { expenseService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Expense } from '../types';
import { formatCurrency, formatDate, todayISO } from '../utils/format';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState, Badge } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

const CATEGORIES = ['Rent', 'Electricity', 'Staff Salary', 'Transport', 'Maintenance', 'Marketing', 'Other'];

export function ExpensesPage() {
  const { showToast } = useToast();
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Expense | null>(null);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Expense | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [title, setTitle] = useState('');
  const [category, setCategory] = useState('Rent');
  const [amount, setAmount] = useState('');
  const [date, setDate] = useState(todayISO());

  const loadExpenses = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await expenseService.getAll();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setExpenses(res.data.map((e) => ({ ...e, id: Number(e.id), amount: Number(e.amount) })));
      } else {
        setError(res.message || 'Failed to load expenses');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadExpenses();
  }, [loadExpenses]);

  const totalExpenses = expenses.reduce((sum, e) => sum + e.amount, 0);

  const openAdd = () => {
    setEditing(null);
    setTitle('');
    setCategory('Rent');
    setAmount('');
    setDate(todayISO());
    setModalOpen(true);
  };

  const openEdit = (ex: Expense) => {
    setEditing(ex);
    setTitle(ex.title);
    setCategory(ex.category);
    setAmount(String(ex.amount));
    setDate(ex.date);
    setModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    const numAmt = Number(amount);
    if (!title.trim() || !category.trim() || !Number.isFinite(numAmt) || numAmt <= 0) {
      showToast('Enter valid title, category, and amount (> 0).', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = editing
        ? await expenseService.update({ id: editing.id, title: title.trim(), category: category.trim(), amount: numAmt, date: date || todayISO() })
        : await expenseService.add({ title: title.trim(), category: category.trim(), amount: numAmt, date: date || todayISO() });

      if (res.status === 'success') {
        showToast(editing ? 'Expense updated' : 'Expense added', 'success');
        setModalOpen(false);
        await loadExpenses();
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
      const res = await expenseService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Expense deleted', 'success');
        setDeleteTarget(null);
        await loadExpenses();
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
        title="Expense Manager"
        subtitle={`${expenses.length} entry(ies) • Total: ${formatCurrency(totalExpenses)}`}
        actions={
          <button onClick={openAdd} className="btn-primary">
            <Plus className="h-4 w-4" />
            Add Expense
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadExpenses} />}

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={5} cols={5} />
        ) : !expenses.length ? (
          <EmptyState title="No expenses recorded" description="Track rent, salaries, electricity, transport, and other operating costs." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Title</th>
                  <th className="px-5 py-3">Category</th>
                  <th className="px-5 py-3">Date</th>
                  <th className="px-5 py-3 text-right">Amount</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {expenses.map((ex) => (
                  <tr key={ex.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{ex.title}</td>
                    <td className="px-5 py-3"><Badge variant="default">{ex.category}</Badge></td>
                    <td className="px-5 py-3 text-slate-500">{formatDate(ex.date)}</td>
                    <td className="px-5 py-3 text-right font-semibold text-red-600 dark:text-red-400">
                      {formatCurrency(ex.amount)}
                    </td>
                    <td className="px-5 py-3 text-right">
                      <div className="inline-flex items-center gap-1">
                        <button onClick={() => openEdit(ex)} className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-brand dark:hover:bg-slate-800" aria-label="Edit expense">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => setDeleteTarget(ex)} className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800" aria-label="Delete expense">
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

      <Modal open={modalOpen} title={editing ? 'Edit Expense' : 'Add Expense'} onClose={() => setModalOpen(false)}>
        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="label">Expense Title *</label>
            <input type="text" className="input" value={title} onChange={(e) => setTitle(e.target.value)} required />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">Category *</label>
              <select className="input" value={category} onChange={(e) => setCategory(e.target.value)}>
                {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
            <div>
              <label className="label">Amount (₹) *</label>
              <input type="number" min="0.01" step="0.01" className="input" value={amount} onChange={(e) => setAmount(e.target.value)} required />
            </div>
          </div>
          <div>
            <label className="label">Date</label>
            <input type="date" className="input" value={date} onChange={(e) => setDate(e.target.value)} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {editing ? 'Update Expense' : 'Save Expense'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Expense"
        message={`Delete expense "${deleteTarget?.title}"?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
