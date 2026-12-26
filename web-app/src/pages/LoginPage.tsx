import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Paintbrush, Mail, Lock, Loader2, Eye, EyeOff } from 'lucide-react';
import { authService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useAuth } from '../store/AuthContext';
import { useToast } from '../store/ToastContext';

export function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const { showToast } = useToast();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    if (!email.trim() || !password.trim()) {
      setError('Please enter your email and password.');
      return;
    }

    setLoading(true);
    try {
      const res = await authService.login(email.trim(), password);
      if (res.status === 'success' && res.data) {
        login(res.data, email.trim());
        showToast(`Welcome back, ${res.data.name}!`, 'success');
        navigate('/dashboard', { replace: true });
      } else {
        setError(res.message || 'Invalid credentials');
      }
    } catch (err) {
      setError(getErrorMessage(err, 'Login failed'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-brand-soft via-surface-light to-white dark:from-surface-dark dark:via-surface-panelDark dark:to-surface-dark p-4">
      <div className="w-full max-w-md card p-8 shadow-lg">
        <div className="mb-7 flex flex-col items-center text-center">
          <div className="mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-brand text-white shadow-md">
            <Paintbrush className="h-7 w-7" />
          </div>
          <h1 className="text-2xl font-bold text-brand dark:text-white tracking-tight">SmartPaint AI</h1>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
            Your Intelligent Paint Partner
          </p>
        </div>

        {error && (
          <div className="mb-4 rounded-lg border border-red-200 bg-red-50 px-3.5 py-2.5 text-sm text-red-700 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-300">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="email" className="label">Admin Email</label>
            <div className="relative">
              <Mail className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                id="email"
                type="email"
                autoComplete="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="admin@smartpaint.com"
                className="input pl-10"
                required
              />
            </div>
          </div>

          <div>
            <label htmlFor="password" className="label">Password</label>
            <div className="relative">
              <Lock className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                id="password"
                type={showPassword ? 'text' : 'password'}
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter your password"
                className="input pl-10 pr-10"
                required
              />
              <button
                type="button"
                onClick={() => setShowPassword((s) => !s)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"
                aria-label="Toggle password visibility"
              >
                {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
              </button>
            </div>
          </div>

          <div className="flex justify-end">
            <Link to="/forgot-password" className="text-xs font-medium text-brand dark:text-indigo-400 hover:underline">
              Forgot Password?
            </Link>
          </div>

          <button type="submit" disabled={loading} className="btn-primary w-full py-3">
            {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : null}
            {loading ? 'Signing in...' : 'LOG IN'}
          </button>
        </form>

        <div className="mt-6 border-t border-surface-strokeLight dark:border-surface-strokeDark pt-5 text-center text-sm text-slate-500 dark:text-slate-400">
          New here?{' '}
          <Link to="/signup" className="font-semibold text-brand dark:text-indigo-400 hover:underline">
            Create account
          </Link>
        </div>
      </div>
    </div>
  );
}
