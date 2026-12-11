// src/pages/employee/ProfilePage.jsx
import React from "react";
import { useAuth } from "../../context/AuthContext";
import { useNavigate } from "react-router-dom";
import { formatCurrency } from "../../utils/formatters";
import {
  User,
  Phone,
  DollarSign,
  Shield,
  LogOut,
  MapPin,
  Coffee,
  CheckCircle,
} from "lucide-react";

export const ProfilePage = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <div className="space-y-4">
      {/* Thẻ thông tin cá nhân */}
      <div className="bg-white rounded-3xl p-5 border border-slate-200/80 shadow-sm text-center relative overflow-hidden">
        {/* Avatar 1 ký tự tên */}
        <div className="w-20 h-20 rounded-full mx-auto bg-gradient-to-tr from-emerald-600 to-teal-500 text-white font-black text-3xl flex items-center justify-center shadow-md relative">
          {user?.fullName
            ? user.fullName
                .trim()
                .split(" ")
                .slice(-1)[0]
                ?.charAt(0)
                ?.toUpperCase()
            : "U"}
          <div className="absolute bottom-0 right-0 w-5 h-5 rounded-full bg-emerald-500 border-2 border-white flex items-center justify-center text-white">
            <CheckCircle className="w-3 h-3" />
          </div>
        </div>

        <h3 className="text-base font-bold text-slate-800 mt-3">
          {user?.fullName}
        </h3>
        <p className="text-xs text-slate-500 flex items-center justify-center gap-1 mt-0.5">
          <Phone className="w-3 h-3 text-slate-400" />
          {user?.phoneNumber}
        </p>

        <div className="mt-3 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-emerald-50 border border-emerald-100 text-xs font-bold text-emerald-700">
          <Shield className="w-3.5 h-3.5" />
          {user?.role === "ADMIN"
            ? "Quản Trị Viên"
            : "Nhân viên"}
        </div>
      </div>

      {/* Thông tin lương & chế độ */}
      <div className="bg-white rounded-2xl p-4 border border-slate-200 shadow-xs space-y-3 text-xs">
        <h4 className="font-bold text-slate-800 uppercase tracking-wider text-[11px]">
          Thông tin làm việc
        </h4>

        <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
          <div className="flex items-center gap-2 text-slate-600">
            <DollarSign className="w-4 h-4 text-emerald-600" />
            <span>Mức lương theo giờ:</span>
          </div>
          <span className="font-bold text-slate-900 text-sm">
            {formatCurrency(user?.hourlyRate || 25000)}/giờ
          </span>
        </div>

        <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
          <div className="flex items-center gap-2 text-slate-600">
            <Coffee className="w-4 h-4 text-amber-600" />
            <span>Chi nhánh quán:</span>
          </div>
          <span className="font-semibold text-slate-700">
            Tiệm Trà & Cafe Phố
          </span>
        </div>

        <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
          <div className="flex items-center gap-2 text-slate-600">
            <MapPin className="w-4 h-4 text-sky-600" />
            <span>Địa điểm đặt mã QR:</span>
          </div>
          <span className="font-semibold text-slate-700 truncate max-w-[170px]">
            Tại quán
          </span>
        </div>
      </div>

      {/* Nút đăng xuất */}
      <button
        onClick={handleLogout}
        className="w-full py-3.5 px-4 rounded-2xl bg-rose-50 hover:bg-rose-100 text-rose-600 font-bold text-xs flex items-center justify-center gap-2 border border-rose-100 transition-colors cursor-pointer"
      >
        <LogOut className="w-4 h-4" />
        <span>Đăng xuất khỏi phiên làm việc</span>
      </button>
    </div>
  );
};

export default ProfilePage;
