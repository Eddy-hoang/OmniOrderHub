import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import axiosClient from '../api/axiosClient';
import type { PageResponse, ProductResponse } from '../types';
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
  AlertTriangle,
  PackagePlus
} from 'lucide-react';
import toast from 'react-hot-toast';

export const Products: React.FC = () => {
  const queryClient = useQueryClient();

  // Search & Pagination state
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const size = 10;

  // Modal form states
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [name, setName] = useState('');
  const [code, setCode] = useState('');
  const [price, setPrice] = useState<number | ''>('');
  const [stockQuantity, setStockQuantity] = useState<number | ''>('');

  // Fetch Products list
  const { data: pageData, isLoading, isError, refetch } = useQuery<PageResponse<ProductResponse>>({
    queryKey: ['products', search, page],
    queryFn: async () => {
      const params: any = { page, size };
      if (search.trim()) params.search = search;
      
      const response = await axiosClient.get<PageResponse<ProductResponse>>('/products', { params });
      return response.data;
    }
  });

  // Mutation: Create or Update Product
  const saveMutation = useMutation({
    mutationFn: async (productData: any) => {
      if (editingId) {
        const response = await axiosClient.put<ProductResponse>(`/products/${editingId}`, productData);
        return response.data;
      } else {
        const response = await axiosClient.post<ProductResponse>('/products', productData);
        return response.data;
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success(editingId ? 'Cập nhật sản phẩm thành công!' : 'Thêm mới sản phẩm thành công!');
      closeModal();
    },
    onError: (err: any) => {
      console.error(err);
      if (err.response && err.response.data && err.response.data.message) {
        toast.error(`Lỗi: ${err.response.data.message}`);
      } else {
        toast.error('Không thể lưu thông tin sản phẩm.');
      }
    }
  });

  // Mutation: Delete Product
  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      await axiosClient.delete(`/products/${id}`);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      toast.success('Xóa sản phẩm thành công.');
    },
    onError: () => {
      toast.error('Không thể xóa sản phẩm này. Sản phẩm có thể đang có trong đơn hàng.');
    }
  });

  const openAddModal = () => {
    setEditingId(null);
    setName('');
    setCode('');
    setPrice('');
    setStockQuantity('');
    setIsModalOpen(true);
  };

  const openEditModal = (product: ProductResponse) => {
    setEditingId(product.id);
    setName(product.name);
    setCode(product.code);
    setPrice(product.price);
    setStockQuantity(product.stockQuantity);
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setIsModalOpen(false);
    setEditingId(null);
    setName('');
    setCode('');
    setPrice('');
    setStockQuantity('');
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      toast.error('Vui lòng nhập tên sản phẩm');
      return;
    }
    if (!code.trim()) {
      toast.error('Vui lòng nhập mã sản phẩm');
      return;
    }
    if (price === '' || price < 0) {
      toast.error('Giá bán phải lớn hơn hoặc bằng 0');
      return;
    }
    if (stockQuantity === '' || stockQuantity < 0) {
      toast.error('Số lượng tồn kho phải lớn hơn hoặc bằng 0');
      return;
    }

    const payload = {
      name,
      code: code.trim().toUpperCase(),
      price: Number(price),
      stockQuantity: Number(stockQuantity)
    };

    saveMutation.mutate(payload);
  };

  const handleDelete = (id: string, name: string) => {
    if (window.confirm(`Bạn có chắc chắn muốn xóa sản phẩm "${name}" không?`)) {
      deleteMutation.mutate(id);
    }
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearch(e.target.value);
    setPage(0); // Reset page on new search
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-headline-md text-slate-800">Quản lý sản phẩm</h2>
          <p className="text-body-sm text-slate-500">Xem danh mục hàng hóa, số lượng tồn kho và cập nhật giá bán.</p>
        </div>
        <button
          onClick={openAddModal}
          className="bg-primary hover:bg-primary-container text-white px-4 py-2.5 rounded-lg text-sm font-semibold flex items-center gap-2 shadow-sm transition-all self-start sm:self-auto"
        >
          <Plus size={16} />
          Thêm sản phẩm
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
            placeholder="Tìm theo tên hoặc mã sản phẩm..."
            className="w-full bg-surface-container-low border border-transparent focus:border-primary-container pl-10 pr-4 py-2 rounded-lg text-sm outline-none transition-all placeholder:text-slate-400 focus:bg-white"
          />
        </div>
      </div>

      {/* Products Table */}
      <div className="bg-surface-container-lowest border border-outline-variant rounded-lg shadow-sm overflow-hidden">
        {isLoading ? (
          <div className="py-20 flex flex-col items-center justify-center gap-2">
            <Loader2 size={28} className="animate-spin text-primary" />
            <p className="text-sm text-slate-400">Đang tải danh sách sản phẩm...</p>
          </div>
        ) : isError ? (
          <div className="py-16 text-center">
            <p className="text-sm text-error font-medium">Lỗi khi tải danh sách sản phẩm.</p>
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
                    <th className="py-3 px-4 w-32">Mã sản phẩm</th>
                    <th className="py-3 px-4">Tên sản phẩm</th>
                    <th className="py-3 px-4">Giá bán</th>
                    <th className="py-3 px-4 w-36">Tồn kho</th>
                    <th className="py-3 px-4 text-right">Thao tác</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline-variant text-slate-700">
                  {pageData?.content.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="py-12 text-center text-slate-400 text-sm">
                        Không tìm thấy sản phẩm nào.
                      </td>
                    </tr>
                  ) : (
                    pageData?.content.map((product, index) => {
                      const absoluteIndex = page * size + index + 1;
                      const isLowStock = product.stockQuantity < 10;
                      return (
                        <tr 
                          key={product.id} 
                          className={`hover:bg-slate-50 transition-colors ${
                            isLowStock ? 'bg-error-container/20 hover:bg-error-container/30' : ''
                          }`}
                        >
                          <td className="py-3.5 px-4 font-medium text-slate-400">{absoluteIndex}</td>
                          <td className="py-3.5 px-4 font-mono font-semibold text-slate-700 text-mono-label">
                            {product.code}
                          </td>
                          <td className="py-3.5 px-4 font-semibold text-slate-800">{product.name}</td>
                          <td className="py-3.5 px-4 font-bold text-slate-800">{formatCurrency(product.price)}</td>
                          <td className="py-3.5 px-4">
                            <div className="flex items-center gap-1.5">
                              {isLowStock ? (
                                <>
                                  <span className="text-xs font-bold text-error bg-white px-2 py-0.5 rounded border border-error/20 flex items-center gap-1">
                                    <AlertTriangle size={12} className="text-error" />
                                    Tồn thấp: {product.stockQuantity}
                                  </span>
                                </>
                              ) : (
                                <span className="font-semibold text-slate-800 bg-slate-100 px-2 py-0.5 rounded">
                                  Tồn: {product.stockQuantity}
                                </span>
                              )}
                            </div>
                          </td>
                          <td className="py-3.5 px-4 text-right">
                            <div className="flex items-center gap-2 justify-end">
                              <button
                                onClick={() => openEditModal(product)}
                                className="p-1.5 text-slate-400 hover:text-primary rounded hover:bg-slate-100 transition-colors"
                                title="Chỉnh sửa"
                              >
                                <Edit size={14} />
                              </button>
                              <button
                                onClick={() => handleDelete(product.id, product.name)}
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
                  trong tổng số <span className="font-semibold">{pageData.totalElements}</span> sản phẩm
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

      {/* Product Form Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 bg-slate-900/40 z-50 flex items-center justify-center p-4 backdrop-blur-sm">
          <div className="bg-white rounded-lg shadow-lg border border-outline-variant w-full max-w-md overflow-hidden animate-in zoom-in duration-200">
            {/* Modal Header */}
            <div className="px-5 py-4 bg-slate-50 border-b border-outline-variant flex items-center justify-between">
              <h3 className="text-sm font-semibold text-slate-800 flex items-center gap-1.5">
                <PackagePlus size={16} className="text-primary" />
                {editingId ? 'Chỉnh sửa sản phẩm' : 'Thêm sản phẩm mới'}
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
                  Mã sản phẩm (SKU) <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={code}
                  onChange={(e) => setCode(e.target.value)}
                  placeholder="Ví dụ: ESS-LEM-10"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800 font-mono"
                  disabled={!!editingId} // Usually SKU codes shouldn't change
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Tên sản phẩm <span className="text-error">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Ví dụ: Tinh dầu chanh sả 10ml"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Giá bán (VNĐ) <span className="text-error">*</span>
                </label>
                <input
                  type="number"
                  required
                  value={price}
                  onChange={(e) => setPrice(e.target.value === '' ? '' : parseFloat(e.target.value))}
                  placeholder="Nhập giá bán"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800 font-semibold"
                />
              </div>

              <div>
                <label className="block text-label-md text-slate-700 mb-1">
                  Số lượng tồn kho <span className="text-error">*</span>
                </label>
                <input
                  type="number"
                  required
                  value={stockQuantity}
                  onChange={(e) => setStockQuantity(e.target.value === '' ? '' : parseInt(e.target.value))}
                  placeholder="Nhập số lượng trong kho"
                  className="w-full bg-white border border-outline rounded-lg px-3 py-2 text-sm focus:border-primary outline-none transition-all text-slate-800 font-semibold"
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
