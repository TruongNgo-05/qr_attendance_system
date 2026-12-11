import React, { useCallback, useEffect, useState } from "react";
import { CalendarDays, Check, LoaderCircle } from "lucide-react";
import { shiftApi, shiftRegistrationApi } from "../../services/api";

const dateVN = (iso) => new Date(`${iso}T12:00:00+07:00`).toLocaleDateString("vi-VN", { timeZone: "Asia/Ho_Chi_Minh", day: "2-digit", month: "2-digit" });
function daysOfWeek(start) {
  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(`${start}T00:00:00Z`);
    date.setUTCDate(date.getUTCDate() + index);
    return { date: date.toISOString().slice(0, 10), label: index === 6 ? "Chủ Nhật" : `Thứ ${index + 2}` };
  });
}

export default function ShiftRegistrationPage() {
  const [week, setWeek] = useState(null);
  const [shifts, setShifts] = useState([]);
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const load = useCallback(async () => {
    try {
      const window = await shiftRegistrationApi.getWindow();
      const [templates, registrations] = await Promise.all([
        shiftApi.getAll(), shiftRegistrationApi.getAll({ fromDate: window.weekStart, toDate: window.weekEnd }),
      ]);
      setWeek(window); setShifts(templates.filter(x => x.isActive !== false && x.active !== false)); setRows(registrations); setError("");
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => {
    load();
    window.addEventListener("focus", load);
    const timer = setInterval(load, 60000);
    return () => { window.removeEventListener("focus", load); clearInterval(timer); };
  }, [load]);
  async function toggle(date, shift) {
    if (busy) return;
    setBusy(true);
    try { await shiftRegistrationApi.toggle({ shiftDate: date, shiftTemplateId: shift.id }); await load(); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  return <div className="space-y-4">
    <div className="flex items-center gap-2"><CalendarDays className="text-emerald-700" size={22} /><h2 className="text-lg font-bold text-stone-800">Đăng ký ca tuần sau</h2></div>
    <p className="text-sm text-stone-500">Chọn các ca bạn có thể làm. Admin sẽ xem đăng ký và chốt lịch.</p>
    {error && <p role="alert" className="rounded-2xl bg-rose-50 p-3 text-sm text-rose-700">{error}</p>}
    {loading && <p className="flex items-center gap-2 text-sm text-stone-500"><LoaderCircle className="animate-spin" size={16} />Đang tải tuần đăng ký…</p>}
    {week && <>
      <div className="rounded-2xl bg-emerald-800 p-4 text-white"><p className="font-bold">{dateVN(week.weekStart)} – {dateVN(week.weekEnd)}</p><p className="mt-1 text-xs text-emerald-100">Đã chọn {rows.length} ca · Có thể chọn lại để hủy trước khi tuần mới bắt đầu.</p></div>
      {shifts.length === 0 && <p className="rounded-2xl bg-white p-4 text-sm text-stone-500">Chưa có mẫu ca hoạt động. Liên hệ admin.</p>}
      {daysOfWeek(week.weekStart).map(day => <section key={day.date} className="rounded-2xl border border-stone-100 bg-white p-4 shadow-sm">
        <h3 className="mb-3 text-sm font-bold text-stone-800">{day.label} <span className="font-normal text-stone-400">{dateVN(day.date)}</span></h3>
        <div className="grid gap-2">{shifts.map(shift => {
          const selected = rows.some(r => r.shiftDate === day.date && Number(r.shiftTemplateId) === Number(shift.id));
          return <button key={shift.id} type="button" aria-pressed={selected} disabled={busy} onClick={() => toggle(day.date, shift)} className={`flex min-h-14 items-center justify-between gap-3 rounded-xl border p-3 text-left transition-colors disabled:opacity-60 ${selected ? "border-emerald-600 bg-emerald-50 text-emerald-900" : "border-stone-200 text-stone-700"}`}>
            <span><strong className="block text-sm">{shift.name || shift.shiftName}</strong><span className="text-xs opacity-70">{shift.startTime?.slice(0, 5)} – {(shift.plannedEndTime || shift.endTime)?.slice(0, 5) || "Linh hoạt"}</span></span>
            <span className={`grid h-6 w-6 place-items-center rounded-full border ${selected ? "border-emerald-700 bg-emerald-700 text-white" : "border-stone-300"}`}>{selected && <Check size={16} />}</span>
          </button>;
        })}</div>
      </section>)}
      <p className="pb-2 text-xs leading-5 text-stone-500">Mỗi Thứ Hai, màn hình tự chuyển sang tuần đăng ký tiếp theo. Đăng ký của tuần đã kết thúc được xóa; lịch đã phân và công đã làm vẫn được lưu.</p>
    </>}
  </div>;
}
