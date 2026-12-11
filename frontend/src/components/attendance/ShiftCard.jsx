// src/components/attendance/ShiftCard.jsx
import React from "react";
import {
  Calendar,
  Clock,
  Coffee,
  AlertCircle,
  CheckCircle2,
} from "lucide-react";
import { formatTimeVN } from "../../utils/formatters";

export const ShiftCard = ({
  shift,
  assignment,
  attendance,
  className = "",
}) => {
  const shiftName = shift?.name || "Ca làm việc";
  const startTime = shift?.startTime ? formatTimeVN(shift.startTime) : "--:--";
  const plannedEndTime = shift?.isFlexibleEnd
    ? "Linh hoạt (cuối ca)"
    : shift?.plannedEndTime
      ? formatTimeVN(shift.plannedEndTime)
      : "--:--";

  const isWorking = attendance?.status === "CHECKED_IN";
  const isCompleted = attendance?.status === "COMPLETED";

  return (
    <div
      className={`relative overflow-hidden rounded-3xl p-5 border transition-all ${
        isWorking
          ? "bg-gradient-to-br from-amber-500/10 via-amber-50 to-orange-50/40 border-amber-300 shadow-md"
          : "bg-white border-slate-200 shadow-sm"
      } ${className}`}
    >
      <div className="flex items-start justify-between">
        <div className="flex items-center gap-3">
          <div
            className={`w-11 h-11 rounded-2xl flex items-center justify-center shrink-0 ${
              isWorking
                ? "bg-amber-500 text-white shadow-md shadow-amber-200"
                : "bg-emerald-50 text-emerald-600 border border-emerald-100"
            }`}
          >
            <Coffee className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h3 className="text-base font-bold text-slate-800">
                {shiftName}
              </h3>
              {shift?.isFlexibleEnd && (
                <span className="px-2 py-0.5 rounded-md bg-purple-100 text-purple-700 text-[10px] font-bold">
                  Giờ linh hoạt
                </span>
              )}
            </div>
            <p className="text-xs text-slate-500 flex items-center gap-1.5 mt-0.5">
              <Calendar className="w-3.5 h-3.5 text-slate-400" />
              <span>Hôm nay</span>
            </p>
          </div>
        </div>

        {isWorking ? (
          <span className="flex items-center gap-1.5 px-3 py-1 rounded-full bg-amber-500 text-white text-xs font-bold animate-pulse">
            <span className="w-2 h-2 rounded-full bg-white" />
            ĐANG LÀM
          </span>
        ) : isCompleted ? (
          <span className="flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-600 text-xs font-semibold">
            <CheckCircle2 className="w-3.5 h-3.5 text-emerald-500" />
            ĐÃ XONG
          </span>
        ) : (
          <span className="px-2.5 py-0.5 rounded-full bg-sky-50 text-sky-700 border border-sky-100 text-xs font-semibold">
            Sắp tới
          </span>
        )}
      </div>

      <div className="mt-4 pt-3.5 border-t border-slate-100 grid grid-cols-2 gap-3 text-xs">
        <div className="flex items-center gap-2 text-slate-600">
          <Clock className="w-4 h-4 text-emerald-600 shrink-0" />
          <div>
            <span className="text-slate-400 block text-[10px] uppercase font-bold">
              Bắt đầu
            </span>
            <span className="font-semibold text-slate-800 text-sm">
              {startTime}
            </span>
          </div>
        </div>

        <div className="flex items-center gap-2 text-slate-600">
          <Clock className="w-4 h-4 text-amber-600 shrink-0" />
          <div>
            <span className="text-slate-400 block text-[10px] uppercase font-bold">
              Kết thúc
            </span>
            <span className="font-semibold text-slate-800 text-sm">
              {plannedEndTime}
            </span>
          </div>
        </div>
      </div>

      {assignment?.note && (
        <div className="mt-3 p-2.5 bg-slate-50 rounded-xl text-[11px] text-slate-600 flex items-start gap-1.5">
          <AlertCircle className="w-3.5 h-3.5 text-slate-400 shrink-0 mt-0.5" />
          <span>Ghi chú admin: {assignment.note}</span>
        </div>
      )}
    </div>
  );
};

export default ShiftCard;
