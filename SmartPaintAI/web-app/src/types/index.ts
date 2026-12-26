export interface ApiResponse<T = unknown> {
  status: 'success' | 'error';
  message: string;
  data?: T;
}

export interface UserProfile {
  id: number;
  name: string;
  email?: string;
  shop_name?: string;
  contact_no?: string;
  gst_no?: string;
  location?: string;
  created_at?: string;
}

export interface Product {
  id: number;
  name: string;
  color: string;
  price: number;
  quantity: number;
  brand?: string;
  category?: string;
  color_code?: string;
  paint_size?: string;
  purchase_price?: number;
  min_stock?: number;
}

export interface Customer {
  id: number;
  name: string;
  phone: string;
  points: number;
  email?: string;
  address?: string;
}

export interface Employee {
  id: number;
  name: string;
  role: string;
  status: string;
  phone?: string;
  email?: string;
  active?: number;
}

export interface Supplier {
  id: number;
  name: string;
  contact: string;
  category: string;
  email?: string;
  address?: string;
  company?: string;
}

export interface Expense {
  id: number;
  title: string;
  category: string;
  amount: number;
  date: string;
  payment_method?: string;
  description?: string;
}

export interface PurchaseOrder {
  id: number;
  supplier_name: string;
  item_name: string;
  quantity: number;
  total_cost: number;
  order_date: string;
  status: string;
  unit_cost?: number;
  stock_updated?: number;
}

export interface Sale {
  id: number;
  item_name: string;
  quantity: number;
  total_price: number;
  sale_date: string;
}

export interface DashboardStats {
  total_products: number;
  available_stock: number;
  low_stock_count: number;
  out_of_stock_count: number;
  total_customers: number;
  sales_today: number;
  sales_monthly: number;
  sales_total: number;
  pending_orders: number;
  total_expenses: number;
  recent_sales: Sale[];
}

export interface Palette {
  title: string;
  colors: string;
  hex1: string;
  hex2: string;
}

export interface SearchResults {
  products: Product[];
  customers: Customer[];
  suppliers: Supplier[];
  employees: Employee[];
}

export interface FeedbackItem {
  id: number;
  user_id: number | null;
  message: string;
  created_at: string;
}

export interface ShopSettings {
  shopName: string;
  shopAddress: string;
  shopPhone: string;
  shopEmail: string;
  gstNumber: string;
  gstPercentage: number;
  invoicePrefix: string;
  lowStockAlerts: boolean;
  darkMode: boolean;
}
