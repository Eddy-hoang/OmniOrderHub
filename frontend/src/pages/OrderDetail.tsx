import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import axiosClient from '../api/axiosClient';
import type { OrderResponse, OrderStatus } from '../types';
import { 
  ArrowLeft, 
  Calendar, 
  ShoppingBag, 
  User, 
  MapPin, 
  FileText, 
  Trash2, 
  Loader2, 
  RefreshCw,
  CheckCircle2
} from 'lucide-react';
import { getStatusBadgeClass, getStatusLabel, getChannelLabel } from './Dashboard';
import toast from 'react-hot-toast';

export const OrderDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [statusInput, setStatusInput] = useState<OrderStatus | ''>('');

  // Fetch Order details
  const { data: order, isLoading, isError } = useQuery<OrderResponse, Error>({
    queryKey: ['order-detail', id],
    queryFn: async () => {
      const response = await axiosClient.get<OrderResponse>(`/orders/${id}`);
      return response.data;
    }
  });

  useEffect(() => {
    if (order) {
      setStatusInput(order.status);
    }
  }, [order]);

  // Mutation: Update status
  const updateStatusMutation = useMutation({
    mutationFn: async (newStatus: string) => {
      const response = await axiosClient.put<OrderResponse>(`/orders/${id}/status`, null, {
        params: { status: newStatus }
      });
      return response.data;
    },
    onSuccess: (data) => {
      queryClient.setQueryData(['order-detail', id], data);
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success(`Cập nhật trạng thái thành công: ${getStatusLabel(data.status)}`);
    },
    onError: () => {
      toast.error('Không thể cập nhật trạng thái đơn hàng.');
    }
  });

  // Mutation: Delete order
  const deleteMutation = useMutation({
    mutationFn: async () => {
      await axiosClient.delete(`/orders/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success('Hủy/Xóa đơn hàng thành công.');
      navigate('/orders');
    },
    onError: () => {
      toast.error('Không thể xóa đơn hàng này.');
    }
  });

  const handleUpdateStatus = () => {
    if (statusInput && statusInput !== order?.status) {
      updateStatusMutation.mutate(statusInput);
    }
  };

  const handleDelete = () => {
    if (window.confirm('Bạn có chắc chắn muốn hủy/xóa đơn hàng này không?')) {
      deleteMutation.mutate();
    }
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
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

  if (isLoading) {
    return (
      <div className="h-[70vh] flex flex-col items-center justify-center gap-2">
        <Loader2 size={32} className="animate-spin text-primary" />
        <p className="text-sm text-slate-500">Đang tải chi tiết đơn hàng...</p>
      </div>
    );
  }

  if (isError || !order) {
    return (
      <div className="bg-error-container text-error p-6 rounded-lg border border-error/20 my-6">
        <h3 className="font-semibold text-base mb-2">Lỗi khi tải chi tiết đơn hàng</h3>
        <p className="text-sm mb-4">Mã đơn hàng không hợp lệ hoặc đã bị xóa khỏi hệ thống.</p>
        <button
          onClick={() => navigate('/orders')}
          className="bg-white border border-outline text-slate-700 px-3 py-1.5 rounded-lg text-xs font-semibold hover:bg-slate-50 flex items-center gap-1.5 transition-all"
        >
          <ArrowLeft size={14} /> Quay về danh sách
        </button>
      </div>
    );
  }

  const validTransitions = getValidTransitions(order.status);

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-outline-variant pb-4">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/orders')}
            className="p-2 hover:bg-surface-container rounded-lg text-slate-600 transition-colors"
          >
            <ArrowLeft size={20} />
          </button>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="text-headline-md text-slate-800 font-mono">{order.orderCode}</h2>
              <span className={`inline-block px-2.5 py-0.5 rounded-full border text-[11px] font-semibold uppercase ${getStatusBadgeClass(order.status)}`}>
                {getStatusLabel(order.status)}
              </span>
            </div>
            <p className="text-body-sm text-slate-500 flex items-center gap-1.5 mt-1">
              <Calendar size={14} /> Ngày tạo: {new Date(order.createdAt).toLocaleString('vi-VN')}
            </p>
          </div>
        </div>

        {/* Quick Delete */}
        <button
          onClick={handleDelete}
          disabled={deleteMutation.isPending}
          className="bg-white hover:bg-error-container text-slate-700 hover:text-error border border-outline hover:border-error/20 px-3 py-2 rounded-lg text-xs font-semibold flex items-center gap-1.5 shadow-sm transition-all self-start sm:self-auto disabled:opacity-50"
        >
          {deleteMutation.isPending ? (
            <Loader2 size={14} className="animate-spin" />
          ) : (
            <Trash2 size={14} />
          )}
          Hủy / Xóa đơn
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Columns (Order Items, Notes) */}
        <div className="lg:col-span-2 space-y-6">
          {/* Order Items Table */}
          <div className="bg-surface-container-lowest border border-outline-variant rounded-lg shadow-sm p-5 space-y-4">
            <h3 className="text-sm font-semibold text-slate-800 flex items-center gap-2">
              <ShoppingBag size={18} className="text-primary" />
              Danh sách sản phẩm mua
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-outline-variant text-slate-500 uppercase tracking-wider font-semibold">
                    <th className="pb-3 pr-2">Sản phẩm</th>
                    <th className="pb-3 pr-2 w-24">Mã SKU</th>
                    <th className="pb-3 pr-2 w-28 text-right">Đơn giá</th>
                    <th className="pb-3 pr-2 w-20 text-center">Số lượng</th>
                    <th className="pb-3 text-right w-28">Thành tiền</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline-variant text-slate-700">
                  {order.items.map((item) => (
                    <tr key={item.id} className="hover:bg-slate-50/50 transition-colors">
                      <td className="py-3.5 pr-2 font-medium text-slate-800">{item.product.name}</td>
                      <td className="py-3.5 pr-2 font-mono text-slate-500 text-mono-label">{item.product.code}</td>
                      <td className="py-3.5 pr-2 text-right font-semibold text-slate-700">
                        {formatCurrency(item.unitPrice)}
                      </td>
                      <td className="py-3.5 pr-2 text-center font-bold text-slate-800">{item.quantity}</td>
                      <td className="py-3.5 text-right font-bold text-slate-900">
                        {formatCurrency(item.totalPrice)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Total Panel */}
            <div className="flex justify-end pt-2">
              <div className="w-full sm:w-64 bg-slate-50 p-4 rounded-lg border border-outline-variant space-y-2 text-xs text-slate-600">
                <div className="flex justify-between">
                  <span>Tổng tiền hàng:</span>
                  <span className="font-semibold">{formatCurrency(order.totalAmount)}</span>
                </div>
                <div className="flex justify-between border-t border-outline-variant pt-2 text-sm">
                  <span className="font-bold text-slate-800">Tổng thanh toán:</span>
                  <span className="font-bold text-primary text-base">{formatCurrency(order.totalAmount)}</span>
                </div>
              </div>
            </div>
          </div>

          {/* Notes Card */}
          {order.note && (
            <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-3">
              <h3 className="text-sm font-semibold text-slate-800 flex items-center gap-2">
                <FileText size={18} className="text-slate-500" />
                Ghi chú giao dịch
              </h3>
              <p className="text-xs text-slate-600 bg-slate-50 p-3 rounded-lg border border-outline-variant leading-relaxed">
                {order.note}
              </p>
            </div>
          )}
        </div>

        {/* Right Column (Customer details, Status Manager) */}
        <div className="space-y-6">
          {/* Customer Details Card */}
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <h3 className="text-sm font-semibold text-slate-800 border-b border-outline-variant pb-2 flex items-center gap-2">
              <User size={18} className="text-slate-500" />
              Khách hàng & Vận chuyển
            </h3>

            <div className="space-y-3 text-xs">
              <div>
                <p className="text-slate-400 font-semibold mb-0.5">Tên khách hàng</p>
                <p className="font-bold text-slate-800 text-sm">{order.customer.name}</p>
              </div>

              <div>
                <p className="text-slate-400 font-semibold mb-0.5">Số điện thoại</p>
                <p className="font-semibold text-slate-800">{order.customer.phone}</p>
              </div>

              {order.customer.email && (
                <div>
                  <p className="text-slate-400 font-semibold mb-0.5">Địa chỉ email</p>
                  <p className="font-medium text-slate-700 break-all">{order.customer.email}</p>
                </div>
              )}

              <div>
                <p className="text-slate-400 font-semibold mb-0.5">Kênh mua hàng</p>
                <span className="inline-block bg-slate-100 text-slate-700 px-2 py-0.5 rounded font-medium mt-0.5">
                  {getChannelLabel(order.salesChannel)}
                </span>
              </div>

              <div className="border-t border-outline-variant pt-3 space-y-1">
                <p className="text-slate-400 font-semibold flex items-center gap-1 mb-1">
                  <MapPin size={14} className="text-slate-400" /> Địa chỉ giao nhận
                </p>
                <p className="text-slate-700 leading-relaxed font-medium bg-slate-50 p-2.5 rounded border border-outline-variant">
                  {order.shippingAddress}
                </p>
              </div>
            </div>
          </div>

          {/* Status Change Manager Card */}
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <h3 className="text-sm font-semibold text-slate-800 border-b border-outline-variant pb-2 flex items-center gap-2">
              <CheckCircle2 size={18} className="text-slate-500" />
              Cập nhật trạng thái
            </h3>

            {validTransitions.length === 0 ? (
              <div className="p-3 bg-slate-50 text-slate-400 text-xs font-semibold rounded-lg text-center border border-outline-variant">
                Đơn hàng đã ở trạng thái cuối ({getStatusLabel(order.status)})
              </div>
            ) : (
              <div className="space-y-3">
                <div>
                  <label className="block text-[11px] font-semibold text-slate-500 mb-1">
                    Chọn trạng thái tiếp theo
                  </label>
                  <select
                    value={statusInput}
                    onChange={(e) => setStatusInput(e.target.value as OrderStatus)}
                    className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm outline-none focus:border-primary text-slate-700"
                  >
                    <option value="">-- Chọn trạng thái --</option>
                    {validTransitions.map((statusOption) => (
                      <option key={statusOption} value={statusOption}>
                        ➜ {getStatusLabel(statusOption)}
                      </option>
                    ))}
                  </select>
                </div>

                <button
                  type="button"
                  onClick={handleUpdateStatus}
                  disabled={!statusInput || statusInput === order.status || updateStatusMutation.isPending}
                  className="w-full bg-primary hover:bg-primary-container text-white py-2 rounded-lg font-semibold text-xs shadow-sm flex items-center justify-center gap-1.5 transition-all disabled:opacity-40"
                >
                  {updateStatusMutation.isPending ? (
                    <Loader2 size={14} className="animate-spin" />
                  ) : (
                    <RefreshCw size={14} />
                  )}
                  Cập nhật trạng thái
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
