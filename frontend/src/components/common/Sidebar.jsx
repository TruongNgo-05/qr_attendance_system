// src/components/common/Sidebar.jsx
import React from "react";
import { NavLink } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  Clock,
  CalendarDays,
  CheckCircle,
  GitPullRequest,
  BarChart3,
  QrCode,
  ShieldAlert,
  Settings,
  Coffee,
  Smartphone,
  X,
} from "lucide-react";

const ADMIN_LINKS = [
  {
    to: "/admin/dashboard",
    label: "Tổng quan (Dashboard)",
    icon: LayoutDashboard,
  },
  { to: "/admin/employees", label: "Quản lý nhân viên", icon: Users },
  { to: "/admin/shifts", label: "Cấu hình ca làm", icon: Clock },
  {
    to: "/admin/schedules",
    label: "Phân công ca theo tuần",
    icon: CalendarDays,
  },
  { to: "/admin/attendance", label: "Giám sát chấm công", icon: CheckCircle },
  { to: "/admin/approvals", label: "Đơn nghỉ", icon: GitPullRequest },
  { to: "/admin/payroll", label: "Bảng công & tiền lương", icon: BarChart3 },
  { to: "/admin/reports", label: "Báo cáo & Thống kê", icon: BarChart3 },
  { to: "/admin/qr-code", label: "Mã QR chấm công", icon: QrCode },
  { to: "/admin/settings", label: "Cài đặt quán", icon: Settings },
];

export const Sidebar = ({ isOpen = false, onClose = () => {} }) => {
  const content = (
    <div className="w-64 bg-slate-900 text-slate-300 h-full flex flex-col shrink-0 border-r border-slate-800 shadow-xl lg:shadow-none">
      {/* Brand Header */}
      <div className="p-4 sm:p-5 border-b border-slate-800 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-emerald-500 to-teal-400 flex items-center justify-center text-slate-900 font-extrabold shadow-md">
            <Coffee className="w-5 h-5 text-slate-950" />
          </div>
          <div>
            <h2 className="text-sm font-bold text-white tracking-wide">
              Quán Nước POS
            </h2>
            <span className="text-[10px] text-emerald-400 font-semibold uppercase tracking-wider block">
              Quản Trị Viên
            </span>
          </div>
        </div>
        {/* Close Button on Mobile/Tablet */}
        <button
          onClick={onClose}
          className="lg:hidden text-slate-400 hover:text-white p-1 rounded-lg"
          title="Đóng menu"
        >
          <X className="w-5 h-5" />
        </button>
      </div>

      {/* Navigation Menu */}
      <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
        <div className="px-3 py-1.5 text-[10px] font-bold uppercase tracking-wider text-slate-500">
          Chức năng Admin
        </div>
        {ADMIN_LINKS.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              onClick={onClose}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold transition-all ${
                  isActive
                    ? "bg-emerald-600 text-white shadow-sm font-bold"
                    : "text-slate-400 hover:text-white hover:bg-slate-800/60"
                }`
              }
            >
              <Icon className="w-4 h-4 shrink-0" />
              <span>{link.label}</span>
            </NavLink>
          );
        })}
      </nav>

      {/* Quick link to Zalo Mini App view */}
      <div className="p-3 border-t border-slate-800">
        <NavLink
          to="/admin/qr-code"
          onClick={onClose}
          className="flex items-center justify-between p-2.5 rounded-xl bg-slate-800/80 hover:bg-slate-800 border border-slate-700/60 text-emerald-400 text-xs font-semibold transition-colors"
        >
          <div className="flex items-center gap-2">
            <Smartphone className="w-4 h-4" />
            <span>Mở QR tại quán</span>
          </div>
          <span className="text-[10px] bg-emerald-950 text-emerald-300 px-1.5 py-0.5 rounded border border-emerald-800">
            QR
          </span>
        </NavLink>
      </div>
    </div>
  );

  return (
    <>
      {/* Permanent Sidebar for Desktop (lg: 1024px+) */}
      <aside className="hidden lg:flex min-h-screen shrink-0 sticky top-0 h-screen">
        {content}
      </aside>

      {/* Slide-out Drawer for Mobile & Tablet (< lg) */}
      {isOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          {/* Backdrop */}
          <div
            className="fixed inset-0 bg-black/60 backdrop-blur-xs transition-opacity animate-in fade-in"
            onClick={onClose}
          />
          {/* Drawer */}
          <div className="relative z-10 animate-in slide-in-from-left duration-200 h-full">
            {content}
          </div>
        </div>
      )}
    </>
  );
};

export default Sidebar;
