// src/components/attendance/AttendanceButton.jsx
import React from "react";
import { Play, Square, Loader2, Sparkles } from "lucide-react";

export const AttendanceButton = ({
  isCheckedIn,
  loading = false,
  onCheckIn,
  onCheckOut,
  disabled = false,
}) => {
  if (loading) {
    return (
      <button
        disabled
        className="w-full py-4 sm:py-5 px-6 rounded-2xl bg-slate-100 text-slate-400 font-bold text-base sm:text-lg flex items-center justify-center gap-3 cursor-wait shadow-sm"
      >
        <Loader2 className="w-6 h-6 animate-spin text-emerald-600" />
        <span>Đang ghi nhận với máy chủ...</span>
      </button>
    );
  }

  if (isCheckedIn) {
    return (
      <button
        onClick={onCheckOut}
        disabled={disabled}
        className="w-full py-4 sm:py-5 px-6 rounded-2xl bg-gradient-to-r from-rose-500 via-rose-600 to-amber-600 hover:from-rose-600 hover:to-amber-700 text-white font-extrabold text-base sm:text-lg flex items-center justify-center gap-3 shadow-lg shadow-rose-200 active:scale-[0.98] transition-all cursor-pointer"
      >
        <div className="w-8 h-8 rounded-full bg-white/20 flex items-center justify-center">
          <Square className="w-4 h-4 fill-white" />
        </div>
        <span>KẾT THÚC CA LÀM</span>
      </button>
    );
  }

  return (
    <div className="relative group">
      <div className="absolute -inset-1 bg-gradient-to-r from-emerald-500 to-teal-500 rounded-3xl blur-sm opacity-50 group-hover:opacity-80 transition duration-300 animate-pulse"></div>
      <button
        onClick={onCheckIn}
        disabled={disabled}
        className="relative w-full py-4 sm:py-5 px-6 rounded-2xl bg-gradient-to-r from-emerald-600 via-teal-600 to-emerald-700 hover:from-emerald-700 hover:to-teal-700 text-white font-extrabold text-base sm:text-lg flex items-center justify-center gap-3 shadow-xl shadow-emerald-200 active:scale-[0.98] transition-all cursor-pointer"
      >
        <div className="w-8 h-8 rounded-full bg-white/20 flex items-center justify-center">
          <Play className="w-4 h-4 fill-white translate-x-0.5" />
        </div>
        <span>BẮT ĐẦU CA LÀM</span>
        <Sparkles className="w-5 h-5 text-emerald-200" />
      </button>
    </div>
  );
};

export default AttendanceButton;
