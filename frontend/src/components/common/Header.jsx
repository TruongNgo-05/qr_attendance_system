// src/components/common/Header.jsx
import React from "react";
import { useAuth } from "../../context/AuthContext";
import NotificationBell from "./NotificationBell";
import { Menu, LogOut, Coffee } from "lucide-react";
import { useNavigate } from "react-router-dom";

export const Header = ({ title = "Quán Nước & Cafe", onMenuClick = null }) => {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <header className="bg-white border-b border-slate-200/80 sticky top-0 z-30 px-3 sm:px-6 py-2.5 sm:py-3 shadow-xs">
      <div className="flex items-center justify-between max-w-7xl mx-auto gap-2">
        {/* Left: Mobile Drawer Trigger + Brand Title */}
        <div className="flex items-center gap-2 sm:gap-3 min-w-0">
          {onMenuClick && (
            <button
              onClick={onMenuClick}
              className="lg:hidden p-2 rounded-xl text-slate-600 hover:text-slate-900 hover:bg-slate-100 transition-colors"
              title="Mở menu quản trị"
            >
              <Menu className="w-5 h-5" />
            </button>
          )}

          <div className="w-8 h-8 sm:w-10 sm:h-10 rounded-2xl bg-gradient-to-tr from-emerald-600 to-teal-500 flex items-center justify-center text-white font-bold text-sm sm:text-lg shadow-sm shadow-emerald-200 shrink-0">
            <Coffee className="w-4 h-4 sm:w-5 sm:h-5 text-white" />
          </div>

          <div className="truncate">
            <h1 className="text-xs sm:text-base font-bold text-slate-900 leading-tight truncate">
              {title}
            </h1>
            <p className="text-[10px] sm:text-xs text-slate-500 hidden sm:flex items-center gap-1 mt-0.5">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
              {isAdmin
                ? "Quản Trị Viên (Admin)"
                : "Nhân Viên Quán (Zalo Mini App)"}
            </p>
          </div>
        </div>

        {/* Right: Quick Demo Switcher + Notification + Logout */}
        <div className="flex items-center gap-1.5 sm:gap-3 shrink-0">
          <NotificationBell />

          <button
            onClick={() => {
              logout();
              navigate("/login");
            }}
            title="Đăng xuất"
            className="p-1.5 sm:p-2 rounded-xl text-slate-500 hover:text-rose-600 hover:bg-rose-50 transition-colors"
          >
            <LogOut className="w-4 h-4" />
          </button>
        </div>
      </div>
    </header>
  );
};

export default Header;
