import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, ShoppingCart, Users, Package, X } from 'lucide-react';

interface SidebarProps {
  isOpen: boolean;
  onClose: () => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ isOpen, onClose }) => {
  const navItems = [
    { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
    { name: 'Đơn hàng', path: '/orders', icon: ShoppingCart },
    { name: 'Khách hàng', path: '/customers', icon: Users },
    { name: 'Sản phẩm', path: '/products', icon: Package },
  ];

  return (
    <>
      {/* Mobile Backdrop Overlay */}
      {isOpen && (
        <div
          onClick={onClose}
          className="fixed inset-0 bg-slate-900/40 z-40 md:hidden backdrop-blur-sm transition-opacity"
        />
      )}

      <aside
        className={`fixed top-0 bottom-0 left-0 z-40 w-[260px] bg-surface-container-lowest border-r border-outline-variant flex flex-col transition-transform duration-300 md:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="h-16 px-4 flex items-center justify-between border-b border-outline-variant md:hidden">
          <div className="flex items-center gap-2">
            <span className="w-8 h-8 rounded-lg bg-primary flex items-center justify-center text-white font-bold text-lg">
              V
            </span>
            <span className="font-bold text-lg text-primary tracking-wide">
              VUA TINH DẦU <span className="text-secondary">OMS</span>
            </span>
          </div>
          <button
            onClick={onClose}
            className="p-2 hover:bg-surface-container rounded-lg text-slate-500"
            aria-label="Close menu"
          >
            <X size={20} />
          </button>
        </div>

        {/* Brand identity for desktop */}
        <div className="h-16 px-6 items-center border-b border-outline-variant hidden md:flex">
          <div className="flex items-center gap-2">
            <span className="w-8 h-8 rounded-lg bg-primary flex items-center justify-center text-white font-bold text-lg">
              V
            </span>
            <span className="font-bold text-lg text-primary tracking-wide">
              VUA TINH DẦU <span className="text-secondary">OMS</span>
            </span>
          </div>
        </div>

        <nav className="flex-1 px-3 py-4 space-y-1">
          {navItems.map((item) => (
            <NavLink
              key={item.name}
              to={item.path}
              onClick={() => {
                if (window.innerWidth < 768) {
                  onClose();
                }
              }}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${
                  isActive
                    ? 'bg-primary-fixed text-primary shadow-sm'
                    : 'text-slate-600 hover:bg-surface-container hover:text-slate-900'
                }`
              }
            >
              <item.icon size={20} />
              {item.name}
            </NavLink>
          ))}
        </nav>

        <div className="p-4 border-t border-outline-variant bg-surface-container-low text-center">
          <p className="text-[11px] text-slate-500">Hệ thống quản lý nội bộ</p>
          <p className="text-[10px] text-slate-400 mt-0.5">© 2026 Vua Tinh Dầu Enterprise</p>
        </div>
      </aside>
    </>
  );
};
