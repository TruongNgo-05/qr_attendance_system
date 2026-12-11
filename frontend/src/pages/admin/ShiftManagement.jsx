// src/pages/admin/ShiftManagement.jsx
import React, { useState, useEffect } from "react";
import { shiftApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
import { useForm } from "react-hook-form";
import { formatTimeVN } from "../../utils/formatters";
import { Clock, Edit3, X, Users, Sparkles } from "lucide-react";

export const ShiftManagement = () => {
  const toast = useToast();
  const [shifts, setShifts] = useState([]);
  const [editingShift, setEditingShift] = useState(null);

  const { register, handleSubmit, reset } = useForm();

  const loadShifts = async () => {
    try {
      const res = await shiftApi.getAll();
      setShifts(res);
    } catch {
      toast.error("Không thể tải danh sách ca làm");
    }
  };

  useEffect(() => {
    loadShifts();
  }, []);

  const openEditModal = (shift) => {
    setEditingShift(shift);
    reset({
      name: shift.name,
      salaryMultiplier: shift.salaryMultiplier || 1,
      startTime: shift.startTime,
      plannedEndTime: shift.plannedEndTime || "23:00",
      isFlexibleEnd: shift.isFlexibleEnd,
      defaultEmployeesRequired: shift.defaultEmployeesRequired,
      colorCode: shift.colorCode,
    });
  };

  const onSubmitShift = async (data) => {
    try {
      const save = editingShift.id
        ? (d) => shiftApi.update(editingShift.id, d)
        : shiftApi.create;
      await save({
        ...data,
        defaultEmployeesRequired: Number(data.defaultEmployeesRequired),
        isFlexibleEnd: Boolean(data.isFlexibleEnd),
      });
      toast.success(`Cập nhật cấu hình ${data.name} thành công!`);
      setEditingShift(null);
      await loadShifts();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-xl font-bold text-slate-900">
          Cấu hình mẫu ca làm
        </h2>
        <p className="text-xs text-slate-500">
          Thiết lập khung giờ, nhân sự tối thiểu và hệ số lương cho từng ca
        </p>
      </div>

      <button
        className="bg-emerald-600 text-white px-4 py-2 rounded-xl text-sm"
        onClick={() =>
          openEditModal({
            name: "",
            startTime: "09:00",
            plannedEndTime: "13:00",
            defaultEmployeesRequired: 1,
            colorCode: "#10B981",
            isFlexibleEnd: false,
            salaryMultiplier: 1,
          })
        }
      >
        + Thêm mẫu ca
      </button>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        {shifts.map((shift) => (
          <div
            key={shift.id}
            className="bg-white rounded-3xl p-5 border border-slate-200/80 shadow-sm flex flex-col justify-between hover:shadow-md transition-shadow relative overflow-hidden"
          >
            <div
              className="absolute top-0 left-0 right-0 h-2"
              style={{ backgroundColor: shift.colorCode || "#10B981" }}
            />

            <div>
              <div className="flex items-start justify-between">
                <div>
                  <h3 className="text-base font-bold text-slate-900">
                    {shift.name}
                  </h3>
                  <span className="text-[10px] font-mono font-semibold text-slate-400">
                    Mã: {shift.code}
                  </span>
                </div>
                <button
                  onClick={() => openEditModal(shift)}
                  className="p-2 rounded-xl text-slate-500 hover:text-emerald-600 hover:bg-emerald-50 transition-colors"
                  title="Chỉnh sửa ca"
                >
                  <Edit3 className="w-4 h-4" />
                </button>
              </div>

              {/* Thông tin giờ */}
              <div className="mt-4 p-3 bg-slate-50 rounded-2xl border border-slate-100 space-y-2 text-xs">
                <div className="flex items-center justify-between">
                  <span className="text-slate-500 flex items-center gap-1.5">
                    <Clock className="w-3.5 h-3.5 text-emerald-600" />
                    Giờ bắt đầu:
                  </span>
                  <span className="font-bold text-slate-800">
                    {formatTimeVN(shift.startTime)}
                  </span>
                </div>

                <div className="flex items-center justify-between">
                  <span className="text-slate-500 flex items-center gap-1.5">
                    <Clock className="w-3.5 h-3.5 text-amber-600" />
                    Giờ kết thúc:
                  </span>
                  <span className="font-bold text-slate-800">
                    {shift.isFlexibleEnd
                      ? "Linh hoạt (khi xong việc)"
                      : formatTimeVN(shift.plannedEndTime)}
                  </span>
                </div>

                <div className="flex items-center justify-between pt-1 border-t border-slate-200/60">
                  <span className="text-slate-500 flex items-center gap-1.5">
                    <Users className="w-3.5 h-3.5 text-sky-600" />
                    Định mức nhân viên:
                  </span>
                  <span className="font-bold text-slate-800">
                    {shift.defaultEmployeesRequired} người
                  </span>
                </div>
              </div>

              {/* Tag ca tối linh hoạt */}
              {shift.isFlexibleEnd && (
                <div className="mt-3 p-2 bg-purple-50 rounded-xl border border-purple-100 text-[11px] text-purple-700 flex items-center gap-1.5">
                  <Sparkles className="w-3.5 h-3.5 shrink-0" />
                  <span>
                    Ca tối: Giờ ra tính theo lúc nhân viên hoàn thành dọn quán.
                  </span>
                </div>
              )}
            </div>

            <div className="mt-5 pt-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-400">
              <span>Màu hiển thị:</span>
              <div className="flex items-center gap-1.5">
                <span
                  className="w-4 h-4 rounded-full border border-white shadow-xs"
                  style={{ backgroundColor: shift.colorCode }}
                />
                <span className="font-mono text-[11px] font-semibold text-slate-600">
                  {shift.colorCode}
                </span>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Modal Chỉnh Sửa Ca Làm */}
      {editingShift && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-xs animate-in fade-in">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100">
              <h3 className="text-base font-bold text-slate-900">
                Chỉnh Sửa Ca: {editingShift.name}
              </h3>
              <button
                onClick={() => setEditingShift(null)}
                className="text-slate-400 hover:text-slate-600 p-1"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={handleSubmit(onSubmitShift)}
              className="mt-4 space-y-3.5 text-xs"
            >
              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Tên ca làm:
                </label>
                <input
                  type="text"
                  {...register("name", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-bold text-slate-700 block mb-1">
                    Giờ bắt đầu:
                  </label>
                  <input
                    type="time"
                    step="1"
                    {...register("startTime", { required: true })}
                    className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                  />
                </div>
                <div>
                  <label className="font-bold text-slate-700 block mb-1">
                    Giờ kết thúc dự kiến:
                  </label>
                  <input
                    type="time"
                    step="1"
                    {...register("plannedEndTime")}
                    className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                  />
                </div>
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Số nhân viên định mức:
                </label>
                <input
                  type="number"
                  min="1"
                  max="10"
                  {...register("defaultEmployeesRequired", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div className="flex items-center gap-2 p-3 bg-purple-50/70 border border-purple-100 rounded-xl">
                <input
                  type="checkbox"
                  id="flexibleCheck"
                  {...register("isFlexibleEnd")}
                  className="w-4 h-4 rounded text-purple-600 focus:ring-purple-500"
                />
                <label
                  htmlFor="flexibleCheck"
                  className="text-xs font-semibold text-purple-900 cursor-pointer"
                >
                  Áp dụng giờ kết thúc linh hoạt (Dành riêng cho Ca Tối dọn dẹp)
                </label>
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Mã màu đại diện:
                </label>
                <div className="flex items-center gap-2">
                  <input
                    type="color"
                    {...register("colorCode")}
                    className="w-10 h-10 rounded-xl border border-slate-200 cursor-pointer p-0.5"
                  />
                  <span className="text-slate-500 text-xs">
                    Màu phân biệt trên lịch làm việc
                  </span>
                </div>
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setEditingShift(null)}
                  className="px-4 py-2.5 rounded-xl font-semibold text-slate-600 hover:bg-slate-100"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold shadow-sm cursor-pointer"
                >
                  Lưu thay đổi
                </button>
              </div>
              <label className="block text-xs font-semibold mb-4">
                Hệ số lương
                <input
                  className="block w-full border border-slate-200 rounded-xl p-3 mt-2"
                  type="number"
                  min="0.1"
                  max="10"
                  step="0.1"
                  {...register("salaryMultiplier", { required: true })}
                />
              </label>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ShiftManagement;
