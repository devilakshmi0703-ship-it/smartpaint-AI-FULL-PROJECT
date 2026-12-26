import { useState, type FormEvent } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Package,
  Receipt,
  History,
  Users,
  BarChart3,
  Truck,
  ClipboardList,
  Wallet,
  UserCog,
  Palette,
  TrendingUp,
  Paintbrush,
  Search,
  User,
  Settings,
  HelpCircle,
  Info,
  LogOut,
  Menu,
  X,
  Moon,
  Sun,
} from 'lucide-react';
import { useAuth } from '../store/AuthContext';
import { useSettings } from '../store/SettingsContext';
import { ConfirmDialog } from '../components/ui/Modal';

interface NavSection {
  title: string;
  items: { to: string; label: string; icon: React.ComponentType<{ className?: string }> }[];
}

const NAV_SECTIONS: NavSection[] = [
  {
    title: 'Core Operations',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/inventory', label: 'Inventory', icon: Package },
      { to: '/billing', label: 'Quick Bill', icon: Receipt },
      { to: '/orders', label: 'Order History', icon: History },
      { to: '/customers', label: 'Customers', icon: Users },
      { to: '/analytics', label: 'Sales Analytics', icon: BarChart3 },
    ],
  },
  {
    title: 'AI Suite',
    items: [
      { to: '/ai/color-predictor', label: 'AI Color Predictor', icon: Palette },
      { to: '/ai/wall-visualizer', label: 'AI Wall Visualizer', icon: Paintbrush },
      { to: '/ai/business-forecast', label: 'AI Forecast', icon: TrendingUp },
    ],
  },
  {
    title: 'Management',
    items: [
      { to: '/suppliers', label: 'Suppliers', icon: Truck },
      { to: '/purchase-orders', label: 'Purchase Orders', icon: ClipboardList },
      { to: '/expenses', label: 'Expenses', icon: Wallet },
      { to: '/employees', label: 'Staff', icon: UserCog },
    ],
  },
  {
    title: 'System',
    items: [
      { to: '/search', label: 'Global Search', icon: Search },
      { to: '/profile', label: 'Profile', icon: User },
      { to: '/settings', label: 'Settings', icon: Settings },
      { to: '/help', label: 'Help & Support', icon: HelpCircle },
      { to: '/about', label: 'About', icon: Info },
    ],
  },
];

export function AppLayout() {
  const { user, email, logout } = useAuth();
  const { settings, toggleDarkMode } = useSettings();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [logoutConfirm, setLogoutConfirm] = useState(false);

  const handleGlobalSearch = (e: FormEvent) => {
    e.preventDefault();
    const q = searchQuery.trim();
    if (!q) return;
    navigate(`/search?q=${encodeURIComponent(q)}`);
    setSidebarOpen(false);
  };

  const confirmLogout = () => {
    logout();
    setLogoutConfirm(false);
    navigate('/login', { replace: true });
  };

  const sidebarContent = (
    <div className="flex h-full flex-col bg-brand dark:bg-surface-panelDark text-white">
      {/* Brand header */}
      <div className="flex items-center justify-between px-5 py-4 border-b border-white/10">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-white/15">
            <Paintbrush className="h-5 w-5 text-white" />
          </div>
          <div>
            <div className="text-sm font-bold tracking-tight">SmartPaint AI</div>
            <div className="text-[10px] uppercase tracking-wider text-indigo-200">Store Manager</div>
          </div>
        </div>
        <button
          onClick={() => setSidebarOpen(false)}
          className="rounded-lg p-1 text-indigo-200 hover:bg-white/10 lg:hidden"
          aria-label="Close sidebar"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      {/* Navigation */}
      <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-5">
        {NAV_SECTIONS.map((section) => (
          <div key={section.title}>
            <div className="px-3 mb-1.5 text-[10px] font-semibold uppercase tracking-wider text-indigo-200/70">
              {section.title}
            </div>
            <div className="space-y-0.5">
              {section.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    onClick={() => setSidebarOpen(false)}
                    className={({ isActive }) =>
                      `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition ${
                        isActive
                          ? 'bg-white/20 text-white shadow-sm'
                          : 'text-indigo-100/85 hover:bg-white/10 hover:text-white'
                      }`
                    }
                  >
                    <Icon className="h-4 w-4 shrink-0" />
                    <span className="truncate">{item.label}</span>
                  </NavLink>
                );
              })}
            </div>
          </div>
        ))}
      </nav>

      {/* Footer user summary */}
      <div className="border-t border-white/10 p-3">
        <div className="flex items-center gap-2.5 rounded-lg bg-white/10 px-3 py-2.5 mb-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-full bg-brand-accent text-xs font-bold text-white uppercase">
            {(user?.name || 'U').slice(0, 1)}
          </div>
          <div className="min-w-0 flex-1">
            <div className="truncate text-xs font-semibold text-white">{user?.name || 'Admin'}</div>
            <div className="truncate text-[11px] text-indigo-200">{email}</div>
          </div>
        </div>
        <button
          onClick={() => setLogoutConfirm(true)}
          className="flex w-full items-center justify-center gap-2 rounded-lg px-3 py-2 text-xs font-medium text-red-200 hover:bg-red-500/20 hover:text-white transition"
        >
          <LogOut className="h-4 w-4" />
          Sign Out
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-surface-light dark:bg-surface-dark">
      {/* Desktop Sidebar */}
      <aside className="no-print hidden lg:fixed lg:inset-y-0 lg:left-0 lg:z-30 lg:block lg:w-64">
        {sidebarContent}
      </aside>

      {/* Mobile Drawer */}
      {sidebarOpen && (
        <div className="no-print fixed inset-0 z-40 flex lg:hidden">
          <div
            className="fixed inset-0 bg-black/50"
            onClick={() => setSidebarOpen(false)}
          />
          <aside className="relative z-50 w-64 max-w-[82vw] h-full shadow-2xl">
            {sidebarContent}
          </aside>
        </div>
      )}

      {/* Main Content */}
      <div className="flex flex-1 flex-col lg:pl-64 min-w-0">
        {/* Top Navbar */}
        <header className="no-print sticky top-0 z-20 flex h-16 items-center justify-between gap-3 border-b border-surface-strokeLight dark:border-surface-strokeDark bg-white/95 dark:bg-surface-panelDark/95 px-4 sm:px-6 backdrop-blur">
          <div className="flex items-center gap-3 flex-1 max-w-md">
            <button
              onClick={() => setSidebarOpen(true)}
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800 lg:hidden"
              aria-label="Open menu"
            >
              <Menu className="h-5 w-5" />
            </button>
            <form onSubmit={handleGlobalSearch} className="relative flex-1">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search products, customers, suppliers..."
                className="w-full rounded-lg border border-surface-strokeLight dark:border-surface-strokeDark bg-surface-light dark:bg-surface-cardDark py-2 pl-9 pr-3 text-sm text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:border-brand focus:outline-none focus:ring-2 focus:ring-brand/20"
              />
            </form>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={toggleDarkMode}
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800"
              title={settings.darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
              aria-label="Toggle theme"
            >
              {settings.darkMode ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
            </button>
            <NavLink
              to="/profile"
              className="hidden sm:flex items-center gap-2 rounded-lg border border-surface-strokeLight dark:border-surface-strokeDark px-3 py-1.5 text-sm font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800"
            >
              <User className="h-4 w-4 text-brand dark:text-indigo-400" />
              <span className="max-w-[140px] truncate">{user?.name || 'Profile'}</span>
            </NavLink>
          </div>
        </header>

        {/* Page body */}
        <main className="flex-1 p-4 sm:p-6 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>

      <ConfirmDialog
        open={logoutConfirm}
        title="Sign Out"
        message="Are you sure you want to sign out of SmartPaint AI?"
        confirmLabel="Sign Out"
        onConfirm={confirmLogout}
        onCancel={() => setLogoutConfirm(false)}
      />
    </div>
  );
}
