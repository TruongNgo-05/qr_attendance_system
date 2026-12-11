import React, { useState, useEffect } from "react";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";
import {
  payrollApi,
  leaveApi,
  scheduleApi,
  shiftExchangeApi,
  shiftReplacementApi,
  employeeApi,
} from "../../services/api";
import StatusBadge from "../../components/common/StatusBadge";
import { formatCurrency } from "../../utils/formatters";
const card = "bg-white border border-slate-200 rounded-2xl p-5";
const button =
  "bg-emerald-600 text-white px-4 py-2 rounded-lg text-sm disabled:opacity-50";
const input = "block w-full border border-slate-200 rounded-lg p-3 mt-2";
export function PayrollPage() {
  const { isAdmin } = useAuth(),
    toast = useToast();
  const [mode, setMode] = useState("month"),
    [day, setDay] = useState(new Date().toLocaleDateString("en-CA")),
    [rows, setRows] = useState(null),
    [edit, setEdit] = useState(null),
    [busy, setBusy] = useState(false);
  const d = new Date(day + "T12:00:00"),
    fmt = (x) => x.toLocaleDateString("en-CA");
  let from = day,
    to = day;
  if (mode === "month") {
    from = fmt(new Date(d.getFullYear(), d.getMonth(), 1));
    to = fmt(new Date(d.getFullYear(), d.getMonth() + 1, 0));
  }
  if (mode === "week") {
    d.setDate(d.getDate() - ((d.getDay() + 6) % 7));
    from = fmt(d);
    d.setDate(d.getDate() + 6);
    to = fmt(d);
  }
  async function load() {
    try {
      setRows(await payrollApi.get(from, to));
    } catch (e) {
      toast.error(e.message);
    }
  }
  useEffect(() => {
    load();
  }, [from, to]);
  async function save(e) {
    e.preventDefault();
    setBusy(true);
    const v = Object.fromEntries(new FormData(e.currentTarget));
    try {
      await payrollApi.adjust({
        userId: edit.userId,
        month: from,
        allowance: Number(v.allowance),
        deduction: Number(v.deduction),
        notes: v.notes,
      });
      setEdit(null);
      await load();
      toast.success("Đã lưu điều chỉnh");
    } catch (e) {
      toast.error(e.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="space-y-5">
      <div className="flex justify-between flex-wrap gap-3">
        <h2 className="font-bold text-xl">Bảng công & tiền lương</h2>
        <button
          className={button}
          onClick={() =>
            payrollApi.export(from, to).catch((e) => toast.error(e.message))
          }
        >
          Xuất CSV
        </button>
      </div>
      <div className={card + " flex flex-wrap gap-3 text-sm"}>
        <select
          aria-label="Kỳ lương"
          value={mode}
          onChange={(e) => setMode(e.target.value)}
          className="border p-2 rounded-lg"
        >
          <option value="month">Theo tháng</option>
          <option value="week">Theo tuần</option>
          <option value="day">Theo ngày</option>
        </select>
        <input
          aria-label="Ngày xem lương"
          className="border p-2 rounded-lg"
          type="date"
          value={day}
          onChange={(e) => e.target.value && setDay(e.target.value)}
        />
        <span className="text-xs self-center text-slate-500">
          {from} → {to}
        </span>
      </div>
      <div className={card + " overflow-x-auto"}>
        <table className="w-full text-xs whitespace-nowrap text-left">
          <thead>
            <tr>
              {[
                "Nhân viên",
                "Ca / giờ",
                "Muộn / sớm",
                "Lương cơ bản",
                "Phụ cấp",
                "Thưởng vào lương",
                "Đã chi từ két",
                "Khấu trừ",
                "Thực nhận",
                "",
              ].map((x, i) => (
                <th key={i} className="p-3 text-slate-500">
                  {x}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows?.map((x) => (
              <tr className="border-t border-slate-100" key={x.userId}>
                <td className="p-3 font-semibold">
                  {x.fullName}
                </td>
                <td className="p-3">
                  {x.completedShifts} / {Number(x.hours).toFixed(2)}h
                  {x.openShifts > 0 && (
                    <small className="block text-amber-600">
                      {x.openShifts} ca chưa ra
                    </small>
                  )}
                </td>
                <td className="p-3">
                  {x.lateCount} / {x.earlyCount}
                </td>
                {["baseSalary", "manualAllowance", "monthlyBonus", "cashBonusPaid", "deduction", "totalSalary"].map(
                  (k) => (
                    <td
                      key={k}
                      className={
                        "p-3 " +
                        (k === "totalSalary"
                          ? "text-emerald-700 font-bold"
                          : "")
                      }
                    >
                      {formatCurrency(x[k])}
                    </td>
                  ),
                )}
                <td className="p-3">
                  {isAdmin && mode === "month" && (
                    <button onClick={() => setEdit({...x,allowance:x.manualAllowance ?? x.allowance})} className="underline">
                      Điều chỉnh
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {!rows && <p className="p-8 text-center text-slate-400">Đang tải…</p>}
      </div>
      <p className="text-xs text-slate-500 leading-6">
        Lương = tổng (giờ thực tế × đơn giá đã lưu × hệ số ca) + phụ cấp − khấu
        trừ. Chỉ công đã ra ca được tính lương. Phụ cấp/khấu trừ áp dụng cho kỳ
        trọn tháng. Thưởng lấy từ két đã chi ngay, không cộng lại vào thực nhận.
      </p>
      {edit && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label="Điều chỉnh lương"
          className="fixed inset-0 z-50 bg-black/50 flex justify-center items-center p-4"
        >
          <form onSubmit={save} className={card + " w-full max-w-md space-y-4"}>
            <h3 className="font-bold">{edit.fullName} · điều chỉnh tháng</h3>
            {["allowance", "deduction"].map((k, i) => (
              <label key={k} className="block text-xs">
                {i ? "Khấu trừ" : "Phụ cấp"} (VNĐ)
                <input
                  className={input}
                  type="number"
                  min="0"
                  max="1000000000"
                  required
                  name={k}
                  defaultValue={edit[k]}
                />
              </label>
            ))}
            <label className="block text-xs">
              Ghi chú
              <textarea
                className={input}
                name="notes"
                defaultValue={edit.notes}
                maxLength={1000}
              />
            </label>
            <div className="flex gap-3 justify-end">
              <button type="button" onClick={() => setEdit(null)}>
                Hủy
              </button>
              <button disabled={busy} className={button}>
                Lưu
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
export function LeavePage() {
  const { user } = useAuth(),
    toast = useToast();
  const [rows, setRows] = useState([]),
    [shifts, setShifts] = useState([]),
    [busy, setBusy] = useState(false);
  async function load() {
    try {
      setRows(await leaveApi.getAll());
      setShifts(await scheduleApi.getAll({ userId: user.id }));
    } catch (e) {
      toast.error(e.message);
    }
  }
  useEffect(() => {
    load();
  }, []);
  async function save(e) {
    e.preventDefault();
    const form = e.currentTarget,
      v = Object.fromEntries(new FormData(form));
    setBusy(true);
    try {
      await leaveApi.create({
        assignmentId: Number(v.assignmentId),
        reason: v.reason,
      });
      toast.success("Đã gửi đơn");
      form.reset();
      await load();
    } catch (e) {
      toast.error(e.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="space-y-5">
      <h2 className="text-xl font-bold">Xin nghỉ ca làm</h2>
      <form onSubmit={save} className={card + " space-y-4"}>
        <label className="text-xs block">
          Ca của bạn
          <select className={input} required name="assignmentId">
            <option value="">Chọn ca chưa bắt đầu</option>
            {shifts
              .filter(
                (x) =>
                  x.status === "SCHEDULED" &&
                  new Date(`${x.shiftDate}T${x.startTime}`) > new Date(),
              )
              .map((x) => (
                <option key={x.id} value={x.id}>
                  {x.shiftDate} · {x.shiftName}
                </option>
              ))}
          </select>
        </label>
        <label className="block text-xs">
          Lý do
          <textarea
            required
            maxLength={1000}
            rows="3"
            name="reason"
            className={input}
          />
        </label>
        <button disabled={busy} className={button}>
          Gửi admin
        </button>
        <p className="text-xs text-slate-400">
          Khi duyệt, ca được hủy và lịch cảnh báo thiếu người để bố trí nhân sự
          thay.
        </p>
      </form>
      {rows
        .filter((x) => x.userId === user.id)
        .map((x) => (
          <div key={x.id} className={card + " text-xs"}>
            <div className="flex justify-between gap-3">
              <strong>Ca #{x.assignmentId}</strong>
              <StatusBadge status={x.status} />
            </div>
            <p className="text-slate-500 mt-3">{x.reason}</p>
          </div>
        ))}
    </div>
  );
}
export function ApprovalPage() {
  const toast = useToast();
  const [data, setData] = useState(null),
    [busy, setBusy] = useState(false);
  async function load() {
    try {
      const [leave, people] = await Promise.all([
        leaveApi.getAll(),
        employeeApi.getAll(),
      ]);
      setData({ leave, people });
    } catch (e) {
      toast.error(e.message);
    }
  }
  useEffect(() => {
    load();
  }, []);
  async function decide(kind, id, yes) {
    setBusy(true);
    try {
      await {
        exchange: shiftExchangeApi,
        replacement: shiftReplacementApi,
        leave: leaveApi,
      }[kind].approve(id, yes);
      await load();
      toast.success("Đã xử lý yêu cầu");
    } catch (e) {
      toast.error(e.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="space-y-5">
      <h2 className="text-xl font-bold">Đơn nghỉ của nhân viên</h2>
      <p className="text-xs text-slate-500">
        Đổi ca và làm thay do nhân viên tự phản hồi, không cần admin duyệt.
      </p>
      {["leave"].map((kind, i) => (
        <section key={kind} className={card}>
          <h3 className="font-bold mb-4">
            {"Xin nghỉ"}
          </h3>
          {data?.[kind]?.map((x) => (
            <div
              key={x.id}
              className="flex flex-wrap items-center gap-3 border-t border-slate-100 py-4 text-xs"
            >
              <div className="flex-1 min-w-40">
                <strong>
                  {x.requesterName ||
                    data.people.find((p) => p.id === x.userId)?.fullName}
                </strong>
                <p className="text-slate-500 my-2">
                  {x.reason || x.requesterReason}
                </p>
                <span className="text-slate-400">
                  {x.requesterShiftInfo ||
                    x.shiftInfo ||
                    "Ca #" + x.assignmentId}
                </span>
              </div>
              <StatusBadge status={x.status} />
              {x.status ===
                (kind === "leave" ? "PENDING" : "PENDING_ADMIN") && (
                <div className="flex gap-2">
                  <button
                    disabled={busy}
                    onClick={() => decide(kind, x.id, false)}
                    className="border rounded-lg px-3 py-2"
                  >
                    Từ chối
                  </button>
                  <button
                    disabled={busy}
                    onClick={() => decide(kind, x.id, true)}
                    className={button}
                  >
                    Duyệt
                  </button>
                </div>
              )}
            </div>
          ))}
          {data && !data[kind].length && (
            <p className="text-center text-xs text-slate-400 py-6">
              Chưa có yêu cầu.
            </p>
          )}
        </section>
      ))}
    </div>
  );
}
