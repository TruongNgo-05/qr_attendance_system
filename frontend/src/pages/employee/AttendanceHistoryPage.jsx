// src/pages/employee/AttendanceHistoryPage.jsx
import React, { useState, useEffect } from "react";
import { useAuth } from "../../context/AuthContext";
import { attendanceApi } from "../../services/api";
import {
  formatDateVN,
  formatTimeVN,
  formatDuration,
} from "../../utils/formatters";
import StatusBadge from "../../components/common/StatusBadge";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import EmptyState from "../../components/common/EmptyState";
import {
  History,
  Calendar,
  Clock,
  AlertTriangle,
  ShieldCheck,
} from "lucide-react";

export const AttendanceHistoryPage = () => {
  const { user } = useAuth();
  const [attendances, setAttendances] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedDate, setSelectedDate] = useState("");

  useEffect(() => {
    if (user?.id) {
      attendanceApi
        .getAll({ userId: user.id, workDate: selectedDate || undefined })
        .then(setAttendances)
        .catch(() => {})
        .finally(() => setLoading(false));
    }
  }, [user, selectedDate]);

  if (loading) return <LoadingSpinner text="Đang tải lịch sử chấm công..." />;

  const totalHoursMonth = attendances.reduce(
    (sum, a) => sum + (a.totalWorkHours || 0),
    0,
  );

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-base font-bold text-slate-800">
            Lịch Sử Chấm Công
          </h2>
          <p className="text-xs text-slate-500">
            Xem lại giờ vào, giờ ra và tổng giờ làm việc
          </p>
        </div>
      </div>

      {/* KPI tóm tắt giờ công */}
      <div className="p-4 rounded-2xl bg-gradient-to-r from-emerald-600 to-teal-600 text-white shadow-sm flex items-center justify-between">
        <div>
          <span className="text-[11px] font-semibold text-emerald-100 uppercase tracking-wider block">
            Tổng giờ làm tích lũy
          </span>
          <h3 className="text-2xl font-black mt-0.5">
            {totalHoursMonth.toFixed(2)} giờ
          </h3>
          <p className="text-[10px] text-emerald-200 mt-0.5">
            ({attendances.length} lượt chấm công đã ghi nhận)
          </p>
        </div>
        <div className="w-12 h-12 rounded-2xl bg-white/20 backdrop-blur-xs flex items-center justify-center">
          <History className="w-6 h-6 text-white" />
        </div>
      </div>

      {/* Bộ lọc ngày */}
      <div className="flex items-center gap-2 bg-white p-3 rounded-2xl border border-slate-200 shadow-xs text-xs">
        <Calendar className="w-4 h-4 text-slate-400 shrink-0" />
        <span className="font-bold text-slate-700 shrink-0">Lọc ngày:</span>
        <input
          type="date"
          value={selectedDate}
          onChange={(e) => setSelectedDate(e.target.value)}
          className="flex-1 bg-slate-50 border border-slate-200 rounded-lg p-1.5 font-medium"
        />
        {selectedDate && (
          <button
            onClick={() => setSelectedDate("")}
            className="text-[11px] text-emerald-600 font-bold hover:underline"
          >
            Xóa lọc
          </button>
        )}
      </div>

      {/* Danh sách bản ghi */}
      {attendances.length === 0 ? (
        <EmptyState
          title="Không tìm thấy bản ghi chấm công"
          description="Chưa có dữ liệu chấm công nào trong khoảng thời gian đã chọn."
        />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {attendances.map((att) => (
            <div
              key={att.id}
              className="p-4 bg-white rounded-2xl border border-slate-200 shadow-xs space-y-3 text-xs"
            >
              <div className="flex items-start justify-between">
                <div>
                  <h4 className="font-bold text-slate-800 text-sm">
                    {att.shiftName}
                  </h4>
                  <span className="text-[11px] text-slate-500 flex items-center gap-1 mt-0.5">
                    <Calendar className="w-3.5 h-3.5 text-slate-400" />
                    {formatDateVN(att.workDate)}
                  </span>
                </div>
                <div className="flex items-center gap-1.5">
                  {att.isAdjusted && (
                    <span
                      className="px-1.5 py-0.5 rounded bg-purple-100 text-purple-700 text-[10px] font-bold flex items-center gap-0.5"
                      title="Đã được Admin điều chỉnh"
                    >
                      <ShieldCheck className="w-3 h-3" />
                      Đã sửa
                    </span>
                  )}
                  <StatusBadge status={att.status} />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-2 p-2.5 bg-slate-50 rounded-xl border border-slate-100">
                <div>
                  <span className="text-[10px] text-slate-400 uppercase font-bold block">
                    Giờ vào
                  </span>
                  <span className="text-xs font-bold text-slate-800">
                    {formatTimeVN(att.checkInTime)}
                  </span>
                  {att.lateMinutes > 0 && (
                    <span className="text-[10px] text-rose-500 font-semibold block mt-0.5">
                      Trễ {att.lateMinutes}p
                    </span>
                  )}
                </div>

                <div>
                  <span className="text-[10px] text-slate-400 uppercase font-bold block">
                    Giờ ra
                  </span>
                  <span className="text-xs font-bold text-slate-800">
                    {att.checkOutTime
                      ? formatTimeVN(att.checkOutTime)
                      : "Đang làm"}
                  </span>
                </div>
              </div>

              <div className="flex items-center justify-between pt-1 border-t border-slate-100 text-xs">
                <span className="text-slate-500">Thời gian làm việc:</span>
                <span className="font-extrabold text-emerald-700 text-sm">
                  {formatDuration(att.totalWorkHours)}
                </span>
              </div>

              {att.note && (
                <p className="text-[11px] text-slate-400 italic">
                  Ghi chú: {att.note}
                </p>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default AttendanceHistoryPage;
