import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import axiosClient from '../api/axiosClient';
import type { PageResponse, CustomerResponse } from '../types';
import { 
  Search, 
  Plus, 
  Edit, 
  Trash2, 
  ChevronLeft, 
  ChevronRight, 
  X, 
  Loader2,
  RefreshCw,
  UserPlus
} from 'lucide-react';
import toast from 'react-hot-toast';

export const Customers: React.FC = () => {
  const queryClient = useQueryClient();

  // Search & Pagination state
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const size = 10;

  // Modal form states
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [address, setAddress] = useState('');

  // Fetch Customers list
  const { data: pageData, isLoading, isError, refetch } = useQuery<PageResponse<CustomerResponse>>({
    queryKey: ['customers', search, page],
    queryFn: async () => {
      const params: any = { page, size };
      if (search.trim()) params.search = search;
      
      const response = await axiosClient.get<PageResponse<CustomerResponse>>('/customers', { params });
      return response.data;
    }
  });

  // Mutation: Create or Update Customer
  const saveMutation = useMutation({
    mutationFn: async (customerData: any) => {
      if (editingId) {
        const response = await axiosClient.put<CustomerResponse>(`/customers/${editingId}`, customerData);
        return response.data;
      } else {
        const response = await axiosClient.post<CustomerResponse>('/customers', customerData);
        return response.data;
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['customers'] });
      toast.success(editingId ? 'Cập nhật thông tin khách hàng thành công!' : 'Thêm mới khách hàng thành công!');
      closeModal();
    },
    onError: (err: any) => {
      console.error(err);
      if (err.response && err.response.data && err.response.data.message) {
        toast.error(`Lỗi: ${err.response.data.message}`);
      } else {
        toast.error('Không thể lưu thông tin khách hàng.');
      }
    }
  });

  // Mutation: Delete Customer
  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      await axiosClient.delete(`/customers/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['customers'] });
      toast.success('Xóa thông tin khách hàng thành công.');
    },
    onError: () => {
      toast.error('Không thể xóa khách hàng này. Khách hàng có thể đang liên quan đến đơn hàng hiện có.');
    }
  });

  const openAddModal = () => {
    setEditingId(null);
    setName('');
    setPhone('');
    setEmail('');
    setAddress('');
    setIsModalOpen(true);
  };

  const openEditModal = (customer: CustomerResponse) => {
    setEditingId(customer.id);
    setName(customer.name);
    setPhone(customer.phone);
    setEmail(customer.email || '');
    setAddress(customer.address || '');
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setIsModalOpen(false);
    setEditingId(null);
    setName('');
    setPhone('');
    setEmail('');
    setAddress('');
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      toast.error('Vui lòng nhập tên khách hàng');
      return;
    }
    if (!phone.trim() || phone.length < 10 || phone.length > 11) {
      toast.error('Số điện thoại khách hàng phải từ 10-11 số');
      return;
    }

    const payload = {
      name,
      phone,
      email: email.trim() ? email : null,
      address: address.trim() ? address : null
    };

    saveMutation.mutate(payload);
  };

  const handleDelete = (id: string, name: string) => {
    if (window.confirm(`Bạn có chắc chắn muốn xóa khách hàng "${name}" không?`)) {
      deleteMutation.mutate(id);
    }
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearch(e.target.value);
    setPage(0); // Reset page on new search
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-headline-md text-slate-800">Quản lý khách hàng</h2>
          <p className="text-body-sm text-slate-500">Xem, thêm mới và chỉnh sửa hồ sơ khách hàng.</p>
        </div>
        <button
          onClick={openAddModal}
          className="bg-primary hover:bg-primary-container text-white px-4 py-2.5 rounded-lg text-sm font-semibold flex items-center gap-2 shadow-sm transition-all self-start sm:self-auto"
        >
          <Plus size={16} />
          Thêm khách hàng
        </button>
      </div>

      {/* Search Filter */}
      <div className="bg-surface-container-lowest border border-outline-variant p-4 rounded-lg shadow-sm">
        <div className="relative max-w-md">
          <Search size={16} className="absolute left-3 top-3 text-slate-400" />
          <input
            type="text"
            value={search}
            onChange={handleSearchChange}
            placeholder="Tìm theo tên hoặc số điện thoại khách hàng..."
            className="w-full bg-surface-container-low border border-transparent focus:border-primary-container pl-10 pr-4 py-2 rounded-lg text-sm outline-none transition-all placeholder:text-slate-400 focus:bg-white"
          />
        </div>
      </div>

      {/* Customers Table */}
      <div className="bg-surface-container-lowest border border-outline-variant rounded-lg shadow-sm overflow-hidden">
        {isLoading ? (
          <div className="py-20 flex flex-col items-center justify-center gap-2">
            <Loader2 size={28} className="animate-spin text-primary" />
            <p className="text-sm text-slate-400">Đang tải danh sách khách hàng...</p>
          </div>
        ) : isError ? (
          <div className="py-16 text-center">
            <p className="text-sm text-error font-medium">Lỗi khi tải danh sách khách hàng.</p>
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
                    <th className="py-3 px-4">Tên khách hàng</th>
                    <th className="py-3 px-4">Số điện thoại</th>
                    <th className="py-3 px-4">Email</th>
                    <th className="py-3 px-4">Địa chỉ giao hàng</th>
                    <th className="py-3 px-4 text-center">Số đơn đặt</th>
                    <th className="py-3 px-4 text-right">Thao tác</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline-variant text-slate-700">
                  {pageData?.content.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-12 text-center text-slate-400 text-sm">
                        Không tìm thấy khách hàng nào.
                      </td>
                    </tr>
                  ) : (
                    pageData?.content.map((customer, index) => {
                      const absoluteIndex = page * size + index + 1;
                      return (
                        <tr key={customer.id} className="hover:bg-slate-50 transition-colors">
                          <td className="py-3.5 px-4 font-medium text-slate-400">{absoluteIndex}</td>
                          <td className="py-3.5 px-4 font-semibold text-slate-800">{customer.name}</td>
                          <td className="py-3.5 px-4 font-mono font-medium text-slate-700">{customer.phone}</td>
                          <td className="py-3.5 px-4 text-slate-600 break-all">{customer.email || '-'}</td>
                          <td className="py-3.5 px-4 text-slate-600 max-w-xs truncate">{customer.address || '-'}</td>
                          <td className="py-3.5 px-4 text-center">
                            <span className="bg-slate-100 text-slate-700 font-semibold px-2.5 py-0.5 rounded-full">
                              {customer.ordersCount ?? 0}
                            </span>
                          </td>
                          <td className="py-3.5 px-4 text-right">
                            <div className="flex items-center gap-2 justify-end">
                              <button
                                onClick={() => openEditModal(customer)}
                                className="p-1.5 text-slate-400 hover:text-primary rounded hover:bg-slate-100 transition-colors"
                                title="Chỉnh sửa"
                              >
                                <Edit size={14} />
                              </button>
                              <button
                                onClick={() => handleDelete(customer.id, customer.name)}
                                className="p-1.5 text-slate-400 hover:text-error rounded hover:bg-slate-100 transition-colors"
                                title="Xóa"
                              >
                                <Trash2 size={14} />
                              </button>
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
                  trong tổng số <span className="font-semibold">{pageData.totalElements}</span> khách hàng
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

      {/* Customer Form Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 bg-slate-900/40 z-50 flex items-center justify-center p-4 backdrop-blur-sm">
          <div className="bg-white rounded-lg shadow-lg border border-outline-variant w-full max-w-md overflow-hidden animate-in zoom-in duration-200">
            {/* Modal Header */}
            <div className="px-5 py-4 bg-slate-50 border-b border-outline-variant flex items-center justify-between">
              <h3 className="text-sm font-semibold text-slate-800 flex items-center gap-1.5">
                <UserPlus size={16} className="text-primary" />
                {editingId ? 'Chỉnh sửa hồ sơ khách hàng' : 'Thêm mới khách hàng'}
              </h3>
              <button
                onClick={closeModal}
                className="p-1.5 text-slate-400 hover:text-slate-700 rounded-md hover:bg-slate-100 transition-colors"
              >
                <X size={16} />
              </button>
            </div>

            {/* Modal Body / Form */}
            <form onSubmit={handleSave} className="p-5 space-y-4">
              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Tên khách hàng <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Nhập tên khách hàng"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Số điện thoại <span className="text-error">*</span>
                </label>
                <input
                  type="tel"
                  required
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  placeholder="Nhập số điện thoại (10-11 số)"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Địa chỉ email
                </label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="khachhang@gmail.com"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Địa chỉ khách hàng
                </label>
                <input
                  type="text"
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  placeholder="Nhập địa chỉ nhà khách hàng"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800"
                />
              </div>

              {/* Modal Actions */}
              <div className="flex items-center justify-end gap-2 pt-3 border-t border-outline-variant">
                <button
                  type="button"
                  onClick={closeModal}
                  className="bg-white border border-outline text-slate-700 px-4 py-2 rounded-lg text-xs font-semibold hover:bg-slate-50 transition-colors"
                >
                  Đóng
                </button>
                <button
                  type="submit"
                  disabled={saveMutation.isPending}
                  className="bg-primary hover:bg-primary-container text-white px-4 py-2 rounded-lg text-xs font-semibold flex items-center gap-1 shadow-sm transition-all disabled:opacity-50"
                >
                  {saveMutation.isPending && <Loader2 size={12} className="animate-spin" />}
                  {editingId ? 'Cập nhật' : 'Thêm mới'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
