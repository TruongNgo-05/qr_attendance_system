import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";
import { useToast } from "../../context/ToastContext";
import { attendanceApi, employeeApi, scheduleApi, handoverApi, shiftExchangeApi, shiftReplacementApi } from "../../services/api";

const field = "w-full rounded-xl border border-stone-200 bg-white p-3 text-sm";
export default function PeerRequestsPage() {
  const { user } = useAuth(), toast = useToast();
  const [data,setData]=useState(null), [mode,setMode]=useState("HANDOVER"), [target,setTarget]=useState(""), [own,setOwn]=useState(""), [other,setOther]=useState(""), [reason,setReason]=useState(""), [busy,setBusy]=useState(false);
  async function load() {
    try {
      const [status,people,schedules,replacements,exchanges]=await Promise.all([attendanceApi.getMyStatus(),employeeApi.getAll(),scheduleApi.getAll(),shiftReplacementApi.getMyReplacements(),shiftExchangeApi.getMyExchanges()]);
      setData({status,people:people.filter(x=>x.id!==user.id && x.isActive && x.role==="EMPLOYEE"),schedules:schedules.filter(x=>x.status==="SCHEDULED" && new Date(`${x.shiftDate}T${x.startTime}+07:00`)>new Date()),
        requests:[...replacements.map(x=>({...x,kind:"replacement",recipient:x.replacementUserId})),...exchanges.map(x=>({...x,kind:"exchange",recipient:x.targetEmployeeId ?? x.targetUserId}))].sort((a,b)=>String(b.createdAt).localeCompare(String(a.createdAt))) });
    } catch(e) { toast.error(e.message); }
  }
  useEffect(()=>{load();const timer=setInterval(load,20000);window.addEventListener("focus",load);return()=>{clearInterval(timer);window.removeEventListener("focus",load);};},[user.id]);
  async function create(e) {
    e.preventDefault();setBusy(true);
    try {
      if(mode==="HANDOVER") await handoverApi.create({replacementUserId:Number(target),reason});
      else if(mode==="REPLACEMENT") await shiftReplacementApi.create({assignmentId:Number(own),replacementUserId:Number(target),reason});
      else await shiftExchangeApi.create({requesterAssignmentId:Number(own),targetEmployeeId:Number(target),targetAssignmentId:Number(other),requesterReason:reason});
      setReason("");toast.success("Đã gửi yêu cầu tới đồng nghiệp");await load();
    } catch(e) { toast.error(e.message); } finally {setBusy(false);}
  }
  async function respond(x,yes) {
    setBusy(true);
    try { await (x.kind==="exchange"?shiftExchangeApi:shiftReplacementApi).respond(x.id,yes?"ACCEPT":"REJECT");toast.success(yes ? (x.handover ? "Đã đồng ý. Quét QR tại quán để nhận ca." : "Đã đồng ý, lịch đã cập nhật.") : "Đã từ chối");await load(); }
    catch(e){toast.error(e.message);}finally{setBusy(false);}
  }
  const slot = x => `${x.shiftDate} · ${x.shiftName} · ${x.startTime?.slice(0,5)}–${x.plannedEndTime?.slice(0,5)}`;
  if(!data)return <p className="text-sm text-stone-500">Đang tải yêu cầu…</p>;
  return <div className="space-y-4">
    <h2 className="text-lg font-bold">Đổi ca &amp; Nhờ làm thay</h2>
    <p className="text-sm text-stone-500">Hai nhân viên tự gửi và phản hồi, không qua admin. Công bàn giao chỉ chuyển khi người nhận xác nhận QR tại quán.</p>
    <form onSubmit={create} className="space-y-3 rounded-2xl border border-stone-200 bg-white p-4">
      <label className="block text-xs font-bold">Loại yêu cầu<select className={field+" mt-1"} value={mode} onChange={e=>setMode(e.target.value)}><option value="HANDOVER">Nhờ làm tiếp phần ca đang làm</option><option value="REPLACEMENT">Nhờ làm thay toàn ca sắp tới</option><option value="EXCHANGE">Đổi ca sắp tới với đồng nghiệp</option></select></label>
      {mode==="HANDOVER" ? <p className="rounded-xl bg-emerald-50 p-3 text-sm text-emerald-800">{data.status.hasActiveAttendance ? "Bạn tiếp tục được tính công cho đến lúc người nhận quét QR bàn giao." : "Bạn cần đang chấm công trong ca để nhờ làm tiếp."}</p> : <label className="block text-xs font-bold">Ca của bạn<select required className={field+" mt-1"} value={own} onChange={e=>setOwn(e.target.value)}><option value="">Chọn ca</option>{data.schedules.filter(x=>x.userId===user.id).map(x=><option key={x.id} value={x.id}>{slot(x)}</option>)}</select></label>}
      <label className="block text-xs font-bold">Đồng nghiệp<select required className={field+" mt-1"} value={target} onChange={e=>{setTarget(e.target.value);setOther("");}}><option value="">Chọn người nhận</option>{data.people.map(x=><option key={x.id} value={x.id}>{x.fullName}</option>)}</select></label>
      {mode==="EXCHANGE" && <label className="block text-xs font-bold">Ca đổi lại<select required className={field+" mt-1"} value={other} onChange={e=>setOther(e.target.value)}><option value="">Chọn ca của đồng nghiệp</option>{data.schedules.filter(x=>x.userId===Number(target)).map(x=><option key={x.id} value={x.id}>{slot(x)}</option>)}</select></label>}
      <label className="block text-xs font-bold">Lý do<textarea required maxLength={255} className={field+" mt-1"} value={reason} onChange={e=>setReason(e.target.value)} placeholder="Ví dụ: bận đột xuất, nhờ làm tiếp phần ca còn lại" /></label>
      <button disabled={busy || mode==="HANDOVER"&&!data.status.hasActiveAttendance} className="w-full rounded-xl bg-emerald-700 py-3 font-bold text-white disabled:opacity-40">Gửi cho đồng nghiệp</button>
    </form>
    <h3 className="font-bold">Yêu cầu của bạn</h3>
    {data.requests.length===0 && <p className="text-sm text-stone-400">Chưa có yêu cầu.</p>}
    {data.requests.map(x=><section key={x.kind+x.id} className="space-y-2 rounded-2xl border border-stone-200 bg-white p-4 text-sm">
      <p className="font-bold">{x.handover ? "Làm tiếp nửa ca còn lại" : x.kind==="exchange" ? "Đổi ca" : "Làm thay toàn ca"}</p>
      <p>{x.requesterName} → {x.replacementUserName || x.targetEmployeeName || x.targetUserName}</p><p className="text-xs text-stone-500">{x.shiftInfo || x.requesterShiftInfo || x.shiftName} · {x.reason || x.requesterReason}</p>
      <p className="text-xs font-semibold text-emerald-700">{x.completedAt ? "Đã bàn giao và tách công" : x.status==="APPROVED" ? (x.handover?"Đã đồng ý · Chờ nhận tại quán":"Đã đồng ý · Lịch đã cập nhật") : x.status==="PENDING_PARTNER" ? "Chờ đồng nghiệp phản hồi" : "Đã từ chối / kết thúc"}</p>
      {x.recipient===user.id && x.status==="PENDING_PARTNER" && <div className="flex gap-2"><button disabled={busy} onClick={()=>respond(x,false)} className="flex-1 rounded-xl border p-3">Từ chối</button><button disabled={busy} onClick={()=>respond(x,true)} className="flex-1 rounded-xl bg-emerald-700 p-3 text-white">Đồng ý</button></div>}
      {x.recipient===user.id && x.handover && x.status==="APPROVED" && !x.completedAt && <Link to={`/employee/attendance?handover=${x.id}&scan=1`} className="block rounded-xl bg-emerald-700 p-3 text-center font-bold text-white">Quét QR để nhận phần ca còn lại</Link>}
    </section>)}
  </div>;
}
