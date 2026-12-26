import { Paintbrush } from 'lucide-react';
import { PageHeader } from '../components/ui/Common';

export function AboutPage() {
  return (
    <div>
      <PageHeader title="About SmartPaint AI" subtitle="Retail paint management & AI visualization web suite" />

      <div className="max-w-2xl space-y-5">
        <div className="rounded-2xl bg-brand p-8 text-center text-white shadow-md">
          <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-white/15">
            <Paintbrush className="h-7 w-7" />
          </div>
          <h2 className="text-2xl font-bold">SmartPaint AI</h2>
          <p className="mt-1 text-xs text-indigo-200">Web Edition v1.0</p>
          <p className="mt-3 text-sm text-indigo-100">
            Intelligent Paint Retail Management &amp; AI Visualization Suite connected to the shared PHP &amp; MySQL backend.
          </p>
        </div>

        <div className="card p-6 space-y-3">
          <h3 className="text-base font-semibold text-slate-900 dark:text-white">Key Capabilities</h3>
          <ul className="list-disc pl-5 space-y-1.5 text-sm text-slate-600 dark:text-slate-300">
            <li>Live Dashboard with KPIs, low-stock alerts, and recent transactions</li>
            <li>Inventory Management with search, stock filters, and CRUD operations</li>
            <li>Multi-item Quick Billing with GST, discounts, and printable invoices</li>
            <li>Customer Directory with loyalty points &amp; Supplier Management</li>
            <li>Purchase Orders with duplicate-safe stock receiving</li>
            <li>Expenses, Staff Management, Sales Analytics, and Global Search</li>
            <li>AI Color Predictor, AI Business Forecast, and HTML5 Canvas Wall Visualizer</li>
          </ul>
        </div>

        <div className="card p-6">
          <h3 className="text-base font-semibold text-slate-900 dark:text-white mb-2">Technology Stack</h3>
          <p className="text-sm text-slate-600 dark:text-slate-300">
            React 18 • TypeScript • Vite • Tailwind CSS • React Router • Axios • Lucide Icons • Shared PHP REST APIs • MySQL Database
          </p>
          <p className="mt-3 text-xs font-semibold text-slate-500">
            Developed by ColourTrade SmartPaint AI Team
          </p>
        </div>
      </div>
    </div>
  );
}
