import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import axiosClient from '../api/axiosClient';
import type { ProductResponse, PageResponse, SalesChannel, OrderResponse } from '../types';
import { Plus, Trash2, ArrowLeft, Loader2 } from 'lucide-react';
import toast from 'react-hot-toast';

interface OrderItemRow {
  productId: string;
  productCode: string;
  productName: string;
  quantity: number;
  unitPrice: number;
}

export const CreateOrder: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  // Customer info state
  const [customerName, setCustomerName] = useState('');
  const [customerPhone, setCustomerPhone] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [customerAddress, setCustomerAddress] = useState('');
  const [shippingAddress, setShippingAddress] = useState('');
  const [syncShippingAddress, setSyncShippingAddress] = useState(true);

  // Order metadata state
  const [channel, setChannel] = useState<SalesChannel>('WEBSITE');
  const [note, setNote] = useState('');

  // Order items state
  const [items, setItems] = useState<OrderItemRow[]>([]);

  // Product list for autocomplete/selection (load first 100 products)
  const [productSearch] = useState('');
  const { data: productsData } = useQuery<PageResponse<ProductResponse>>({
    queryKey: ['products-list-select', productSearch],
    queryFn: async () => {
      const response = await axiosClient.get<PageResponse<ProductResponse>>('/products', {
        params: { page: 0, size: 50, search: productSearch }
      });
      return response.data;
    }
  });

  const products = productsData?.content || [];

  // Mutation: Create Order
  const createOrderMutation = useMutation({
    mutationFn: async (orderData: any) => {
      const response = await axiosClient.post<OrderResponse>('/orders', orderData);
      return response.data;
    },
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success(`Tạo đơn hàng ${data.orderCode} thành công!`);
      navigate('/orders');
    },
    onError: (err: any) => {
      console.error(err);
      if (err.response && err.response.data && err.response.data.message) {
        toast.error(`Lỗi: ${err.response.data.message}`);
      } else {
        toast.error('Không thể tạo đơn hàng. Vui lòng kiểm tra lại thông tin.');
      }
    }
  });

  const handleAddRow = () => {
    // Add an empty row
    setItems((prev) => [
      ...prev,
      { productId: '', productCode: '', productName: '', quantity: 1, unitPrice: 0 }
    ]);
  };

  const handleRemoveRow = (index: number) => {
    setItems((prev) => prev.filter((_, i) => i !== index));
  };

  const handleProductChange = (index: number, productId: string) => {
    const selectedProd = products.find((p) => p.id === productId);
    if (!selectedProd) return;

    setItems((prev) => {
      const updated = [...prev];
      updated[index] = {
        productId: selectedProd.id,
        productCode: selectedProd.code,
        productName: selectedProd.name,
        quantity: updated[index].quantity,
        unitPrice: selectedProd.price,
      };
      return updated;
    });
  };

  const handleQuantityChange = (index: number, quantity: number) => {
    if (quantity < 1) return;
    setItems((prev) => {
      const updated = [...prev];
      updated[index].quantity = quantity;
      return updated;
    });
  };

  const handleUnitPriceChange = (index: number, price: number) => {
    if (price < 0) return;
    setItems((prev) => {
      const updated = [...prev];
      updated[index].unitPrice = price;
      return updated;
    });
  };

  const totalAmount = items.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    // Validation
    if (!customerName.trim()) {
      toast.error('Vui lòng nhập tên khách hàng');
      return;
    }
    if (!customerPhone.trim() || customerPhone.length < 10 || customerPhone.length > 11) {
      toast.error('Số điện thoại khách hàng phải từ 10-11 số');
      return;
    }
    const finalShippingAddress = syncShippingAddress ? customerAddress : shippingAddress;
    if (!finalShippingAddress.trim()) {
      toast.error('Vui lòng nhập địa chỉ giao hàng');
      return;
    }
    if (items.length === 0) {
      toast.error('Vui lòng thêm ít nhất 1 sản phẩm vào đơn hàng');
      return;
    }
    if (items.some((item) => !item.productId)) {
      toast.error('Vui lòng chọn đầy đủ sản phẩm cho các dòng đã thêm');
      return;
    }

    const orderPayload = {
      customer: {
        name: customerName,
        phone: customerPhone,
        email: customerEmail.trim() ? customerEmail : null,
        address: customerAddress.trim() ? customerAddress : null,
      },
      items: items.map((item) => ({
        productId: item.productId,
        quantity: item.quantity,
      })),
      shippingAddress: finalShippingAddress,
      note: note.trim() ? note : null,
      salesChannel: channel,
    };

    createOrderMutation.mutate(orderPayload);
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3">
        <button
          onClick={() => navigate('/orders')}
          className="p-2 hover:bg-surface-container rounded-lg text-slate-600 transition-colors"
        >
          <ArrowLeft size={20} />
        </button>
        <div>
          <h2 className="text-headline-md text-slate-800">Tạo đơn hàng mới</h2>
          <p className="text-body-sm text-slate-500">Tạo thông tin khách hàng và thêm các sản phẩm mua hàng.</p>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Customer Information (Left 2 cols on LG) */}
        <div className="lg:col-span-2 space-y-6">
          {/* Customer Card */}
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <h3 className="text-sm font-semibold text-slate-800 border-b border-outline-variant pb-2">
              Thông tin khách hàng
            </h3>
            
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Tên khách hàng <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                  placeholder="Ví dụ: Nguyễn Văn A"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Số điện thoại <span className="text-error">*</span>
                </label>
                <input
                  type="tel"
                  required
                  value={customerPhone}
                  onChange={(e) => setCustomerPhone(e.target.value)}
                  placeholder="Ví dụ: 0912345678"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all"
                />
              </div>

              <div className="sm:col-span-2">
                <label className="block text-label-md text-slate-700 mb-1">
                  Địa chỉ email
                </label>
                <input
                  type="email"
                  value={customerEmail}
                  onChange={(e) => setCustomerEmail(e.target.value)}
                  placeholder="Ví dụ: khachhang@gmail.com"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all"
                />
              </div>

              <div className="sm:col-span-2">
                <label className="block text-label-md text-slate-700 mb-1">
                  Địa chỉ khách hàng <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required={syncShippingAddress}
                  value={customerAddress}
                  onChange={(e) => setCustomerAddress(e.target.value)}
                  placeholder="Nhập địa chỉ nhà khách hàng"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all"
                />
              </div>
            </div>
          </div>

          {/* Shipping Address Card */}
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <div className="flex items-center justify-between border-b border-outline-variant pb-2">
              <h3 className="text-sm font-semibold text-slate-800">
                Địa chỉ giao hàng (Shipping)
              </h3>
              <label className="flex items-center gap-1.5 text-xs text-slate-600 font-medium cursor-pointer">
                <input
                  type="checkbox"
                  checked={syncShippingAddress}
                  onChange={(e) => setSyncShippingAddress(e.target.checked)}
                  className="rounded border-slate-300 text-primary focus:ring-primary w-3.5 h-3.5"
                />
                Giống địa chỉ khách hàng
              </label>
            </div>

            {!syncShippingAddress && (
              <div className="animate-in fade-in duration-200">
                <label className="block text-label-md text-slate-700 mb-1">
                  Địa chỉ nhận hàng <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required={!syncShippingAddress}
                  value={shippingAddress}
                  onChange={(e) => setShippingAddress(e.target.value)}
                  placeholder="Nhập địa chỉ giao hàng cụ thể nếu khác địa chỉ trên"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all"
                />
              </div>
            )}
          </div>

          {/* Order Items Section */}
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <div className="flex items-center justify-between border-b border-outline-variant pb-2">
              <h3 className="text-sm font-semibold text-slate-800">
                Danh sách sản phẩm mua
              </h3>
              <button
                type="button"
                onClick={handleAddRow}
                className="text-xs text-primary hover:text-primary-container font-semibold flex items-center gap-1 border border-primary/20 px-2.5 py-1 rounded hover:bg-primary/5 transition-all"
              >
                <Plus size={14} /> Thêm sản phẩm
              </button>
            </div>

            {items.length === 0 ? (
              <div className="py-12 text-center text-slate-400 text-xs border border-dashed border-outline-variant rounded-lg">
                Chưa có sản phẩm nào được chọn. Nhấp "Thêm sản phẩm" để bắt đầu.
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-outline-variant text-slate-500 uppercase tracking-wider font-semibold">
                      <th className="pb-2 pr-2">Sản phẩm</th>
                      <th className="pb-2 pr-2 w-28">Đơn giá</th>
                      <th className="pb-2 pr-2 w-24">Số lượng</th>
                      <th className="pb-2 pr-2 w-28">Thành tiền</th>
                      <th className="pb-2 w-10 text-center">Xóa</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-outline-variant text-slate-700">
                    {items.map((row, idx) => (
                      <tr key={idx} className="hover:bg-slate-50/50">
                        <td className="py-3 pr-2">
                          <select
                            value={row.productId}
                            onChange={(e) => handleProductChange(idx, e.target.value)}
                            className="w-full bg-white border border-outline rounded-lg px-2 py-1.5 text-xs outline-none focus:border-primary"
                          >
                            <option value="">-- Chọn sản phẩm --</option>
                            {products.map((p) => (
                              <option key={p.id} value={p.id} disabled={p.stockQuantity <= 0}>
                                {p.name} ({p.code}) - Tồn: {p.stockQuantity}
                              </option>
                            ))}
                          </select>
                        </td>
                        <td className="py-3 pr-2">
                          <input
                            type="number"
                            value={row.unitPrice}
                            onChange={(e) => handleUnitPriceChange(idx, parseFloat(e.target.value) || 0)}
                            className="w-full bg-white border border-outline rounded-lg px-2 py-1.5 text-xs outline-none focus:border-primary font-semibold"
                          />
                        </td>
                        <td className="py-3 pr-2">
                          <input
                            type="number"
                            min="1"
                            value={row.quantity}
                            onChange={(e) => handleQuantityChange(idx, parseInt(e.target.value) || 1)}
                            className="w-full bg-white border border-outline rounded-lg px-2 py-1.5 text-xs outline-none focus:border-primary text-center font-semibold"
                          />
                        </td>
                        <td className="py-3 pr-2 font-bold text-slate-800">
                          {formatCurrency(row.quantity * row.unitPrice)}
                        </td>
                        <td className="py-3 text-center">
                          <button
                            type="button"
                            onClick={() => handleRemoveRow(idx)}
                            className="p-1 text-slate-400 hover:text-error rounded hover:bg-slate-100 transition-colors"
                          >
                            <Trash2 size={16} />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>

        {/* Order Summary & Settings (Right 1 col on LG) */}
        <div className="space-y-6">
          <div className="bg-surface-container-lowest border border-outline-variant p-5 rounded-lg shadow-sm space-y-4">
            <h3 className="text-sm font-semibold text-slate-800 border-b border-outline-variant pb-2">
              Thông tin đơn hàng
            </h3>

            {/* Sales Channel */}
            <div>
              <label className="block text-label-md text-slate-700 mb-1">
                Kênh bán hàng <span className="text-error">*</span>
              </label>
              <select
                value={channel}
                onChange={(e) => setChannel(e.target.value as SalesChannel)}
                className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm outline-none focus:border-primary text-slate-700"
              >
                <option value="WEBSITE">Website</option>
                <option value="SHOPEE">Shopee</option>
                <option value="FACEBOOK">Facebook</option>
                <option value="OTHER">Khác</option>
              </select>
            </div>

            {/* Note */}
            <div>
              <label className="block text-label-md text-slate-700 mb-1">
                Ghi chú đơn hàng
              </label>
              <textarea
                value={note}
                onChange={(e) => setNote(e.target.value)}
                placeholder="Ghi chú về thời gian giao hàng, yêu cầu đặc biệt..."
                rows={4}
                className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm outline-none focus:border-primary text-slate-700 placeholder:text-slate-400"
              />
            </div>

            {/* Total Amount Panel */}
            <div className="bg-slate-50 p-4 rounded-lg border border-outline-variant space-y-2">
              <div className="flex justify-between text-xs text-slate-500">
                <span>Số lượng sản phẩm:</span>
                <span className="font-semibold">{items.reduce((sum, item) => sum + item.quantity, 0)} sản phẩm</span>
              </div>
              <div className="flex justify-between text-sm border-t border-outline-variant pt-2">
                <span className="font-semibold text-slate-700">Tổng thanh toán:</span>
                <span className="font-bold text-primary text-base">{formatCurrency(totalAmount)}</span>
              </div>
            </div>

            {/* Actions Panel */}
            <div className="space-y-2 pt-2">
              <button
                type="submit"
                disabled={createOrderMutation.isPending}
                className="w-full bg-primary hover:bg-primary-container text-white py-2.5 rounded-lg font-semibold text-sm shadow-sm flex items-center justify-center gap-2 transition-all disabled:opacity-50"
              >
                {createOrderMutation.isPending ? (
                  <>
                    <Loader2 size={16} className="animate-spin" />
                    Đang tạo đơn hàng...
                  </>
                ) : (
                  'Xác nhận tạo đơn'
                )}
              </button>

              <button
                type="button"
                onClick={() => navigate('/orders')}
                className="w-full bg-white border border-outline text-slate-700 py-2.5 rounded-lg font-semibold text-sm hover:bg-slate-50 transition-all text-center block"
              >
                Hủy bỏ
              </button>
            </div>
          </div>
        </div>
      </form>
    </div>
  );
};
