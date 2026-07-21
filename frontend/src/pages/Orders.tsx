import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import axiosClient from '../api/axiosClient';
import type { PageResponse, OrderResponse, OrderStatus } from '../types';
import { 
  Search, 
  Plus, 
  Trash2, 
  Eye, 
  ChevronLeft, 
  ChevronRight, 
  MoreHorizontal,
  RefreshCw,
  Loader2
} from 'lucide-react';
import { Link } from 'react-router-dom';
import { getStatusBadgeClass, getStatusLabel, getChannelLabel } from './Dashboard';
import toast from 'react-hot-toast';

export const Orders: React.FC = () => {
  const queryClient = useQueryClient();

  // Search & Filter state
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [channel, setChannel] = useState('');
  const [page, setPage] = useState(0);
  const size = 10;

  // Active action menu tracker (stores order ID)
  const [activeMenuId, setActiveMenuId] = useState<string | null>(null);

  // Fetch orders
  const { data: pageData, isLoading, isError, refetch } = useQuery<PageResponse<OrderResponse>>({
    queryKey: ['orders', search, status, channel, page],
    queryFn: async () => {
      const params: any = { page, size };
      if (search.trim()) params.search = search;
      if (status) params.status = status;
      if (channel) params.channel = channel;
      
      const response = await axiosClient.get<PageResponse<OrderResponse>>('/orders', { params });
      return response.data;
    },
  });

  // Mutation: Update status
  const updateStatusMutation = useMutation({
    mutationFn: async ({ id, newStatus }: { id: string; newStatus: string }) => {
      const response = await axiosClient.put<OrderResponse>(`/orders/${id}/status`, null, {
        params: { status: newStatus }
      });
      return response.data;
    },
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success(`Cập nhật trạng thái đơn ${data.orderCode} thành công.`);
      setActiveMenuId(null);
    },
    onError: () => {
      toast.error('Không thể cập nhật trạng thái đơn hàng.');
    }
  });

  // Mutation: Delete order
  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      await axiosClient.delete(`/orders/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success('Hủy/Xóa đơn hàng thành công.');
      setActiveMenuId(null);
    },
    onError: () => {
      toast.error('Không thể xóa đơn hàng.');
    }
  });

  const handleUpdateStatus = (id: string, newStatus: string) => {
    updateStatusMutation.mutate({ id, newStatus });
  };

  const handleDeleteOrder = (id: string) => {
    if (window.confirm('Bạn có chắc chắn muốn hủy/xóa đơn hàng này không?')) {
      deleteMutation.mutate(id);
    }
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearch(e.target.value);
    setPage(0); // Reset page on new search
  };

  const handleStatusChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setStatus(e.target.value);
    setPage(0);
  };

  const handleChannelChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setChannel(e.target.value);
    setPage(0);
  };

  const getValidTransitions = (currentStatus: OrderStatus): OrderStatus[] => {
    switch (currentStatus) {
      case 'PENDING':
        return ['CONFIRMED', 'CANCELLED'];
      case 'CONFIRMED':
        return ['PACKING', 'CANCELLED'];
      case 'PACKING':
        return ['SHIPPING'];
      case 'SHIPPING':
        return ['COMPLETED', 'CANCELLED'];
      default:
        return [];
    }
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-headline-md text-slate-800">Quản lý đơn hàng</h2>
          <p className="text-body-sm text-slate-500">Tìm kiếm, lọc và cập nhật trạng thái đơn hàng.</p>
        </div>
        <Link
          to="/orders/create"
          className="bg-primary hover:bg-primary-container text-white px-4 py-2.5 rounded-lg text-sm font-semibold flex items-center gap-2 shadow-sm transition-all self-start sm:self-auto"
        >
          <Plus size={16} />
          Tạo đơn hàng
        </Link>
      </div>

      {/* Filters & Search */}
      <div className="bg-surface-container-lowest border border-outline-variant p-4 rounded-lg shadow-sm grid grid-cols-1 sm:grid-cols-3 gap-3">
        {/* Search Input */}
        <div className="relative">
          <Search size={16} className="absolute left-3 top-3 text-slate-400" />
          <input
            type="text"
            value={search}
            onChange={handleSearchChange}
            placeholder="Mã đơn hàng, tên khách hàng..."
            className="w-full bg-surface-container-low border border-transparent focus:border-primary-container pl-10 pr-4 py-2 rounded-lg text-sm outline-none transition-all placeholder:text-slate-400 focus:bg-white"
          />
        </div>

        {/* Status Filter */}
        <select
          value={status}
          onChange={handleStatusChange}
          className="w-full bg-surface-container-low border border-transparent focus:border-primary-container px-3 py-2 rounded-lg text-sm outline-none transition-all focus:bg-white text-slate-700"
        >
          <option value="">Tất cả trạng thái</option>
          <option value="PENDING">Chờ xác nhận</option>
          <option value="CONFIRMED">Đã xác nhận</option>
          <option value="PACKING">Đang đóng gói</option>
          <option value="SHIPPING">Đang giao hàng</option>
          <option value="COMPLETED">Đã hoàn thành</option>
          <option value="CANCELLED">Đã hủy</option>
        </select>

        {/* Channel Filter */}
        <select
          value={channel}
          onChange={handleChannelChange}
          className="w-full bg-surface-container-low border border-transparent focus:border-primary-container px-3 py-2 rounded-lg text-sm outline-none transition-all focus:bg-white text-slate-700"
        >
          <option value="">Tất cả kênh bán</option>
          <option value="WEBSITE">Website</option>
          <option value="SHOPEE">Shopee</option>
          <option value="FACEBOOK">Facebook</option>
          <option value="OTHER">Khác</option>
        </select>
      </div>

      {/* Orders Table */}
      <div className="bg-surface-container-lowest border border-outline-variant rounded-lg shadow-sm overflow-hidden">
        {isLoading ? (
          <div className="py-20 flex flex-col items-center justify-center gap-2">
            <Loader2 size={28} className="animate-spin text-primary" />
            <p className="text-sm text-slate-400">Đang tải danh sách đơn hàng...</p>
          </div>
        ) : isError ? (
          <div className="py-16 text-center">
            <p className="text-sm text-error font-medium">Lỗi khi tải danh sách đơn hàng.</p>
            <button
              onClick={() => refetch()}
              className="mt-2 text-xs text-primary hover:underline flex items-center gap-1 mx-auto"
            >
              <RefreshCw size={12} /> Tải lại
            </button>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="bg-surface-container-low border-b border-outline-variant text-slate-500 uppercase tracking-wider font-semibold">
                    <th className="py-3 px-4 w-12">#</th>
                    <th className="py-3 px-4">Mã đơn</th>
                    <th className="py-3 px-4">Khách hàng</th>
                    <th className="py-3 px-4">Kênh bán</th>
                    <th className="py-3 px-4">Tổng tiền</th>
                    <th className="py-3 px-4">Trạng thái</th>
                    <th className="py-3 px-4">Ngày tạo</th>
                    <th className="py-3 px-4 text-right">Thao tác</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline-variant text-slate-700">
                  {pageData?.content.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="py-12 text-center text-slate-400 text-sm">
                        Không tìm thấy đơn hàng nào.
                      </td>
                    </tr>
                  ) : (
                    pageData?.content.map((order, index) => {
                      const absoluteIndex = page * size + index + 1;
                      const validTransitions = getValidTransitions(order.status);
                      const isMenuOpen = activeMenuId === order.id;

                      return (
                        <tr key={order.id} className="hover:bg-slate-50 transition-colors">
                          <td className="py-3.5 px-4 font-medium text-slate-400">{absoluteIndex}</td>
                          <td className="py-3.5 px-4 font-semibold text-primary">
                            <Link to={`/orders/${order.id}`} className="hover:underline text-mono-label">
                              {order.orderCode}
                            </Link>
                          </td>
                          <td className="py-3.5 px-4">
                            <div className="font-semibold text-slate-800">{order.customer.name}</div>
                            <div className="text-[10px] text-slate-500 mt-0.5">{order.customer.phone}</div>
                          </td>
                          <td className="py-3.5 px-4">
                            <span className="bg-slate-100 text-slate-700 px-2 py-0.5 rounded font-medium">
                              {getChannelLabel(order.salesChannel)}
                            </span>
                          </td>
                          <td className="py-3.5 px-4 font-bold text-slate-800">
                            {formatCurrency(order.totalAmount)}
                          </td>
                          <td className="py-3.5 px-4">
                            <span className={`inline-block px-2.5 py-0.5 rounded-full border text-[11px] font-semibold uppercase ${getStatusBadgeClass(order.status)}`}>
                              {getStatusLabel(order.status)}
                            </span>
                          </td>
                          <td className="py-3.5 px-4 text-slate-500">
                            {new Date(order.createdAt).toLocaleDateString('vi-VN')}<br/>
                            <span className="text-[10px] text-slate-400">{new Date(order.createdAt).toLocaleTimeString('vi-VN', {hour: '2-digit', minute:'2-digit'})}</span>
                          </td>
                          <td className="py-3.5 px-4 text-right relative">
                            <div className="inline-flex items-center gap-1.5 justify-end">
                              <Link
                                to={`/orders/${order.id}`}
                                className="p-1 text-slate-400 hover:text-primary rounded hover:bg-slate-100 transition-colors"
                                title="Xem chi tiết"
                              >
                                <Eye size={16} />
                              </Link>

                              {/* Dropdown Menu Toggle */}
                              <div className="relative">
                                <button
                                  onClick={() => setActiveMenuId(isMenuOpen ? null : order.id)}
                                  className="p-1 text-slate-400 hover:text-slate-700 rounded hover:bg-slate-100 transition-colors"
                                >
                                  <MoreHorizontal size={16} />
                                </button>

                                {isMenuOpen && (
                                  <>
                                    {/* Transparent click shield */}
                                    <div className="fixed inset-0 z-40" onClick={() => setActiveMenuId(null)} />

                                    <div className="absolute right-0 mt-1 w-44 bg-white rounded-lg shadow-lg border border-outline-variant py-1 z-50 text-left">
                                      {validTransitions.length > 0 && (
                                        <div className="px-3 py-1 text-[10px] uppercase font-bold text-slate-400 border-b border-outline-variant">
                                          Chuyển trạng thái
                                        </div>
                                      )}
                                      {validTransitions.map((tStatus) => (
                                        <button
                                          key={tStatus}
                                          onClick={() => handleUpdateStatus(order.id, tStatus)}
                                          className="w-full px-3 py-1.5 text-xs text-slate-700 hover:bg-slate-100 transition-colors text-left font-medium"
                                        >
                                          ➜ {getStatusLabel(tStatus)}
                                        </button>
                                      ))}

                                      <div className="h-[1px] bg-outline-variant my-1" />
                                      <button
                                        onClick={() => handleDeleteOrder(order.id)}
                                        className="w-full px-3 py-1.5 text-xs text-error hover:bg-error-container hover:text-error transition-colors text-left flex items-center gap-1.5 font-semibold"
                                      >
                                        <Trash2 size={12} />
                                        Hủy / Xóa đơn
                                      </button>
                                    </div>
                                  </>
                                )}
                              </div>
                            </div>
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {pageData && pageData.totalPages > 1 && (
              <div className="px-4 py-3 bg-surface-container-low border-t border-outline-variant flex items-center justify-between text-slate-600 text-xs">
                <div>
                  Hiển thị <span className="font-semibold">{pageData.number * size + 1}</span> đến{' '}
                  <span className="font-semibold">
                    {Math.min((pageData.number + 1) * size, pageData.totalElements)}
                  </span>{' '}
                  trong tổng số <span className="font-semibold">{pageData.totalElements}</span> đơn hàng
                </div>
                <div className="flex items-center gap-1">
                  <button
                    onClick={() => setPage((prev) => Math.max(0, prev - 1))}
                    disabled={pageData.first}
                    className="p-1.5 border border-outline-variant rounded-md hover:bg-surface-container transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                  >
                    <ChevronLeft size={16} />
                  </button>
                  {Array.from({ length: pageData.totalPages }).map((_, i) => (
                    <button
                      key={i}
                      onClick={() => setPage(i)}
                      className={`px-2.5 py-1 rounded-md border text-xs font-semibold ${
                        page === i
                          ? 'bg-primary border-primary text-white'
                          : 'border-outline-variant hover:bg-surface-container'
                      }`}
                    >
                      {i + 1}
                    </button>
                  ))}
                  <button
                    onClick={() => setPage((prev) => Math.min(pageData.totalPages - 1, prev + 1))}
                    disabled={pageData.last}
                    className="p-1.5 border border-outline-variant rounded-md hover:bg-surface-container transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                  >
                    <ChevronRight size={16} />
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};
