import { createContext, useContext, useState, useCallback, type ReactNode } from 'react';
import type { UserProfile } from '../types';

const STORAGE_KEY = 'smartpaint_session';

interface SessionState {
  user: UserProfile | null;
  email: string;
  isAuthenticated: boolean;
}

interface AuthContextValue extends SessionState {
  login: (user: UserProfile, email: string) => void;
  updateUser: (partial: Partial<UserProfile>) => void;
  logout: () => void;
}

function loadInitialSession(): SessionState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return { user: null, email: '', isAuthenticated: false };
    const parsed = JSON.parse(raw) as { user: UserProfile; email: string };
    if (parsed?.user?.id) {
      return { user: parsed.user, email: parsed.email || parsed.user.email || '', isAuthenticated: true };
    }
  } catch {
    // ignore corrupt storage
  }
  return { user: null, email: '', isAuthenticated: false };
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<SessionState>(loadInitialSession);

  const login = useCallback((user: UserProfile, email: string) => {
    const normalized: UserProfile = { ...user, id: Number(user.id), email: user.email || email };
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ user: normalized, email }));
    setState({ user: normalized, email, isAuthenticated: true });
  }, []);

  const updateUser = useCallback((partial: Partial<UserProfile>) => {
    setState((prev) => {
      if (!prev.user) return prev;
      const updated = { ...prev.user, ...partial };
      localStorage.setItem(STORAGE_KEY, JSON.stringify({ user: updated, email: prev.email }));
      return { ...prev, user: updated };
    });
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY);
    setState({ user: null, email: '', isAuthenticated: false });
  }, []);

  return (
    <AuthContext.Provider value={{ ...state, login, updateUser, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
