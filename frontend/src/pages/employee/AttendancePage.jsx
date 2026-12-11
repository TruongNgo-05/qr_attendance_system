import React, { useEffect, useRef, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";
import { useToast } from "../../context/ToastContext";
import { attendanceApi, handoverApi } from "../../services/api";
import { getLocation } from "../../utils/geolocation";
import QRScanner from "../../components/attendance/QRScanner";
import LiveTimer from "../../components/attendance/LiveTimer";
import { ScanLine, RefreshCw, MapPin } from "lucide-react";

export default function AttendancePage() {
 const {user}=useAuth(),toast=useToast(),route=useLocation();
 const [data,setData]=useState(null),[ready,setReady]=useState([]),[selected,setSelected]=useState(""),[scan,setScan]=useState(false),[token,setToken]=useState(""),[busy,setBusy]=useState(false),[error,setError]=useState("");
 const handled=useRef(null);
 async function load(){try{
  const [status,requests]=await Promise.all([attendanceApi.getMyStatus(),handoverApi.mine()]);
  const incoming=requests.filter(x=>x.replacementUserId===user.id && x.status==="APPROVED" && !x.completedAt);
  setData(status);setReady(incoming);setError("");
  setSelected(v=>{
   const requested=new URLSearchParams(route.search).get("handover");
   if(requested && incoming.some(x=>String(x.id)===requested))return "handover:"+requested;
   if(status.todayAssignments?.some(x=>String(x.id)===v)||incoming.some(x=>"handover:"+x.id===v))return v;
   return String(status.todayAssignment?.id || status.todayAssignments?.[0]?.id || (incoming[0]?"handover:"+incoming[0].id:""));
  });
 }catch(e){setError(e.message);}}
 useEffect(()=>{load();window.addEventListener("focus",load);const timer=setInterval(load,20000);return()=>{clearInterval(timer);window.removeEventListener("focus",load);};},[route.search]);
 useEffect(()=>{
  const request=route.state?.scanRequest || (new URLSearchParams(route.search).get("scan") ? route.key : null);
  if(!request || !data || handled.current===request)return;
  handled.current=request;
  if(data.hasActiveAttendance || selected)setScan(true);else toast.error("Bạn chưa có ca được phân hoặc ca bàn giao để chấm công.");
 },[data,selected,route.state,route.key,route.search]);
 async function punch(){
  if(busy)return;setBusy(true);setError("");
  try{
   const proof=await getLocation();
   if(data.hasActiveAttendance)await attendanceApi.checkOut(user.id,data.currentAttendance.id,"QR + GPS ra ca",token,proof);
   else if(selected.startsWith("handover:"))await handoverApi.finish(Number(selected.split(":")[1]),token,proof);
   else await attendanceApi.checkIn(user.id,{shiftAssignmentId:Number(selected),qrCode:token,...proof});
   setToken("");toast.success("Đã ghi nhận chấm công");await load();
  }catch(e){setError(e.message);toast.error(e.message);setToken("");}finally{setBusy(false);}
 }
 if(!data)return <p className="text-sm text-stone-500">{error||"Đang tải ca làm…"}<button className="ml-3 underline" onClick={load}>Thử lại</button></p>;
 return <div className="space-y-4">
  <div className="flex items-center justify-between"><h2 className="text-lg font-bold">Chấm công tại quán</h2><button onClick={load} aria-label="Làm mới"><RefreshCw size={18}/></button></div>
  {error&&<p role="alert" className="rounded-2xl bg-rose-50 p-4 text-sm text-rose-700">{error}</p>}
  {data.hasActiveAttendance ? <section className="space-y-3 rounded-2xl bg-emerald-800 p-5 text-white"><p className="text-sm">Bạn đang trong ca · {data.currentAttendance.shiftName}</p><LiveTimer startTime={data.currentAttendance.checkInTime}/><Link to="/employee/requests" className="block rounded-xl bg-white/15 p-3 text-center text-sm font-semibold">Bận đột xuất? Nhờ đồng nghiệp làm tiếp</Link></section> : <label className="block rounded-2xl border bg-white p-4 text-sm font-bold">Chọn ca vào làm<select className="mt-2 w-full rounded-xl border border-stone-200 p-3 font-normal" value={selected} onChange={e=>{setSelected(e.target.value);setToken("");}}><option value="">Chọn ca</option>{data.todayAssignments?.map(x=><option value={String(x.id)} key={x.id}>{x.shiftName} · {x.startTime}–{x.plannedEndTime}</option>)}{ready.map(x=><option key={"handover:"+x.id} value={"handover:"+x.id}>Nhận phần ca còn lại của {x.requesterName}</option>)}</select></label>}
  <section className="space-y-4 rounded-3xl border border-stone-200 bg-white p-6 text-center shadow-sm">
   <ScanLine size={64} className="mx-auto text-emerald-700"/>
   <h3 className="text-lg font-bold">{data.hasActiveAttendance?"Quét mã để ra ca":selected.startsWith("handover:")?"Quét mã để nhận bàn giao":"Quét mã để vào ca"}</h3>
   <p className="text-sm text-stone-500">Số điện thoại đã điền: {user.phoneNumber}</p>
   <button disabled={busy||!data.hasActiveAttendance&&!selected} onClick={()=>setScan(true)} className="w-full rounded-2xl bg-emerald-700 py-4 font-bold text-white disabled:opacity-40">{token?"Quét lại mã":"Mở camera quét QR"}</button>
   {token&&<button disabled={busy} onClick={punch} className="w-full rounded-2xl bg-stone-900 py-4 font-bold text-white disabled:opacity-50">{busy?"Đang lấy GPS / ghi nhận…":selected.startsWith("handover:")&&!data.hasActiveAttendance?"Xác nhận nhận ca, chốt công đồng nghiệp":"Xác nhận chấm công"}</button>}
   <p className="flex gap-2 text-left text-xs leading-5 text-stone-500"><MapPin size={17} className="shrink-0"/>Đứng trong bán kính 5m từ tâm quán, bật GPS chính xác. Cùng một mã QR để vào và ra ca.</p>
  </section>
  {scan&&<QRScanner onClose={()=>setScan(false)} onRead={value=>{setToken(value);setScan(false);}}/>}
 </div>;
}
