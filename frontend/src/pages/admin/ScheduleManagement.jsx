// src/pages/admin/ScheduleManagement.jsx
import RandomScheduleModal from "../../components/schedule/RandomScheduleModal";
import React, { useState, useEffect } from "react";
import { scheduleApi, employeeApi, shiftApi, shiftRegistrationApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
import { useForm } from "react-hook-form";
import {
  formatDateVN,
  formatTimeVN,
  formatCurrency,
} from "../../utils/formatters";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ConfirmDialog from "../../components/common/ConfirmDialog";
import AIImageScheduleModal from "../../components/schedule/AIImageScheduleModal";
import {
  CalendarDays,
  Plus,
  Users,
  AlertTriangle,
  X,
  Coffee,
  ChevronLeft,
  ChevronRight,
  CheckCircle2,
  Clock,
  DollarSign,
  TrendingUp,
  UserPlus,
  Sparkles,
} from "lucide-react";

export const ScheduleManagement = () => {
  const toast = useToast();
  const [allSchedules, setAllSchedules] = useState([]);
  const [randomOpen,setRandomOpen] = useState(false);
  const [registrations, setRegistrations] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [shifts, setShifts] = useState([]);
  const [loading, setLoading] = useState(true);

  // State quản lý ngày bắt đầu tuần (Thứ 2)
  const [currentWeekStart, setCurrentWeekStart] = useState(() => {
    const now = new Date();
    const day = now.getDay(); // 0 is Sunday, 1 is Monday...
    const diff = now.getDate() - day + (day === 0 ? -6 : 1); // Adjust to Monday
    const monday = new Date(now.setDate(diff));
    monday.setHours(0, 0, 0, 0);
    return monday;
  });

  // Modal State
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [isAIModalOpen, setIsAIModalOpen] = useState(false);
  const [modalPreselect, setModalPreselect] = useState({
    date: "",
    shiftId: 1,
  });
  const [deletingSchedule, setDeletingSchedule] = useState(null);

  // Mobile quick day filter (null = all 7 days in table)
  const [mobileDayFilter, setMobileDayFilter] = useState(null);

  const { register, handleSubmit, reset, setValue, watch } = useForm();
  const selectedUserId = watch("userId");
  const selectedDate = watch("shiftDate");

  // Danh sách 7 ngày trong tuần từ Thứ 2 đến Chủ Nhật
  const weekDays = Array.from({ length: 7 }).map((_, index) => {
    const d = new Date(currentWeekStart);
    d.setDate(currentWeekStart.getDate() + index);
    const dateStr = d.toLocaleDateString("en-CA", {
      timeZone: "Asia/Ho_Chi_Minh",
    });
    const dayNames = [
      "Chủ Nhật",
      "Thứ 2",
      "Thứ 3",
      "Thứ 4",
      "Thứ 5",
      "Thứ 6",
      "Thứ 7",
    ];
    return {
      date: d,
      dateStr,
      dayShort: index === 6 ? "CN" : `T${index + 2}`,
      dayName: index === 6 ? "Chủ Nhật" : dayNames[index + 1],
      isToday:
        dateStr ===
        new Date().toLocaleDateString("en-CA", {
          timeZone: "Asia/Ho_Chi_Minh",
        }),
    };
  });

  const weekEnd = new Date(currentWeekStart);
  weekEnd.setDate(currentWeekStart.getDate() + 6);

  const loadData = async () => {
    try {
      const [schRes, empRes, shiftsRes, regRes] = await Promise.all([
        scheduleApi.getAll(),
        employeeApi.getAll(),
        shiftApi.getAll(),
        shiftRegistrationApi.getAll({ fromDate: weekDays[0].dateStr, toDate: weekDays[6].dateStr }),
      ]);
      setAllSchedules(schRes);
      setEmployees(empRes.filter((e) => e.role === "EMPLOYEE" && e.isActive));
      setShifts(shiftsRes);
      setRegistrations(regRes);
    } catch {
      toast.error("Không thể tải lịch phân công theo tuần");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [currentWeekStart]);

  // Chuyển tuần
  const handlePrevWeek = () => {
    const prev = new Date(currentWeekStart);
    prev.setDate(currentWeekStart.getDate() - 7);
    setCurrentWeekStart(prev);
  };

  const handleNextWeek = () => {
    const next = new Date(currentWeekStart);
    next.setDate(currentWeekStart.getDate() + 7);
    setCurrentWeekStart(next);
  };

  const handleCurrentWeek = () => {
    const now = new Date();
    const day = now.getDay();
    const diff = now.getDate() - day + (day === 0 ? -6 : 1);
    const monday = new Date(now.setDate(diff));
    monday.setHours(0, 0, 0, 0);
    setCurrentWeekStart(monday);
  };

  // Mở modal xếp ca cho một ngày, ca, hoặc nhân viên cụ thể
  const openAssignModal = (
    dateStr = weekDays[0].dateStr,
    shiftId = 1,
    empId = "",
  ) => {
    setModalPreselect({ date: dateStr, shiftId });
    setValue("shiftDate", dateStr);
    setValue("shiftTemplateId", shiftId);
    setValue("userId", empId ? String(empId) : "");
    setValue("note", "");
    setIsAssignModalOpen(true);
  };

  const onAssignEmployee = async (data) => {
    try {
      await scheduleApi.create(data);
      toast.success("Phân công nhân viên vào ca thành công!");
      setIsAssignModalOpen(false);
      reset();
      await loadData();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  const handleDeleteSchedule = async () => {
    if (!deletingSchedule) return;
    try {
      await scheduleApi.delete(deletingSchedule.id);
      toast.success("Đã hủy phân công ca làm");
      setDeletingSchedule(null);
      await loadData();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  // Lấy chữ cái đầu làm avatar
  const getInitial = (name) => {
    if (!name) return "U";
    const parts = name.trim().split(" ");
    return parts[parts.length - 1]?.charAt(0)?.toUpperCase() || "U";
  };

  // Bảng màu avatar theo chữ cái
  const getAvatarColor = (initial) => {
    const colors = [
      "bg-emerald-600",
      "bg-blue-600",
      "bg-teal-600",
      "bg-indigo-600",
      "bg-amber-600",
      "bg-rose-600",
      "bg-cyan-600",
    ];
    const code = initial.charCodeAt(0) || 0;
    return colors[code % colors.length];
  };

  if (loading) return <LoadingSpinner text="Đang tải bảng phân ca tuần..." />;

  // Thống kê phân bổ ca tuần
  const weekDateStrings = weekDays.map((d) => d.dateStr);
  const weekSchedules = allSchedules.filter((s) =>
    weekDateStrings.includes(s.shiftDate),
  );

  let totalSlotsRequired = 0;
  let totalSlotsFilled = weekSchedules.length;
  let understaffedSlots = 0;

  weekDays.forEach((d) => {
    shifts.forEach((sh) => {
      const required = sh.defaultEmployeesRequired || 1;
      totalSlotsRequired += required;
      const count = weekSchedules.filter(
        (s) => s.shiftDate === d.dateStr && s.shiftTemplateId === sh.id,
      ).length;
      if (count < required) {
        understaffedSlots++;
      }
    });
  });

  // TÍNH TOÁN SỐ CA CỦA MỖI NHÂN VIÊN TRONG TUẦN NÀY
  const employeeWeeklyStats = employees.map((emp) => {
    const empSchedules = weekSchedules.filter((s) => s.userId === emp.id);
    const totalShifts = empSchedules.length;

    // Phân tích chi tiết từng ca (Sáng, Chiều, Tối...)
    const shiftCounts = shifts.map((sh) => ({
      shiftId: sh.id,
      shiftName: sh.name,
      colorCode: sh.colorCode,
      count: empSchedules.filter((s) => s.shiftTemplateId === sh.id).length,
    }));

    return {
      ...emp,
      totalShifts,
      shiftCounts,
    };
  });

  // Sắp xếp người làm nhiều ca nhất lên đầu để admin dễ cân đối
  employeeWeeklyStats.sort((a, b) => b.totalShifts - a.totalShifts);

  const avgShiftsPerEmp =
    employees.length > 0
      ? (totalSlotsFilled / employees.length).toFixed(1)
      : "0";

  // Kiểm tra trùng ca khi xếp trong modal
  const conflictWarning =
    selectedUserId && selectedDate
      ? allSchedules.find(
          (s) =>
            s.shiftDate === selectedDate &&
            String(s.userId) === String(selectedUserId),
        )
      : null;

  const visibleDays =
    mobileDayFilter === null
      ? weekDays
      : weekDays.filter((_, idx) => idx === mobileDayFilter);

  return (
    <div className="space-y-6">
      {randomOpen&&<RandomScheduleModal employees={employees} weekDates={weekDays.map(x=>x.dateStr)} onClose={()=>setRandomOpen(false)} onSaved={loadData}/>}
      {/* Top Header & Week Navigator */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 bg-white p-4 sm:p-5 rounded-2xl border border-slate-200/80 shadow-xs">
        <div>
          <div className="flex items-center gap-2">
            <span className="px-2.5 py-0.5 rounded-md bg-emerald-100 text-emerald-800 text-[10px] font-bold uppercase tracking-wider">
              Lịch Phân Ca Theo Tuần
            </span>
            <span className="text-xs text-slate-400">Ma trận Bảng (Table)</span>
          </div>
          <h2 className="text-lg sm:text-xl font-black text-slate-900 mt-1">
            Tuần: {formatDateVN(currentWeekStart)} – {formatDateVN(weekEnd)}
          </h2>
        </div>

        {/* Nút chuyển đổi tuần & Xếp ca */}
        <div className="flex flex-wrap items-center gap-2">
          <div className="inline-flex items-center bg-slate-100 rounded-xl p-1 border border-slate-200">
            <button
              onClick={handlePrevWeek}
              className="p-1.5 rounded-lg hover:bg-white text-slate-700 transition-colors cursor-pointer"
              title="Tuần trước"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <button
              onClick={handleCurrentWeek}
              className="px-3 py-1 text-xs font-bold text-slate-800 hover:text-emerald-600 transition-colors cursor-pointer"
            >
              Tuần Này
            </button>
            <button
              onClick={handleNextWeek}
              className="p-1.5 rounded-lg hover:bg-white text-slate-700 transition-colors cursor-pointer"
              title="Tuần sau"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>

          <button
            onClick={() => setIsAIModalOpen(true)}
            className="px-3.5 py-2 bg-gradient-to-r from-purple-600 via-indigo-600 to-emerald-600 hover:from-purple-700 hover:to-emerald-700 text-white rounded-xl text-xs font-bold shadow-xs flex items-center gap-1.5 cursor-pointer transition-all"
            title="Nhận diện ảnh bảng phân ca bằng AI và tự động xếp lịch"
          >
            <Sparkles className="w-4 h-4 text-amber-300 animate-pulse" />
            <span>Import Lịch Bằng AI (Từ Ảnh)</span>
          </button>

          <button onClick={()=>setRandomOpen(true)} className="flex items-center gap-2 rounded-xl border border-emerald-300 bg-emerald-50 px-3.5 py-2 text-xs font-bold text-emerald-800"><Sparkles size={16}/>Xếp ca ngẫu nhiên</button>
          <button
            onClick={() => openAssignModal(weekDays[0].dateStr, 1)}
            className="px-3.5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-xs font-bold shadow-xs flex items-center gap-1.5 cursor-pointer transition-colors"
          >
            <Plus className="w-4 h-4" />
            <span>Xếp Ca Nhanh</span>
          </button>
        </div>
      </div>

      <details className="rounded-2xl border border-slate-200 bg-white p-4">
        <summary className="cursor-pointer text-sm font-bold text-emerald-800">Đăng ký của nhân viên trong tuần này ({registrations.length} ca)</summary>
        <p className="mt-2 text-xs text-slate-500">Chuyển sang tuần sau để xem đăng ký mới. Bấm Xếp ca để điền sẵn nhân viên và ca; lịch chỉ được chốt khi bạn lưu.</p>
        {registrations.length === 0 ? <p className="mt-3 text-sm text-slate-400">Chưa có đăng ký trong tuần đang xem.</p> : <div className="mt-3 max-h-72 overflow-auto divide-y divide-slate-100">{registrations.map(r => <div key={r.id} className="flex items-center justify-between gap-3 py-3">
          <div><p className="text-sm font-semibold text-slate-800">{r.userName}</p><p className="text-xs text-slate-500">{formatDateVN(r.shiftDate)} · {r.shiftName}</p></div>
          <button type="button" onClick={() => openAssignModal(r.shiftDate, r.shiftTemplateId, r.userId)} className="shrink-0 rounded-xl bg-emerald-50 px-3 py-2 text-xs font-bold text-emerald-800">Xếp ca</button>
        </div>)}</div>}
      </details>

      {/* KPI Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        <div className="bg-white p-3.5 rounded-2xl border border-slate-200/80 shadow-2xs">
          <span className="text-[10px] font-bold uppercase text-slate-400 block">
            Đã phân công
          </span>
          <span className="text-xl font-extrabold text-emerald-700 mt-0.5 block">
            {totalSlotsFilled} ca
          </span>
        </div>
        <div className="bg-white p-3.5 rounded-2xl border border-slate-200/80 shadow-2xs">
          <span className="text-[10px] font-bold uppercase text-slate-400 block">
            Định mức tuần
          </span>
          <span className="text-xl font-extrabold text-slate-800 mt-0.5 block">
            {totalSlotsRequired} lượt
          </span>
        </div>
        <div className="bg-white p-3.5 rounded-2xl border border-slate-200/80 shadow-2xs">
          <span className="text-[10px] font-bold uppercase text-slate-400 block">
            Ca thiếu người
          </span>
          <span
            className={`text-xl font-extrabold mt-0.5 block ${understaffedSlots > 0 ? "text-rose-600" : "text-emerald-600"}`}
          >
            {understaffedSlots} ca
          </span>
        </div>
        <div className="bg-white p-3.5 rounded-2xl border border-slate-200/80 shadow-2xs">
          <span className="text-[10px] font-bold uppercase text-slate-400 block">
            Nhân viên sẵn sàng
          </span>
          <span className="text-xl font-extrabold text-slate-800 mt-0.5 block">
            {employees.length} người
          </span>
        </div>
      </div>

      {/* Lọc nhanh theo ngày trên Mobile để dễ nhìn hơn */}
      <div className="flex lg:hidden items-center gap-1.5 overflow-x-auto pb-1">
        <button
          onClick={() => setMobileDayFilter(null)}
          className={`px-3 py-1.5 rounded-xl text-xs font-bold whitespace-nowrap transition-all cursor-pointer ${
            mobileDayFilter === null
              ? "bg-slate-900 text-white shadow-xs"
              : "bg-white border border-slate-200 text-slate-600"
          }`}
        >
          Cả tuần (Bảng đầy đủ)
        </button>
        {weekDays.map((day, idx) => (
          <button
            key={day.dateStr}
            onClick={() => setMobileDayFilter(idx)}
            className={`px-3 py-1.5 rounded-xl text-xs font-bold whitespace-nowrap transition-all cursor-pointer ${
              mobileDayFilter === idx
                ? "bg-emerald-600 text-white shadow-xs"
                : "bg-white border border-slate-200 text-slate-600"
            }`}
          >
            {day.dayShort} ({day.date.getDate()}/{day.date.getMonth() + 1})
          </button>
        ))}
      </div>

      {/* 1. TABLE MATRIX PHÂN CA THEO TUẦN */}
      <div className="bg-white rounded-2xl border border-slate-200/90 shadow-xs overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full border-collapse text-left text-xs min-w-[760px] lg:min-w-[950px]">
            {/* Header Columns: Ca làm + 7 Ngày trong tuần */}
            <thead>
              <tr className="bg-slate-50 border-b border-slate-200 text-slate-700 divide-x divide-slate-200">
                <th className="p-3.5 font-bold w-48 sm:w-56 sticky left-0 bg-slate-100 z-20 shadow-xs text-slate-900">
                  <div className="flex items-center gap-1.5">
                    <Coffee className="w-4 h-4 text-emerald-600" />
                    <span>Ca Làm Việc</span>
                  </div>
                </th>
                {visibleDays.map((day) => (
                  <th
                    key={day.dateStr}
                    className={`p-3 font-bold text-center min-w-[130px] lg:min-w-[140px] ${
                      day.isToday
                        ? "bg-emerald-50 text-emerald-950 font-extrabold"
                        : ""
                    }`}
                  >
                    <div className="flex flex-col items-center">
                      <div className="flex items-center gap-1">
                        <span className="text-xs">{day.dayName}</span>
                        {day.isToday && (
                          <span className="px-1.5 py-0.2 rounded bg-emerald-600 text-white text-[9px] font-bold">
                            Nay
                          </span>
                        )}
                      </div>
                      <span
                        className={`text-[11px] font-medium mt-0.5 ${
                          day.isToday
                            ? "text-emerald-700 font-bold"
                            : "text-slate-400"
                        }`}
                      >
                        {day.date.getDate()}/{day.date.getMonth() + 1}
                      </span>
                    </div>
                  </th>
                ))}
              </tr>
            </thead>

            {/* Rows: Danh sách các ca làm việc */}
            <tbody className="divide-y divide-slate-200">
              {shifts.map((shift) => (
                <tr
                  key={shift.id}
                  className="divide-x divide-slate-200 hover:bg-slate-50/40 transition-colors"
                >
                  {/* Cột cố định (Sticky): Tên ca, giờ bắt đầu/kết thúc, số người yêu cầu */}
                  <td className="p-3.5 sticky left-0 bg-white z-10 shadow-xs align-top">
                    <div className="space-y-1">
                      <div className="flex items-center gap-2">
                        <span
                          className="w-2.5 h-2.5 rounded-full shrink-0"
                          style={{
                            backgroundColor: shift.colorCode || "#10B981",
                          }}
                        />
                        <span className="font-extrabold text-slate-900 text-xs sm:text-sm">
                          {shift.name}
                        </span>
                      </div>

                      <div className="text-[11px] text-slate-500 flex items-center gap-1 pl-4.5">
                        <Clock className="w-3 h-3 text-slate-400 shrink-0" />
                        <span>
                          {formatTimeVN(shift.startTime)} –{" "}
                          {shift.isFlexibleEnd
                            ? "Linh hoạt"
                            : formatTimeVN(shift.plannedEndTime)}
                        </span>
                      </div>

                      <div className="pl-4.5 pt-0.5">
                        <span className="inline-flex items-center gap-1 text-[10px] text-slate-400 bg-slate-100 px-2 py-0.5 rounded-md font-semibold">
                          <Users className="w-3 h-3" />
                          Định mức: {shift.defaultEmployeesRequired || 1} NV
                        </span>
                      </div>
                    </div>
                  </td>

                  {/* Các ô (Cells) 7 Ngày trong tuần */}
                  {visibleDays.map((day) => {
                    const assignedList = weekSchedules.filter(
                      (s) =>
                        s.shiftDate === day.dateStr &&
                        s.shiftTemplateId === shift.id,
                    );
                    const required = shift.defaultEmployeesRequired || 1;
                    const isUnder = assignedList.length < required;

                    return (
                      <td
                        key={day.dateStr}
                        className={`p-2.5 align-top transition-colors ${
                          day.isToday ? "bg-emerald-50/30" : ""
                        }`}
                      >
                        <div className="flex flex-col h-full justify-between min-h-[95px] space-y-2">
                          {/* Trạng thái số lượng ca */}
                          <div className="flex items-center justify-between">
                            <span
                              className={`px-1.5 py-0.5 rounded text-[10px] font-bold ${
                                isUnder
                                  ? "bg-rose-100 text-rose-700"
                                  : "bg-emerald-100 text-emerald-800"
                              }`}
                              title={
                                isUnder
                                  ? "Thiếu nhân sự theo định mức"
                                  : "Đã đủ nhân sự"
                              }
                            >
                              {assignedList.length}/{required} NV
                            </span>

                            {isUnder && (
                              <span className="text-[10px] text-rose-600 font-semibold flex items-center gap-0.5">
                                <AlertTriangle className="w-3 h-3" />
                                Thiếu
                              </span>
                            )}
                          </div>

                          {/* Danh sách nhân viên trong ô ca */}
                          <div className="space-y-1.5 flex-1">
                            {assignedList.map((item) => {
                              const initial = getInitial(item.userName);
                              const avatarBg = getAvatarColor(initial);

                              return (
                                <div
                                  key={item.id}
                                  className="p-1.5 rounded-xl bg-white border border-slate-200/90 shadow-2xs flex items-center justify-between gap-1 group hover:border-slate-300"
                                >
                                  <div className="flex items-center gap-1.5 min-w-0">
                                    <div
                                      className={`w-5 h-5 rounded-full ${avatarBg} text-white font-bold text-[10px] flex items-center justify-center shrink-0`}
                                    >
                                      {initial}
                                    </div>
                                    <span className="font-semibold text-slate-800 text-[11px] truncate">
                                      {item.userName}
                                    </span>
                                  </div>

                                  <button
                                    onClick={() => setDeletingSchedule(item)}
                                    className="text-slate-300 hover:text-rose-600 p-0.5 rounded transition-colors cursor-pointer"
                                    title="Hủy ca làm của nhân viên"
                                  >
                                    <X className="w-3.5 h-3.5" />
                                  </button>
                                </div>
                              );
                            })}

                            {assignedList.length === 0 && (
                              <div className="py-2 text-center text-[10px] text-slate-400 italic">
                                Trống ca
                              </div>
                            )}
                          </div>

                          {/* Nút Thêm NV nhanh vào đúng ca và ngày này */}
                          <button
                            onClick={() =>
                              openAssignModal(day.dateStr, shift.id)
                            }
                            className="w-full py-1 rounded-lg border border-dashed border-slate-300 hover:border-emerald-500 hover:bg-emerald-50 text-[10px] font-bold text-slate-500 hover:text-emerald-700 flex items-center justify-center gap-1 transition-colors cursor-pointer"
                          >
                            <Plus className="w-3 h-3" />
                            <span>Thêm</span>
                          </button>
                        </div>
                      </td>
                    );
                  })}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* 2. TỔNG HỢP SỐ CA MỖI NHÂN VIÊN TRONG TUẦN */}
      <div className="bg-white rounded-2xl border border-slate-200/90 shadow-xs p-4 sm:p-5 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 border-b border-slate-100 pb-3">
          <div>
            <div className="flex items-center gap-2">
              <div className="w-7 h-7 rounded-lg bg-emerald-100 text-emerald-800 flex items-center justify-center font-bold text-xs">
                <Users className="w-4 h-4" />
              </div>
              <h3 className="text-sm sm:text-base font-bold text-slate-900">
                Tổng Hợp Số Ca Mỗi Người (Tuần Này)
              </h3>
            </div>
            <p className="text-xs text-slate-500 mt-1">
              Thống kê tổng số ca trong tuần của từng nhân viên để theo dõi phân
              bổ ca làm việc
            </p>
          </div>

          <div className="flex items-center gap-3">
            <span className="text-xs text-slate-500 bg-slate-100 px-3 py-1.5 rounded-xl font-medium">
              Trung bình:{" "}
              <strong className="text-emerald-700 font-bold">
                {avgShiftsPerEmp} ca / người
              </strong>
            </span>
          </div>
        </div>

        {/* Bảng chi tiết số ca cho Desktop / Tablet */}
        <div className="hidden sm:block overflow-x-auto">
          <table className="w-full text-xs text-left border-collapse">
            <thead>
              <tr className="bg-slate-50/80 text-slate-600 border-b border-slate-200 text-[11px] uppercase tracking-wider font-bold">
                <th className="py-3 px-4">Nhân Viên</th>
                <th className="py-3 px-4 text-center">Tổng Số Ca</th>
                <th className="py-3 px-4">Phân Bổ Theo Ca</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {employeeWeeklyStats.map((emp) => {
                const initial = getInitial(emp.fullName);
                const avatarBg = getAvatarColor(initial);

                return (
                  <tr
                    key={emp.id}
                    className="hover:bg-slate-50/60 transition-colors"
                  >
                    {/* Cột Nhân viên */}
                    <td className="py-3 px-4">
                      <div className="flex items-center gap-2.5">
                        <div
                          className={`w-8 h-8 rounded-full ${avatarBg} text-white font-bold text-xs flex items-center justify-center shrink-0 shadow-2xs`}
                        >
                          {initial}
                        </div>
                        <div>
                          <span className="font-bold text-slate-900 block text-xs sm:text-sm">
                            {emp.fullName}
                          </span>
                          <span className="text-[11px] text-slate-400">
                            {emp.phoneNumber}
                          </span>
                        </div>
                      </div>
                    </td>

                    {/* Cột Tổng số ca */}
                    <td className="py-3 px-4 text-center">
                      <span
                        className={`inline-flex items-center justify-center min-w-[70px] px-3 py-1.5 rounded-xl text-xs sm:text-sm font-black ${
                          emp.totalShifts === 0
                            ? "bg-rose-50 text-rose-700 border border-rose-200"
                            : emp.totalShifts >= 5
                              ? "bg-emerald-100 text-emerald-800"
                              : "bg-blue-100 text-blue-800"
                        }`}
                      >
                        {emp.totalShifts} ca
                      </span>
                    </td>

                    {/* Cột Phân bổ từng ca */}
                    <td className="py-3 px-4">
                      <div className="flex flex-wrap items-center gap-1.5">
                        {emp.shiftCounts.map((sc) => (
                          <span
                            key={sc.shiftId}
                            className={`px-2.5 py-1 rounded-lg text-xs font-semibold border ${
                              sc.count > 0
                                ? "bg-slate-50 text-slate-700 border-slate-200"
                                : "bg-slate-50/40 text-slate-300 border-dashed border-slate-200"
                            }`}
                          >
                            <span
                              className="inline-block w-2 h-2 rounded-full mr-1.5"
                              style={{
                                backgroundColor: sc.colorCode || "#10B981",
                              }}
                            />
                            {sc.shiftName}: <strong>{sc.count}</strong>
                          </span>
                        ))}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        {/* Thẻ Card tóm tắt số ca cho Mobile */}
        <div className="sm:hidden grid grid-cols-1 gap-2.5">
          {employeeWeeklyStats.map((emp) => {
            const initial = getInitial(emp.fullName);
            const avatarBg = getAvatarColor(initial);

            return (
              <div
                key={emp.id}
                className="p-3.5 bg-slate-50/80 rounded-2xl border border-slate-200/80 space-y-2 text-xs"
              >
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2.5">
                    <div
                      className={`w-7 h-7 rounded-full ${avatarBg} text-white font-bold text-xs flex items-center justify-center shrink-0`}
                    >
                      {initial}
                    </div>
                    <div>
                      <span className="font-bold text-slate-900 block text-xs">
                        {emp.fullName}
                      </span>
                      <span className="text-[10px] text-slate-400">
                        {emp.phoneNumber}
                      </span>
                    </div>
                  </div>

                  <span
                    className={`px-3 py-1 rounded-xl text-xs font-black ${
                      emp.totalShifts === 0
                        ? "bg-rose-100 text-rose-700"
                        : "bg-emerald-100 text-emerald-800"
                    }`}
                  >
                    {emp.totalShifts} ca
                  </span>
                </div>

                {/* Phân bổ theo ca */}
                <div className="flex flex-wrap gap-1.5 pt-1">
                  {emp.shiftCounts.map((sc) => (
                    <span
                      key={sc.shiftId}
                      className={`px-2 py-0.5 rounded-md text-[11px] font-medium border ${
                        sc.count > 0
                          ? "bg-white text-slate-700 border-slate-200"
                          : "bg-transparent text-slate-300 border-transparent"
                      }`}
                    >
                      {sc.shiftName}:{" "}
                      <strong
                        className={
                          sc.count > 0 ? "text-slate-900 font-bold" : ""
                        }
                      >
                        {sc.count}
                      </strong>
                    </span>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Modal Phân Công Ca */}
      {isAssignModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-xs animate-in fade-in">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100">
              <div>
                <h3 className="text-base font-bold text-slate-900">
                  Phân Công Ca Làm Việc
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Xếp nhân sự vào bảng lịch làm theo tuần
                </p>
              </div>
              <button
                onClick={() => setIsAssignModalOpen(false)}
                className="text-slate-400 hover:text-slate-600 p-1 cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={handleSubmit(onAssignEmployee)}
              className="mt-4 space-y-3.5 text-xs"
            >
              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Ngày làm việc:
                </label>
                <input
                  type="date"
                  {...register("shiftDate", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Ca làm việc:
                </label>
                <select
                  {...register("shiftTemplateId", { required: true })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                >
                  {shifts.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.name} ({s.startTime} -{" "}
                      {s.isFlexibleEnd ? "Linh hoạt" : s.plannedEndTime})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Chọn nhân viên:
                </label>
                <select
                  {...register("userId", {
                    required: "Vui lòng chọn nhân viên",
                  })}
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                >
                  <option value="">-- Chọn nhân viên quán --</option>
                  {employees.map((e) => (
                    <option key={e.id} value={e.id}>
                      {e.fullName} ({e.phoneNumber})
                    </option>
                  ))}
                </select>
              </div>

              {/* Cảnh báo trùng lịch ca trong ngày */}
              {conflictWarning && (
                <div className="p-2.5 rounded-xl bg-amber-50 border border-amber-200 text-amber-800 text-[11px] flex items-start gap-1.5">
                  <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
                  <div>
                    <span className="font-bold">Lưu ý trùng lịch: </span>
                    Nhân viên này đã có lịch ở{" "}
                    <strong>{conflictWarning.shiftName}</strong> trong ngày{" "}
                    {formatDateVN(selectedDate)}.
                  </div>
                </div>
              )}

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Ghi chú phân công (tùy chọn):
                </label>
                <input
                  type="text"
                  {...register("note")}
                  placeholder="Ghi chú bổ sung cho ca (không bắt buộc)"
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setIsAssignModalOpen(false)}
                  className="px-4 py-2.5 rounded-xl font-semibold text-slate-600 hover:bg-slate-100 cursor-pointer"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold shadow-xs cursor-pointer"
                >
                  Lưu phân công
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Confirm Delete Schedule */}
      <ConfirmDialog
        isOpen={!!deletingSchedule}
        title="Xóa phân công ca làm?"
        message={`Hủy lịch làm của nhân viên ${deletingSchedule?.userName} trong ca ${deletingSchedule?.shiftName} ngày ${formatDateVN(deletingSchedule?.shiftDate)}?`}
        confirmText="Hủy lịch"
        isDanger={true}
        onConfirm={handleDeleteSchedule}
        onCancel={() => setDeletingSchedule(null)}
      />

      {/* Modal Import Lịch Làm Bằng AI từ Ảnh */}
      <AIImageScheduleModal
        isOpen={isAIModalOpen}
        onClose={() => setIsAIModalOpen(false)}
        currentWeekStart={currentWeekStart}
        onScheduleApplied={loadData}
      />
    </div>
  );
};

export default ScheduleManagement;
