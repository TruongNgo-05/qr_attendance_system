import React from "react";
import { Outlet, NavLink, Link, useNavigate } from "react-router-dom";
import { ScanLine, ArrowRightLeft, CalendarPlus, History, UserRound, Coffee, Shield } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import NotificationBell from "../components/common/NotificationBell";

const NAV_ITEMS = [
  { to: "/employee/register", label: "Đăng ký tuần", icon: CalendarPlus },
  { to: "/employee/requests", label: "Đổi / Làm thay", icon: ArrowRightLeft },
  { qr: true },
  { to: "/employee/history", label: "Lịch sử", icon: History },
  { to: "/employee/profile", label: "Cá nhân", icon: UserRound },
];

export default function EmployeeLayout() {
  const { user, isAdmin } = useAuth();
  const navigate = useNavigate();
  return (
    <div className="min-h-dvh bg-stone-100 sm:py-5">
      <div className="mx-auto w-full max-w-md min-h-dvh sm:min-h-[calc(100dvh-2.5rem)] bg-stone-50 sm:rounded-3xl sm:border sm:border-stone-200 sm:shadow-xl">
        <header className="sticky top-0 z-30 rounded-b-3xl sm:rounded-t-3xl bg-gradient-to-br from-emerald-800 to-teal-600 px-5 pt-5 pb-5 text-white shadow-sm">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <span className="grid h-10 w-10 place-items-center rounded-2xl bg-white/15"><Coffee size={22} /></span>
              <div><h1 className="text-sm font-bold">Tiệm Trà &amp; Cafe Phố</h1><p className="text-xs text-emerald-100">Chấm công nhân viên</p></div>
            </div>
            <div className="flex items-center gap-2"><NotificationBell />{isAdmin && <Link to="/admin/dashboard" aria-label="Về trang Admin" className="rounded-xl bg-white/15 p-2"><Shield size={18} /></Link>}</div>
          </div>
          <p className="mt-4 text-sm text-emerald-50">Xin chào, <strong className="text-white">{user?.fullName}</strong></p>
        </header>
        <main className="p-4 pb-[calc(6rem+env(safe-area-inset-bottom))]"><Outlet /></main>
        <nav aria-label="Điều hướng nhân viên" className="fixed bottom-0 left-0 right-0 z-30 mx-auto flex max-w-md justify-around border-t border-stone-200 bg-white/95 px-3 pt-2 pb-[calc(0.5rem+env(safe-area-inset-bottom))] backdrop-blur-md sm:rounded-t-2xl shadow-lg">
          {NAV_ITEMS.map((item, index) => item.qr ? <button key="qr" onClick={() => navigate("/employee/attendance", { state: { scanRequest: Date.now() } })} aria-label="Quét QR chấm công" className="relative flex min-w-0 flex-1 flex-col items-center gap-1 text-[10px] font-bold text-emerald-800"><span className="-mt-7 grid h-16 w-16 place-items-center rounded-2xl border-4 border-white bg-emerald-700 text-white shadow-lg"><ScanLine size={32} /></span><span>Quét QR</span></button> : <NavLink key={item.to} to={item.to} className={({ isActive }) => `flex min-h-14 min-w-0 flex-1 flex-col items-center justify-center gap-1 rounded-2xl px-1 text-[10px] font-semibold ${isActive ? "bg-emerald-50 text-emerald-800" : "text-stone-400"}`}><item.icon size={21} /><span>{item.label}</span></NavLink>)}
        </nav>
      </div>
    </div>
  );
}
