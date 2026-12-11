// src/pages/admin/AttendanceManagement.jsx
import BonusModal from "../../components/admin/BonusModal";
import React, { useState, useEffect } from "react";
import { attendanceApi, employeeApi, bonusApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
import { useForm } from "react-hook-form";
import DataTable from "../../components/common/DataTable";
import StatusBadge from "../../components/common/StatusBadge";
import {
  formatDateVN,
  formatTimeVN,
  formatDuration,
} from "../../utils/formatters";
import {
  Clock,
  Filter,
  Edit,
  ShieldAlert,
  AlertTriangle,
  X,
  Search,
  Gift,
} from "lucide-react";

export const AttendanceManagement = () => {
  const toast = useToast();
  const [rewarding,setRewarding] = useState(null);
  const [bonuses,setBonuses] = useState([]);
  const [attendances, setAttendances] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [selectedDate, setSelectedDate] = useState("");
  const [selectedEmployeeId, setSelectedEmployeeId] = useState("");

  // Adjustment Modal
  const [adjustingAttendance, setAdjustingAttendance] = useState(null);

  const { register, handleSubmit, reset } = useForm();

  const loadData = async () => {
    try {
      const [attRes, empRes, bonusRes] = await Promise.all([
        attendanceApi.getAll({
          workDate: selectedDate || undefined,
          userId: selectedEmployeeId || undefined,
        }),
        employeeApi.getAll(),
        bonusApi.list(),
      ]);
      setAttendances(attRes);
      setBonuses(bonusRes);
      setEmployees(empRes.filter((e) => e.role === "EMPLOYEE"));
    } catch {
      toast.error("Không thể tải dữ liệu chấm công");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [selectedDate, selectedEmployeeId]);

  const openAdjustModal = (att) => {
    setAdjustingAttendance(att);
    reset({
      newCheckIn: att.checkInTime.slice(0, 16),
      newCheckOut: att.checkOutTime ? att.checkOutTime.slice(0, 16) : "",
      reason: "",
    });
  };

  const onSubmitAdjustment = async (data) => {
    try {
      if (!data.reason || data.reason.trim().length < 5) {
        toast.error(
          "Bắt buộc nhập lý do điều chỉnh tối thiểu 5 ký tự để lưu audit log.",
        );
        return;
      }
      await attendanceApi.adjust(adjustingAttendance.id, data);
      toast.success(
        "Đã cập nhật giờ công và lưu lịch sử audit log thành công!",
      );
      setAdjustingAttendance(null);
      await loadData();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  const columns = [
    {
      header: "Nhân viên & Ca",
      accessor: "userName",
      render: (row) => (
        <div>
          <div className="font-bold text-slate-900">{row.userName}</div>
          <div className="text-[11px] text-slate-500">
            {row.shiftName} • {formatDateVN(row.workDate)}
          </div>
        </div>
      ),
    },
    {
      header: "Giờ vào thực tế",
      accessor: "checkInTime",
      render: (row) => (
        <div>
          <span className="font-semibold text-slate-800">
            {formatTimeVN(row.checkInTime)}
          </span>
          {row.lateMinutes > 0 && (
            <span className="text-[10px] text-rose-500 font-semibold block">
              Trễ {row.lateMinutes}p
            </span>
          )}
        </div>
      ),
    },
    {
      header: "Giờ ra thực tế",
      accessor: "checkOutTime",
      render: (row) => (
        <span className="font-semibold text-slate-800">
          {row.checkOutTime ? formatTimeVN(row.checkOutTime) : "Đang làm việc"}
        </span>
      ),
    },
    {
      header: "Tổng giờ công",
      accessor: "totalWorkHours",
      render: (row) => (
        <span className="font-bold text-emerald-700">
          {formatDuration(row.totalWorkHours)}
        </span>
      ),
    },
    {
      header: "Trạng thái",
      accessor: "status",
      render: (row) => (
        <div className="flex items-center gap-1.5">
          <StatusBadge status={row.status} />
          {row.isAdjusted && (
            <span className="px-1.5 py-0.5 rounded bg-purple-100 text-purple-700 text-[9px] font-bold">
              Đã sửa
            </span>
          )}
        </div>
      ),
    },
    {
      header: "Hành động",
      className: "text-right",
      render: (row) => (
        <div className="flex justify-end gap-2"><button onClick={()=>setRewarding(row)} className="inline-flex items-center gap-1 rounded-lg bg-amber-50 px-3 py-2 text-xs font-bold text-amber-800"><Gift size={15}/>Thưởng tiền</button><button
          onClick={() => openAdjustModal(row)}
          className="px-2.5 py-1.5 rounded-lg bg-slate-100 hover:bg-emerald-50 text-slate-600 hover:text-emerald-700 font-semibold text-xs transition-colors inline-flex items-center gap-1"
        >
          <Edit className="w-3.5 h-3.5" />
          <span>Điều chỉnh</span>
        </button></div>
      ),
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Giám Sát & Quản Lý Chấm Công
          </h2>
          <p className="text-xs text-slate-500">
            Dữ liệu giờ vào/ra thực tế được ghi nhận bởi đồng hồ máy chủ (Server
            Clock)
          </p>
        </div>
      </div>

      <details className="rounded-2xl border border-amber-200 bg-white p-4"><summary className="cursor-pointer text-sm font-bold text-amber-800">Sổ thưởng nhân viên ({bonuses.length})</summary><p className="mt-2 text-xs text-slate-500">Khoản lấy trong két đã chi ngay, không cộng lại vào lương. Khoản thưởng lương được cộng đúng tháng đã chọn.</p><div className="mt-3 max-h-64 overflow-auto divide-y">{bonuses.slice().reverse().map(b=><div key={b.id} className="flex justify-between gap-3 py-3 text-sm"><div><strong>{employees.find(x=>x.id===b.userId)?.fullName || attendances.find(x=>x.userId===b.userId)?.userName || `NV #${b.userId}`}</strong><p className="text-xs text-slate-500">{b.reason} · {b.paymentMode==="CASH"?"Đã chi từ két":`Cộng lương ${b.payrollMonth?.slice(0,7)}`}</p></div><strong>{Number(b.amount).toLocaleString("vi-VN")}đ</strong></div>)}</div></details>
      {rewarding&&<BonusModal attendance={rewarding} onClose={()=>setRewarding(null)} onSaved={loadData}/>}
      {/* Bộ lọc */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
        <div>
          <label className="font-bold text-slate-700 block mb-1">
            Lọc theo ngày:
          </label>
          <input
            type="date"
            value={selectedDate}
            onChange={(e) => setSelectedDate(e.target.value)}
            className="w-full p-2 bg-slate-50 border border-slate-200 rounded-xl font-medium"
          />
        </div>

        <div>
          <label className="font-bold text-slate-700 block mb-1">
            Lọc theo nhân viên:
          </label>
          <select
            value={selectedEmployeeId}
            onChange={(e) => setSelectedEmployeeId(e.target.value)}
            className="w-full p-2 bg-slate-50 border border-slate-200 rounded-xl font-medium"
          >
            <option value="">-- Tất cả nhân viên --</option>
            {employees.map((e) => (
              <option key={e.id} value={e.id}>
                {e.fullName} ({e.phoneNumber})
              </option>
            ))}
          </select>
        </div>

        <div className="flex items-end">
          {(selectedDate || selectedEmployeeId) && (
            <button
              onClick={() => {
                setSelectedDate("");
                setSelectedEmployeeId("");
              }}
              className="py-2 px-3 text-xs font-bold text-rose-600 hover:underline"
            >
              Xóa bộ lọc
            </button>
          )}
        </div>
      </div>

      {/* Bảng chấm công */}
      <DataTable
        columns={columns}
        data={attendances}
        loading={loading}
        emptyText="Chưa có dữ liệu chấm công cho điều kiện lọc đã chọn."
      />

      {/* Modal Điều Chỉnh Chấm Công (Bắt buộc nhập lý do) */}
      {adjustingAttendance && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-xs animate-in fade-in">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100">
              <div className="flex items-center gap-2">
                <ShieldAlert className="w-5 h-5 text-amber-600" />
                <h3 className="text-base font-bold text-slate-900">
                  Điều Chỉnh Dữ Liệu Chấm Công
                </h3>
              </div>
              <button
                onClick={() => setAdjustingAttendance(null)}
                className="text-slate-400 hover:text-slate-600 p-1"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={handleSubmit(onSubmitAdjustment)}
              className="mt-4 space-y-3.5 text-xs"
            >
              <div className="p-3 bg-slate-50 rounded-xl border border-slate-100 space-y-1">
                <p>
                  <strong>Nhân viên:</strong> {adjustingAttendance.userName}
                </p>
                <p>
                  <strong>Ca:</strong> {adjustingAttendance.shiftName} (Ngày{" "}
                  {formatDateVN(adjustingAttendance.workDate)})
                </p>
                <p>
                  <strong>Giờ vào gốc:</strong>{" "}
                  {formatTimeVN(adjustingAttendance.checkInTime)}
                </p>
                <p>
                  <strong>Giờ ra gốc:</strong>{" "}
                  {adjustingAttendance.checkOutTime
                    ? formatTimeVN(adjustingAttendance.checkOutTime)
                    : "Đang mở"}
                </p>
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Giờ vào mới:
                </label>
                <input
                  type="datetime-local"
                  {...register("newCheckIn", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Giờ ra mới:
                </label>
                <input
                  type="datetime-local"
                  {...register("newCheckOut", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div>
                <label className="font-bold text-rose-700 block mb-1">
                  Lý do điều chỉnh (Bắt buộc - Lưu vết Audit Log):
                </label>
                <textarea
                  rows={3}
                  {...register("reason", { required: "Bắt buộc nhập lý do" })}
                  placeholder="VD: Kiểm tra camera nhân viên vào đúng giờ nhưng điện thoại hết pin..."
                  className="w-full p-2.5 bg-slate-50 border border-rose-200 rounded-xl font-medium focus:ring-2 focus:ring-rose-500"
                />
              </div>

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setAdjustingAttendance(null)}
                  className="px-4 py-2.5 rounded-xl font-semibold text-slate-600 hover:bg-slate-100"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="px-5 py-2.5 rounded-xl bg-amber-600 hover:bg-amber-700 text-white font-bold shadow-sm cursor-pointer"
                >
                  Lưu & Ghi Nhật Ký
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default AttendanceManagement;
