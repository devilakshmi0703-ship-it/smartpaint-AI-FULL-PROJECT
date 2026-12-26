import { createContext, useContext, useEffect, useState, useCallback, type ReactNode } from 'react';
import type { ShopSettings } from '../types';

const SETTINGS_KEY = 'smartpaint_settings';

const DEFAULT_SETTINGS: ShopSettings = {
  shopName: 'SmartPaint AI Store',
  shopAddress: '',
  shopPhone: '',
  shopEmail: '',
  gstNumber: '',
  gstPercentage: 18,
  invoicePrefix: 'SPA',
  lowStockAlerts: true,
  darkMode: false,
};

interface SettingsContextValue {
  settings: ShopSettings;
  updateSettings: (partial: Partial<ShopSettings>) => void;
  toggleDarkMode: () => void;
}

function loadSettings(): ShopSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...(JSON.parse(raw) as Partial<ShopSettings>) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

const SettingsContext = createContext<SettingsContextValue | null>(null);

export function SettingsProvider({ children }: { children: ReactNode }) {
  const [settings, setSettings] = useState<ShopSettings>(loadSettings);

  useEffect(() => {
    const root = document.documentElement;
    if (settings.darkMode) root.classList.add('dark');
    else root.classList.remove('dark');
    localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
  }, [settings]);

  const updateSettings = useCallback((partial: Partial<ShopSettings>) => {
    setSettings((prev) => ({ ...prev, ...partial }));
  }, []);

  const toggleDarkMode = useCallback(() => {
    setSettings((prev) => ({ ...prev, darkMode: !prev.darkMode }));
  }, []);

  return (
    <SettingsContext.Provider value={{ settings, updateSettings, toggleDarkMode }}>
      {children}
    </SettingsContext.Provider>
  );
}

export function useSettings(): SettingsContextValue {
  const ctx = useContext(SettingsContext);
  if (!ctx) throw new Error('useSettings must be used inside SettingsProvider');
  return ctx;
}
