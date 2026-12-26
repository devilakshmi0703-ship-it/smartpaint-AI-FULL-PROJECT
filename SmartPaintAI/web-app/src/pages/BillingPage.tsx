import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, Trash2, Printer, History, Loader2, CheckCircle2 } from 'lucide-react';
import { billingService, customerService, productService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useSettings } from '../store/SettingsContext';
import { useToast } from '../store/ToastContext';
import type { Customer, Product } from '../types';
import { formatCurrency } from '../utils/format';
import { PageHeader, ErrorBanner } from '../components/ui/Common';
import { Modal } from '../components/ui/Modal';

interface CartLine {
  product: Product;
  quantity: number;
}

interface CompletedInvoice {
  invoiceNo: string;
  dateStr: string;
  customerName: string;
  paymentMethod: string;
  lines: CartLine[];
  subtotal: number;
  discount: number;
  gstPct: number;
  gstAmount: number;
  grandTotal: number;
}

const PAYMENT_METHODS = ['Cash', 'UPI', 'Card', 'Bank Transfer', 'Credit'];

export function BillingPage() {
  const { settings } = useSettings();
  const { showToast } = useToast();

  const [products, setProducts] = useState<Product[]>([]);
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [error, setError] = useState('');

  const [selectedProductId, setSelectedProductId] = useState('');
  const [selectedCustomerName, setSelectedCustomerName] = useState('Walk-in Customer');
  const [paymentMethod, setPaymentMethod] = useState('Cash');
  const [qtyInput, setQtyInput] = useState('1');
  const [discountPct, setDiscountPct] = useState('0');
  const [cart, setCart] = useState<CartLine[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [invoice, setInvoice] = useState<CompletedInvoice | null>(null);

  const loadData = useCallback(async () => {
    setError('');
    try {
      const [prodRes, custRes] = await Promise.all([productService.getAll(), customerService.getAll()]);
      if (prodRes.status === 'success' && Array.isArray(prodRes.data)) {
        setProducts(
          prodRes.data.map((p) => ({
            ...p,
            id: Number(p.id),
            price: Number(p.price),
            quantity: Number(p.quantity),
          }))
        );
      }
      if (custRes.status === 'success' && Array.isArray(custRes.data)) {
        setCustomers(custRes.data.map((c) => ({ ...c, id: Number(c.id), points: Number(c.points) })));
      }
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const addToCart = () => {
    const product = products.find((p) => p.id === Number(selectedProductId));
    if (!product) {
      showToast('Please select a paint product.', 'error');
      return;
    }
    const qty = Number(qtyInput);
    if (!Number.isInteger(qty) || qty <= 0) {
      showToast('Quantity must be at least 1.', 'error');
      return;
    }
    const existing = cart.find((l) => l.product.id === product.id);
    const totalRequested = qty + (existing ? existing.quantity : 0);
    if (totalRequested > product.quantity) {
      showToast(`Insufficient stock! Available: ${product.quantity}`, 'error');
      return;
    }
    setCart((prev) =>
      existing
        ? prev.map((l) => (l.product.id === product.id ? { ...l, quantity: totalRequested } : l))
        : [...prev, { product, quantity: qty }]
    );
    setQtyInput('1');
  };

  const removeLine = (id: number) => {
    setCart((prev) => prev.filter((l) => l.product.id !== id));
  };

  const totals = useMemo(() => {
    const subtotal = cart.reduce((acc, l) => acc + l.product.price * l.quantity, 0);
    const discP = Math.max(0, Math.min(100, Number(discountPct) || 0));
    const discount = subtotal * (discP / 100);
    const taxable = Math.max(0, subtotal - discount);
    const gstPct = Number(settings.gstPercentage) || 0;
    const gstAmount = taxable * (gstPct / 100);
    const grandTotal = taxable + gstAmount;
    return { subtotal, discount, gstPct, gstAmount, grandTotal };
  }, [cart, discountPct, settings.gstPercentage]);

  const handleGenerateBill = async () => {
    if (!cart.length) {
      showToast('Add at least one item to the bill.', 'error');
      return;
    }
    setSubmitting(true);
    const ratio = totals.subtotal > 0 ? totals.grandTotal / totals.subtotal : 1;
    try {
      for (const line of cart) {
        const displayName = `${line.product.name} (${line.product.color})`;
        const lineTotal = Number((line.product.price * line.quantity * ratio).toFixed(2));
        const res = await billingService.createBill({
          item_id: line.product.id,
          item_name: displayName,
          quantity: line.quantity,
          total_price: lineTotal,
        });
        if (res.status !== 'success') {
          throw new Error(res.message || `Failed to bill ${line.product.name}`);
        }
      }

      const now = new Date();
      const stamp = `${now.getFullYear().toString().slice(-2)}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}${String(now.getHours()).padStart(2, '0')}${String(now.getMinutes()).padStart(2, '0')}${String(now.getSeconds()).padStart(2, '0')}`;
      setInvoice({
        invoiceNo: `${settings.invoicePrefix || 'SPA'}-${stamp}`,
        dateStr: now.toLocaleString('en-IN'),
        customerName: selectedCustomerName,
        paymentMethod,
        lines: [...cart],
        ...totals,
      });
      setCart([]);
      setDiscountPct('0');
      showToast('Invoice saved and stock updated!', 'success');
      await loadData();
    } catch (err) {
      showToast(getErrorMessage(err, 'Billing failed'), 'error');
      await loadData();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="Quick Bill & Invoice"
        subtitle="Multi-item billing with GST, discount & automatic inventory deduction"
        actions={
          <Link to="/orders" className="btn-secondary">
            <History className="h-4 w-4" />
            Previous Bills
          </Link>
        }
      />

      {error && <ErrorBanner message={error} onRetry={loadData} />}

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Left: Selection & Cart */}
        <div className="lg:col-span-2 space-y-5">
          <div className="card p-5 space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <label className="label">Customer</label>
                <select
                  className="input"
                  value={selectedCustomerName}
                  onChange={(e) => setSelectedCustomerName(e.target.value)}
                >
                  <option value="Walk-in Customer">Walk-in Customer</option>
                  {customers.map((c) => (
                    <option key={c.id} value={c.name}>
                      {c.name} ({c.phone})
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="label">Payment Method</label>
                <select className="input" value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                  {PAYMENT_METHODS.map((m) => (
                    <option key={m} value={m}>{m}</option>
                  ))}
                </select>
              </div>
            </div>

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-[1fr_110px_auto] items-end pt-2 border-t border-surface-strokeLight dark:border-surface-strokeDark">
              <div>
                <label className="label">Select Paint Product</label>
                <select
                  className="input"
                  value={selectedProductId}
                  onChange={(e) => setSelectedProductId(e.target.value)}
                >
                  <option value="">Choose a product...</option>
                  {products.map((p) => (
                    <option key={p.id} value={p.id} disabled={p.quantity <= 0}>
                      {p.name} ({p.color}) • ₹{p.price} • {p.quantity} left
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="label">Quantity</label>
                <input
                  type="number"
                  min="1"
                  className="input"
                  value={qtyInput}
                  onChange={(e) => setQtyInput(e.target.value)}
                />
              </div>
              <button type="button" onClick={addToCart} className="btn-primary bg-emerald-600 hover:bg-emerald-700">
                <Plus className="h-4 w-4" />
                Add
              </button>
            </div>
          </div>

          <div className="card overflow-hidden">
            <div className="border-b border-surface-strokeLight dark:border-surface-strokeDark px-5 py-3.5">
              <h2 className="text-sm font-semibold text-slate-900 dark:text-white">
                Bill Items ({cart.length})
              </h2>
            </div>
            {!cart.length ? (
              <div className="p-8 text-center text-sm text-slate-400">
                No items added yet. Select a product above and click Add.
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-sm">
                  <thead className="bg-slate-50 dark:bg-surface-panelDark text-left text-xs uppercase text-slate-500">
                    <tr>
                      <th className="px-5 py-3">Item</th>
                      <th className="px-5 py-3 text-center">Qty</th>
                      <th className="px-5 py-3 text-right">Rate</th>
                      <th className="px-5 py-3 text-right">Total</th>
                      <th className="px-5 py-3 text-right">Remove</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
                    {cart.map((l) => (
                      <tr key={l.product.id}>
                        <td className="px-5 py-3 font-medium text-slate-800 dark:text-slate-100">
                          {l.product.name} <span className="text-slate-400">({l.product.color})</span>
                        </td>
                        <td className="px-5 py-3 text-center">{l.quantity}</td>
                        <td className="px-5 py-3 text-right">{formatCurrency(l.product.price)}</td>
                        <td className="px-5 py-3 text-right font-semibold">{formatCurrency(l.product.price * l.quantity)}</td>
                        <td className="px-5 py-3 text-right">
                          <button
                            onClick={() => removeLine(l.product.id)}
                            className="rounded-lg p-1.5 text-red-500 hover:bg-red-50 dark:hover:bg-slate-800"
                            aria-label="Remove line item"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>

        {/* Right: Summary */}
        <div className="card p-5 h-fit space-y-4">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white">Invoice Summary</h2>
          <div>
            <label className="label">Discount (%)</label>
            <input
              type="number"
              min="0"
              max="100"
              step="0.5"
              className="input"
              value={discountPct}
              onChange={(e) => setDiscountPct(e.target.value)}
            />
          </div>

          <div className="space-y-2.5 text-sm border-t border-surface-strokeLight dark:border-surface-strokeDark pt-4">
            <div className="flex justify-between">
              <span className="text-slate-500 dark:text-slate-400">Subtotal</span>
              <span className="font-semibold">{formatCurrency(totals.subtotal)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-500 dark:text-slate-400">Discount</span>
              <span className="font-semibold text-red-600 dark:text-red-400">- {formatCurrency(totals.discount)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-500 dark:text-slate-400">GST ({totals.gstPct}%)</span>
              <span className="font-semibold">{formatCurrency(totals.gstAmount)}</span>
            </div>
            <div className="flex justify-between border-t border-surface-strokeLight dark:border-surface-strokeDark pt-3 text-base font-bold text-brand dark:text-indigo-300">
              <span>Grand Total</span>
              <span>{formatCurrency(totals.grandTotal)}</span>
            </div>
          </div>

          <button
            onClick={handleGenerateBill}
            disabled={submitting || !cart.length}
            className="btn-primary w-full py-3"
          >
            {submitting && <Loader2 className="h-4 w-4 animate-spin" />}
            Generate Invoice &amp; Update Stock
          </button>
          <p className="text-[11px] text-slate-400 leading-relaxed">
            Each cart item is submitted to <code>billing/create_bill.php</code> to atomically record the sale and deduct MySQL stock.
          </p>
        </div>
      </div>

      {/* Printable Invoice Modal */}
      <Modal
        open={!!invoice}
        title={`Invoice Saved #${invoice?.invoiceNo || ''}`}
        onClose={() => setInvoice(null)}
        maxWidth="max-w-xl"
      >
        {invoice && (
          <div>
            <div className="rounded-lg bg-brand p-5 text-white mb-4 flex items-start justify-between">
              <div>
                <h3 className="text-lg font-bold">{settings.shopName}</h3>
                {settings.shopAddress && <p className="text-xs text-indigo-100">{settings.shopAddress}</p>}
                {(settings.shopPhone || settings.gstNumber) && (
                  <p className="text-[11px] text-indigo-200 mt-1">
                    {settings.shopPhone ? `Ph: ${settings.shopPhone}` : ''}
                    {settings.shopPhone && settings.gstNumber ? ' | ' : ''}
                    {settings.gstNumber ? `GSTIN: ${settings.gstNumber}` : ''}
                  </p>
                )}
              </div>
              <div className="text-right">
                <span className="inline-flex items-center gap-1 rounded bg-white/15 px-2 py-0.5 text-[11px] font-semibold">
                  <CheckCircle2 className="h-3 w-3" /> TAX INVOICE
                </span>
                <p className="text-xs mt-1">#{invoice.invoiceNo}</p>
                <p className="text-[11px] text-indigo-200">{invoice.dateStr}</p>
              </div>
            </div>

            <div className="flex justify-between text-xs text-slate-600 dark:text-slate-300 mb-3">
              <span><strong>Bill To:</strong> {invoice.customerName}</span>
              <span><strong>Payment:</strong> {invoice.paymentMethod}</span>
            </div>

            <table className="w-full text-xs border-y border-surface-strokeLight dark:border-surface-strokeDark mb-3">
              <thead>
                <tr className="text-left text-slate-500">
                  <th className="py-2">Item</th>
                  <th className="py-2 text-center">Qty</th>
                  <th className="py-2 text-right">Rate</th>
                  <th className="py-2 text-right">Amount</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {invoice.lines.map((l) => (
                  <tr key={l.product.id}>
                    <td className="py-2">{l.product.name} ({l.product.color})</td>
                    <td className="py-2 text-center">{l.quantity}</td>
                    <td className="py-2 text-right">{formatCurrency(l.product.price)}</td>
                    <td className="py-2 text-right">{formatCurrency(l.product.price * l.quantity)}</td>
                  </tr>
                ))}
              </tbody>
            </table>

            <div className="space-y-1 text-xs ml-auto max-w-[220px]">
              <div className="flex justify-between"><span>Subtotal</span><span>{formatCurrency(invoice.subtotal)}</span></div>
              {invoice.discount > 0 && (
                <div className="flex justify-between text-red-600"><span>Discount</span><span>- {formatCurrency(invoice.discount)}</span></div>
              )}
              <div className="flex justify-between"><span>GST ({invoice.gstPct}%)</span><span>{formatCurrency(invoice.gstAmount)}</span></div>
              <div className="flex justify-between border-t pt-1.5 font-bold text-sm text-brand dark:text-indigo-300">
                <span>Grand Total</span><span>{formatCurrency(invoice.grandTotal)}</span>
              </div>
            </div>

            <div className="no-print mt-5 flex justify-end gap-2">
              <button onClick={() => setInvoice(null)} className="btn-secondary">Close</button>
              <button onClick={() => window.print()} className="btn-primary">
                <Printer className="h-4 w-4" />
                Print / Save PDF
              </button>
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
}
