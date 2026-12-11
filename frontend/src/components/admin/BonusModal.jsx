import React, { useState } from "react";
import { bonusApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
export default function BonusModal({ attendance, onClose, onSaved }) {
 const toast=useToast();
 const [amount,setAmount]=useState("50000"),[mode,setMode]=useState("PAYROLL"),[month,setMonth]=useState(attendance.workDate.slice(0,7)),[reason,setReason]=useState("Đông khách"),[paid,setPaid]=useState(false),[busy,setBusy]=useState(false);
 const [key]=useState(()=>globalThis.crypto?.randomUUID?.() || `${Date.now()}-${Math.random().toString(36).slice(2)}`);
 async function save(e){e.preventDefault();if(busy)return;setBusy(true);try{
  await bonusApi.grant({attendanceId:attendance.id,amount:Number(amount),paymentMode:mode,payrollMonth:mode==="PAYROLL"?month+"-01":null,reason,requestKey:key});
  toast.success(mode==="CASH"?"Đã ghi chi thưởng từ két, không cộng lại vào lương":"Đã cộng thưởng vào lương tháng");await onSaved();onClose();
 }catch(e){toast.error(e.message);}finally{setBusy(false);}}
 return <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"><form role="dialog" aria-modal="true" aria-label="Thưởng tiền nhân viên" onSubmit={save} className="max-h-[90dvh] w-full max-w-md space-y-4 overflow-y-auto rounded-3xl bg-white p-5">
  <h2 className="text-lg font-bold">Thưởng tiền · {attendance.userName}</h2><p className="text-xs text-slate-500">Ca {attendance.shiftName} · {attendance.workDate}</p>
  <label className="block text-sm font-semibold">Số tiền (VNĐ)<input required min="1" max="100000000" step="1" type="number" value={amount} onChange={e=>setAmount(e.target.value)} className="mt-1 w-full rounded-xl border p-3"/></label>
  <fieldset className="space-y-2"><legend className="mb-2 text-sm font-bold">Cách thưởng</legend>
   <label className={`block rounded-xl border p-3 text-sm ${mode==="CASH"?"border-amber-600 bg-amber-50":""}`}><input type="radio" name="reward-mode" checked={mode==="CASH"} onChange={()=>setMode("CASH")}/> <strong>Lấy trong két</strong><small className="mt-1 block text-slate-500">Chi ngay từ doanh thu/két. Không cộng lại vào lương.</small></label>
   <label className={`block rounded-xl border p-3 text-sm ${mode==="PAYROLL"?"border-emerald-600 bg-emerald-50":""}`}><input type="radio" name="reward-mode" checked={mode==="PAYROLL"} onChange={()=>setMode("PAYROLL")}/> <strong>Cộng vào lương tháng</strong><small className="mt-1 block text-slate-500">Ghi vào kỳ lương đã chọn, chưa chi từ két.</small></label>
  </fieldset>
  {mode==="PAYROLL"?<label className="block text-sm font-semibold">Tháng trả thưởng<input type="month" required value={month} onChange={e=>setMonth(e.target.value)} className="mt-1 w-full rounded-xl border p-3"/></label>:<label className="flex gap-2 text-sm"><input type="checkbox" required checked={paid} onChange={e=>setPaid(e.target.checked)}/>Xác nhận đã chi tiền thưởng từ két cho nhân viên.</label>}
  <label className="block text-sm font-semibold">Lý do<textarea required maxLength={500} value={reason} onChange={e=>setReason(e.target.value)} className="mt-1 w-full rounded-xl border p-3"/></label>
  <div className="flex gap-2"><button type="button" disabled={busy} onClick={onClose} className="flex-1 rounded-xl border p-3">Hủy</button><button disabled={busy} className="flex-1 rounded-xl bg-emerald-700 p-3 font-bold text-white disabled:opacity-50">{busy?"Đang ghi…":mode==="CASH"?"Ghi chi từ két":"Cộng thưởng lương"}</button></div>
 </form></div>;
}
