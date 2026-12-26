import { useState, type FormEvent } from 'react';
import { Save } from 'lucide-react';
import { useSettings } from '../store/SettingsContext';
import { useToast } from '../store/ToastContext';
import { PageHeader } from '../components/ui/Common';

export function SettingsPage() {
  const { settings, updateSettings } = useSettings();
  const { showToast } = useToast();

  const [shopName, setShopName] = useState(settings.shopName);
  const [shopAddress, setShopAddress] = useState(settings.shopAddress);
  const [shopPhone, setShopPhone] = useState(settings.shopPhone);
  const [shopEmail, setShopEmail] = useState(settings.shopEmail);
  const [gstNumber, setGstNumber] = useState(settings.gstNumber);
  const [gstPercentage, setGstPercentage] = useState(String(settings.gstPercentage));
  const [invoicePrefix, setInvoicePrefix] = useState(settings.invoicePrefix);
  const [lowStockAlerts, setLowStockAlerts] = useState(settings.lowStockAlerts);
  const [darkMode, setDarkMode] = useState(settings.darkMode);

  const handleSave = (e: FormEvent) => {
    e.preventDefault();
    const gst = Number(gstPercentage);
    if (!Number.isFinite(gst) || gst < 0 || gst > 100) {
      showToast('GST percentage must be between 0 and 100.', 'error');
      return;
    }
    updateSettings({
      shopName: shopName.trim() || 'SmartPaint AI Store',
      shopAddress: shopAddress.trim(),
      shopPhone: shopPhone.trim(),
      shopEmail: shopEmail.trim(),
      gstNumber: gstNumber.trim(),
      gstPercentage: gst,
      invoicePrefix: invoicePrefix.trim() || 'SPA',
      lowStockAlerts,
      darkMode,
    });
    showToast('Settings saved successfully!', 'success');
  };

  return (
    <div>
      <PageHeader title="Settings" subtitle="Configure appearance, alerts, and default invoice details" />

      <form onSubmit={handleSave} className="max-w-2xl space-y-5">
        <div className="card p-5 space-y-4">
          <h2 className="text-sm font-semibold text-slate-900 dark:text-white">Appearance &amp; Alerts</h2>
          <label className="flex items-center justify-between cursor-pointer">
            <span className="text-sm text-slate-700 dark:text-slate-300">Dark Mode</span>
            <input
              type="checkbox"
              checked={darkMode}
              onChange={(e) => {
                setDarkMode(e.target.checked);
                updateSettings({ darkMode: e.target.checked });
              }}
              className="h-4 w-4 accent-brand"
            />
          </label>
          <label className="flex items-center justify-between cursor-pointer">
            <span className="text-sm text-slate-700 dark:text-slate-300">Low-Stock Alerts</span>
            <input
              type="checkbox"
              checked={lowStockAlerts}
              onChange={(e) => setLowStockAlerts(e.target.checked)}
              className="h-4 w-4 accent-brand"
            />
          </label>
        </div>

        <div className="card p-5 space-y-4">
          <h2 className="text-sm font-semibold text-slate-900 dark:text-white">Business &amp; Invoice Details</h2>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="label">Business Name</label>
              <input type="text" className="input" value={shopName} onChange={(e) => setShopName(e.target.value)} />
            </div>
            <div>
              <label className="label">Phone Number</label>
              <input type="tel" className="input" value={shopPhone} onChange={(e) => setShopPhone(e.target.value)} />
            </div>
            <div>
              <label className="label">Business Email</label>
              <input type="email" className="input" value={shopEmail} onChange={(e) => setShopEmail(e.target.value)} />
            </div>
            <div>
              <label className="label">GSTIN Number</label>
              <input type="text" className="input" value={gstNumber} onChange={(e) => setGstNumber(e.target.value)} />
            </div>
            <div>
              <label className="label">Default GST (%)</label>
              <input type="number" min="0" max="100" step="0.5" className="input" value={gstPercentage} onChange={(e) => setGstPercentage(e.target.value)} />
            </div>
            <div>
              <label className="label">Invoice Prefix</label>
              <input type="text" className="input" value={invoicePrefix} onChange={(e) => setInvoicePrefix(e.target.value)} />
            </div>
          </div>
          <div>
            <label className="label">Shop Address</label>
            <input type="text" className="input" value={shopAddress} onChange={(e) => setShopAddress(e.target.value)} />
          </div>
        </div>

        <button type="submit" className="btn-primary">
          <Save className="h-4 w-4" />
          Save Settings
        </button>
      </form>
    </div>
  );
}
