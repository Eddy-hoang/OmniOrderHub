import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import axiosClient from '../api/axiosClient';
import type { LoginResponse } from '../types';
import toast from 'react-hot-toast';
import { Lock, User as UserIcon, Loader2 } from 'lucide-react';

export const Login: React.FC = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!username.trim() || !password.trim()) {
      setErrorMsg('Vui lòng điền đầy đủ tên đăng nhập và mật khẩu.');
      return;
    }

    setIsLoading(true);
    setErrorMsg('');

    try {
      const response = await axiosClient.post<LoginResponse>('/auth/login', {
        username,
        password,
      });

      login(response.data);
      toast.success(`Chào mừng trở lại, ${response.data.fullName}!`);
      navigate('/dashboard');
    } catch (err: any) {
      console.error(err);
      if (err.response && err.response.data && err.response.data.message) {
        setErrorMsg(err.response.data.message);
      } else if (err.response && err.response.status === 401) {
        setErrorMsg('Tên đăng nhập hoặc mật khẩu không chính xác.');
      } else {
        setErrorMsg('Không thể kết nối đến máy chủ. Vui lòng thử lại sau.');
      }
      toast.error('Đăng nhập thất bại.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-surface-container-lowest p-8 rounded-lg shadow-md border border-outline-variant">
        <div className="text-center mb-8">
          <div className="w-12 h-12 rounded-xl bg-primary flex items-center justify-center text-white font-bold text-2xl mx-auto mb-3 shadow-md">
            V
          </div>
          <h1 className="text-display-lg text-primary tracking-wide">
            VUA TINH DẦU <span className="text-secondary font-bold">OMS</span>
          </h1>
          <p className="text-sm text-slate-500 mt-2 font-medium">Hệ Thống Quản Lý Đơn Hàng Doanh Nghiệp</p>
        </div>

        {errorMsg && (
          <div className="mb-6 p-3 bg-error-container text-error rounded-lg text-xs font-semibold flex items-center gap-2 border border-error/20">
            <span>⚠️</span>
            <span>{errorMsg}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          <div>
            <label className="block text-label-md text-slate-700 mb-1.5" htmlFor="username">
              Tên đăng nhập
            </label>
            <div className="relative">
              <UserIcon size={18} className="absolute left-3 top-2.5 text-slate-400" />
              <input
                id="username"
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Nhập tên đăng nhập"
                className="w-full bg-white border border-outline rounded-lg pl-10 pr-4 py-2 text-sm focus:border-primary focus:ring-1 focus:ring-primary outline-none transition-all"
                disabled={isLoading}
              />
            </div>
          </div>

          <div>
            <label className="block text-label-md text-slate-700 mb-1.5" htmlFor="password">
              Mật khẩu
            </label>
            <div className="relative">
              <Lock size={18} className="absolute left-3 top-2.5 text-slate-400" />
              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Nhập mật khẩu"
                className="w-full bg-white border border-outline rounded-lg pl-10 pr-4 py-2 text-sm focus:border-primary focus:ring-1 focus:ring-primary outline-none transition-all"
                disabled={isLoading}
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={isLoading}
            className="w-full bg-primary hover:bg-primary-container text-white py-2.5 rounded-lg font-semibold text-sm shadow-sm flex items-center justify-center gap-2 transition-all disabled:opacity-50 disabled:cursor-not-allowed mt-8"
          >
            {isLoading ? (
              <>
                <Loader2 size={16} className="animate-spin" />
                Đang xác thực...
              </>
            ) : (
              'Đăng nhập'
            )}
          </button>
        </form>

        <div className="text-center mt-8 pt-6 border-t border-outline-variant">
          <p className="text-[11px] text-slate-400">Vua Tinh Dau OMS v1.0.0 — Bản quyền thuộc về Vua Tinh Dầu</p>
        </div>
      </div>
    </div>
  );
};
