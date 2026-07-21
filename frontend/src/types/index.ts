export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'PACKING' | 'SHIPPING' | 'COMPLETED' | 'CANCELLED';

export type SalesChannel = 'WEBSITE' | 'SHOPEE' | 'FACEBOOK' | 'OTHER';

export interface User {
  username: string;
  fullName: string;
  email: string;
  phone: string;
  storeName: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  fullName: string;
  email: string;
  phone: string;
  storeName: string;
}

export interface CustomerResponse {
  id: string;
  name: string;
  phone: string;
  email: string | null;
  address: string | null;
  ordersCount?: number; // Backend might send ordersCount in custom queries
}

export interface ProductResponse {
  id: string;
  name: string;
  code: string;
  price: number;
  stockQuantity: number;
}

export interface OrderItemResponse {
  id: string;
  product: {
    id: string;
    name: string;
    code: string;
    price: number;
  };
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface OrderResponse {
  id: string;
  orderCode: string;
  customer: CustomerResponse;
  orderDate: string;
  totalAmount: number;
  status: OrderStatus;
  salesChannel: SalesChannel;
  shippingAddress: string;
  note: string | null;
  items: OrderItemResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface DashboardStats {
  todayOrders: number;
  todayRevenue: number;
  pendingOrders: number;
  shippingOrders: number;
  totalOrders: number;
  totalRevenue: number;
}

export interface DashboardStatusCount {
  status: OrderStatus;
  count: number;
  label: string;
  color: string;
}

export interface DashboardChannelCount {
  channel: SalesChannel;
  count: number;
  label: string;
}

export interface DashboardRecentOrder {
  id: string;
  orderCode: string;
  customerName: string;
  totalAmount: number;
  status: OrderStatus;
  createdAt: string;
}

export interface DashboardLowStockProduct {
  id: string;
  name: string;
  code: string;
  stockQuantity: number;
  price: number;
}

export interface DashboardResponse {
  stats: DashboardStats;
  ordersByStatus: DashboardStatusCount[];
  ordersByChannel: DashboardChannelCount[];
  recentOrders: DashboardRecentOrder[];
  lowStockProducts: DashboardLowStockProduct[];
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
