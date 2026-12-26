import { apiGet, apiPost } from './api';
import type {
  Customer,
  DashboardStats,
  Employee,
  Expense,
  FeedbackItem,
  Palette,
  Product,
  PurchaseOrder,
  Sale,
  SearchResults,
  Supplier,
  UserProfile,
} from '../types';

export const authService = {
  login: (email: string, password: string) =>
    apiPost<UserProfile>('/auth/login.php', { email, password }),

  register: (name: string, email: string, password: string) =>
    apiPost<{ user_id: number }>('/auth/register.php', { name, email, password }),

  forgotPassword: (email: string) =>
    apiPost<void>('/auth/forgot_password.php', { email }),

  getProfile: (userId: number) =>
    apiGet<UserProfile>('/auth/get_profile.php', { user_id: userId }),

  updateProfile: (payload: {
    user_id: number;
    name: string;
    shop_name: string;
    contact_no: string;
    gst_no: string;
    location: string;
  }) => apiPost<UserProfile>('/auth/update_profile.php', payload),
};

export const dashboardService = {
  getStats: () => apiGet<DashboardStats>('/dashboard/get_stats.php'),
};

export const productService = {
  getAll: () => apiGet<Product[]>('/products/get_products.php'),
  add: (data: { name: string; color: string; price: number; quantity: number }) =>
    apiPost<{ id: number }>('/products/add_product.php', data),
  update: (data: { id: number; name: string; color: string; price: number; quantity: number }) =>
    apiPost<void>('/products/update_product.php', data),
  remove: (id: number) => apiPost<void>('/products/delete_product.php', { id }),
};

export const customerService = {
  getAll: () => apiGet<Customer[]>('/customers/get_customers.php'),
  add: (data: { name: string; phone: string; points: number }) =>
    apiPost<{ id: number }>('/customers/add_customer.php', data),
  update: (data: { id: number; name: string; phone: string; points: number }) =>
    apiPost<void>('/customers/update_customer.php', data),
  remove: (id: number) => apiPost<void>('/customers/delete_customer.php', { id }),
};

export const employeeService = {
  getAll: () => apiGet<Employee[]>('/employees/get_employees.php'),
  add: (data: { name: string; role: string; status: string }) =>
    apiPost<{ id: number }>('/employees/add_employee.php', data),
  update: (data: { id: number; name: string; role: string; status: string }) =>
    apiPost<void>('/employees/update_employee.php', data),
  remove: (id: number) => apiPost<void>('/employees/delete_employee.php', { id }),
};

export const supplierService = {
  getAll: () => apiGet<Supplier[]>('/suppliers/get_suppliers.php'),
  add: (data: { name: string; contact: string; category: string }) =>
    apiPost<{ id: number }>('/suppliers/add_supplier.php', data),
  update: (data: { id: number; name: string; contact: string; category: string }) =>
    apiPost<void>('/suppliers/update_supplier.php', data),
  remove: (id: number) => apiPost<void>('/suppliers/delete_supplier.php', { id }),
};

export const expenseService = {
  getAll: () => apiGet<Expense[]>('/expenses/get_expenses.php'),
  add: (data: { title: string; category: string; amount: number; date: string }) =>
    apiPost<{ id: number }>('/expenses/add_expense.php', data),
  update: (data: { id: number; title: string; category: string; amount: number; date: string }) =>
    apiPost<void>('/expenses/update_expense.php', data),
  remove: (id: number) => apiPost<void>('/expenses/delete_expense.php', { id }),
};

export const purchaseOrderService = {
  getAll: () => apiGet<PurchaseOrder[]>('/purchase_orders/get_orders.php'),
  add: (data: {
    supplier_name: string;
    item_name: string;
    quantity: number;
    total_cost: number;
    order_date: string;
    status: string;
  }) => apiPost<{ id: number }>('/purchase_orders/add_order.php', data),
  update: (data: {
    id: number;
    supplier_name: string;
    item_name: string;
    quantity: number;
    total_cost: number;
    order_date: string;
    status: string;
  }) => apiPost<void>('/purchase_orders/update_order.php', data),
  markReceived: (id: number) => apiPost<void>('/purchase_orders/mark_received.php', { id }),
  remove: (id: number) => apiPost<void>('/purchase_orders/delete_order.php', { id }),
};

export const billingService = {
  createBill: (data: { item_id: number; item_name: string; quantity: number; total_price: number }) =>
    apiPost<{ sale_id: number }>('/billing/create_bill.php', data),
  getOrders: () => apiGet<Sale[]>('/billing/get_orders.php'),
};

export const predictionService = {
  getColorPalettes: (room: string) =>
    apiGet<Palette[]>('/prediction/color_predict.php', { room }),
};

export const searchService = {
  globalSearch: (q: string) => apiGet<SearchResults>('/search/search.php', { q }),
};

export const feedbackService = {
  submit: (userId: number | null, message: string) =>
    apiPost<{ id: number }>('/feedback/submit_feedback.php', { user_id: userId, message }),
  getAll: () => apiGet<FeedbackItem[]>('/feedback/get_feedback.php'),
};
