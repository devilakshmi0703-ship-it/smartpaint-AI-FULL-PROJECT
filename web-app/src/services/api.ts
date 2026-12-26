import axios from 'axios';
import type { ApiResponse } from '../types';

const BASE_URL = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/+$/, '');

export const apiClient = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
});

export function toFormData(fields: Record<string, string | number | boolean | null | undefined>): URLSearchParams {
  const params = new URLSearchParams();
  Object.entries(fields).forEach(([key, value]) => {
    if (value !== undefined && value !== null) {
      params.append(key, String(value));
    }
  });
  return params;
}

export async function apiGet<T>(url: string, params?: Record<string, string | number>): Promise<ApiResponse<T>> {
  const res = await apiClient.get<ApiResponse<T>>(url, { params });
  return res.data;
}

export async function apiPost<T>(
  url: string,
  fields: Record<string, string | number | boolean | null | undefined>
): Promise<ApiResponse<T>> {
  const res = await apiClient.post<ApiResponse<T>>(url, toFormData(fields), {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  });
  return res.data;
}

export function getErrorMessage(err: unknown, fallback = 'Something went wrong'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string } | undefined;
    if (data?.message) return data.message;
    if (err.code === 'ECONNABORTED') return 'Request timed out. Check if XAMPP Apache & MySQL are running.';
    if (!err.response) return 'Cannot reach backend server. Ensure XAMPP Apache & MySQL are started.';
    return err.message || fallback;
  }
  if (err instanceof Error) return err.message;
  return fallback;
}
