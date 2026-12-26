import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Pencil, Trash2, Loader2 } from 'lucide-react';
import { employeeService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useToast } from '../store/ToastContext';
import type { Employee } from '../types';
import { PageHeader, ErrorBanner, TableSkeleton, EmptyState, Badge } from '../components/ui/Common';
import { Modal, ConfirmDialog } from '../components/ui/Modal';

const ROLES = ['Admin', 'Manager', 'Sales Staff', 'Inventory Clerk', 'Painter Consultant'];
const STATUSES = ['Active', 'Present', 'On Leave', 'Inactive'];

export function EmployeesPage() {
  const { showToast } = useToast();
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Employee | null>(null);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Employee | null>(null);
  const [deleting, setDeleting] = useState(false);

  const [name, setName] = useState('');
  const [role, setRole] = useState('Sales Staff');
  const [status, setStatus] = useState('Active');

  const loadEmployees = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await employeeService.getAll();
      if (res.status === 'success' && Array.isArray(res.data)) {
        setEmployees(res.data.map((e) => ({ ...e, id: Number(e.id) })));
      } else {
        setError(res.message || 'Failed to load staff');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadEmployees();
  }, [loadEmployees]);

  const activeCount = employees.filter(
    (e) => e.status.toLowerCase() === 'active' || e.status.toLowerCase() === 'present'
  ).length;

  const openAdd = () => {
    setEditing(null);
    setName('');
    setRole('Sales Staff');
    setStatus('Active');
    setModalOpen(true);
  };

  const openEdit = (emp: Employee) => {
    setEditing(emp);
    setName(emp.name);
    setRole(emp.role);
    setStatus(emp.status);
    setModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !role.trim()) {
      showToast('Staff name and role are required.', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = editing
        ? await employeeService.update({ id: editing.id, name: name.trim(), role: role.trim(), status })
        : await employeeService.add({ name: name.trim(), role: role.trim(), status });

      if (res.status === 'success') {
        showToast(editing ? 'Staff updated' : 'Staff member added', 'success');
        setModalOpen(false);
        await loadEmployees();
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
      const res = await employeeService.remove(deleteTarget.id);
      if (res.status === 'success') {
        showToast('Staff member removed', 'success');
        setDeleteTarget(null);
        await loadEmployees();
      } else {
        showToast(res.message || 'Delete failed', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setDeleting(false);
    }
  };

  const statusVariant = (s: string) => {
    const lower = s.toLowerCase();
    if (lower === 'active' || lower === 'present') return 'success';
    if (lower === 'on leave') return 'warning';
    return 'default';
  };

  return (
    <div>
      <PageHeader
        title="Staff Management"
        subtitle={`Total Staff: ${employees.length} • Active/Present: ${activeCount}`}
        actions={
          <button onClick={openAdd} className="btn-primary">
            <Plus className="h-4 w-4" />
            Add Staff
          </button>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadEmployees} />}

      <div className="mb-5 rounded-xl bg-brand p-5 text-white flex items-center justify-between">
        <div>
          <p className="text-xs uppercase tracking-wider text-indigo-200">Total Staff</p>
          <p className="text-2xl font-bold">{employees.length}</p>
        </div>
        <div className="text-right">
          <p className="text-xs uppercase tracking-wider text-indigo-200">Active / Present</p>
          <p className="text-2xl font-bold text-emerald-300">{activeCount}</p>
        </div>
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <TableSkeleton rows={5} cols={4} />
        ) : !employees.length ? (
          <EmptyState title="No staff members yet" description="Add your employees and assign their roles and statuses." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Name</th>
                  <th className="px-5 py-3">Role</th>
                  <th className="px-5 py-3 text-center">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                {employees.map((emp) => (
                  <tr key={emp.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
                    <td className="px-5 py-3 font-semibold text-slate-900 dark:text-white">{emp.name}</td>
                    <td className="px-5 py-3 text-slate-600 dark:text-slate-300">{emp.role}</td>
                    <td className="px-5 py-3 text-center"><Badge variant={statusVariant(emp.status)}>{emp.status}</Badge></td>
                    <td className="px-5 py-3 text-right">
                      <div className="inline-flex items-center gap-1">
                        <button onClick={() => openEdit(emp)} className="rounded-lg p-1.5 text-slate-500 hover:bg-indigo-50 hover:text-brand dark:hover:bg-slate-800" aria-label="Edit staff">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => setDeleteTarget(emp)} className="rounded-lg p-1.5 text-slate-500 hover:bg-red-50 hover:text-red-600 dark:hover:bg-slate-800" aria-label="Delete staff">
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

      <Modal open={modalOpen} title={editing ? 'Edit Staff Member' : 'Add Staff Member'} onClose={() => setModalOpen(false)}>
        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="label">Staff Name *</label>
            <input type="text" className="input" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">Role *</label>
              <select className="input" value={role} onChange={(e) => setRole(e.target.value)}>
                {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
            </div>
            <div>
              <label className="label">Status</label>
              <select className="input" value={status} onChange={(e) => setStatus(e.target.value)}>
                {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary" disabled={saving}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {editing ? 'Update Staff' : 'Save Staff'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Remove Staff Member"
        message={`Remove "${deleteTarget?.name}" from your staff list?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
