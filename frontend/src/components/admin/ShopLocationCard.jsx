import React, { useEffect, useRef, useState } from "react";
import { shopLocationApi } from "../../services/api";
import { getLocation } from "../../utils/geolocation";
import { useToast } from "../../context/ToastContext";

export function parseGoogleLocation(value) {
 const text=value.trim();
 const patterns=[/!3d(-?\d+(?:\.\d+)?)!4d(-?\d+(?:\.\d+)?)/,/[?&](?:q|query|ll)=(-?\d+(?:\.\d+)?)[,% ]+(-?\d+(?:\.\d+)?)/,/@(-?\d+(?:\.\d+)?),(-?\d+(?:\.\d+)?)/,/^\s*(-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)\s*$/];
 let decoded=text;try{decoded=decodeURIComponent(text);}catch{}
 for(const pattern of patterns){const match=decoded.match(pattern);if(match){const latitude=Number(match[1]),longitude=Number(match[2]);if(Math.abs(latitude)<=90&&Math.abs(longitude)<=180)return {latitude,longitude};}}
 return null;
}
let mapsPromise;
function loadGoogleMaps(key){
 if(window.google?.maps?.Map)return Promise.resolve(window.google.maps);
 if(!mapsPromise)mapsPromise=new Promise((resolve,reject)=>{
  window.__coffeeGoogleReady=()=>resolve(window.google.maps);
  window.gm_authFailure=()=>reject(new Error("Google Maps chưa được cấp quyền. Dùng link/tọa độ bên dưới."));
  const script=document.createElement("script");script.src=`https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(key)}&callback=__coffeeGoogleReady&loading=async`;script.async=true;
  script.onerror=()=>reject(new Error("Chưa tải được Google Maps."));document.head.appendChild(script);
 });
 return mapsPromise;
}
export default function ShopLocationCard(){
 const toast=useToast(),[point,setPoint]=useState(null),[saved,setSaved]=useState(null),[link,setLink]=useState(""),[query,setQuery]=useState(""),[busy,setBusy]=useState(false),[mapError,setMapError]=useState("");
 const canvas=useRef(null),map=useRef(null),circle=useRef(null);
 const pointRef=useRef(point);pointRef.current=point;
 const apiKey=import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
 useEffect(()=>{shopLocationApi.get().then(x=>{if(x.configured){const p={latitude:Number(x.latitude),longitude:Number(x.longitude)};setPoint(p);setSaved(p);}}).catch(e=>toast.error(e.message));},[]);
 useEffect(()=>{
  if(!apiKey)return;let active=true;
  loadGoogleMaps(apiKey).then(g=>{if(!active||!canvas.current)return;map.current=new g.Map(canvas.current,{center:pointRef.current?{lat:pointRef.current.latitude,lng:pointRef.current.longitude}:{lat:21.0285,lng:105.8542},zoom:pointRef.current?20:15,streetViewControl:false,mapTypeControl:false});circle.current=new g.Circle({map:map.current,radius:5,fillColor:"#047857",fillOpacity:0.2,strokeColor:"#047857",strokeWeight:2,center:pointRef.current?{lat:pointRef.current.latitude,lng:pointRef.current.longitude}:undefined});map.current.addListener("click",e=>setPoint({latitude:e.latLng.lat(),longitude:e.latLng.lng()}));}).catch(e=>setMapError(e.message));
  return()=>{active=false;if(map.current&&window.google)window.google.maps.event.clearInstanceListeners(map.current);};
 },[apiKey]);
 useEffect(()=>{if(point&&map.current){const center={lat:point.latitude,lng:point.longitude};map.current.setCenter(center);map.current.setZoom(20);circle.current.setCenter(center);}},[point]);
 async function locate(){setBusy(true);try{const p=await getLocation({precise:false});setPoint({latitude:p.latitude,longitude:p.longitude});toast.success(`Đã lấy vị trí hiện tại, GPS báo sai số khoảng ${Math.ceil(p.accuracyMeters)}m. Kiểm tra tâm trên bản đồ trước khi lưu.`);}catch(e){toast.error(e.message);}finally{setBusy(false);}}
 function applyLink(){const p=parseGoogleLocation(link);if(p)setPoint(p);else toast.error("Chưa đọc được tọa độ. Mở link rút gọn trên Google Maps, chọn đúng điểm rồi sao chép tọa độ dạng 21.0285, 105.8542.");}
 async function save(){if(!point)return;setBusy(true);try{await shopLocationApi.save(point);setSaved(point);toast.success("Đã lưu tâm quán và vùng chấm công 5m");}catch(e){toast.error(e.message);}finally{setBusy(false);}}
 return <section className="space-y-4 rounded-3xl border border-emerald-200 bg-white p-5">
  <h3 className="text-base font-bold text-emerald-800">Địa điểm quán trên Google Maps</h3><p className="text-sm text-slate-500">Chọn đúng điểm nhân viên đứng quét QR. Bán kính chấm công cố định <strong>5m</strong>.</p>
  <div className="flex flex-wrap gap-2"><input aria-label="Tìm địa chỉ quán trên Google Maps" value={query} onChange={e=>setQuery(e.target.value)} placeholder="Nhập địa chỉ hoặc tên quán" className="min-w-0 flex-1 rounded-xl border p-3 text-sm"/><a href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(query||"quán cà phê")}`} target="_blank" rel="noreferrer" className="rounded-xl bg-blue-600 p-3 text-sm font-semibold text-white">Mở Google Maps</a></div>
  {apiKey&&!mapError?<div ref={canvas} className="relative z-0 h-72 rounded-2xl" aria-label="Bấm Google Maps để chọn tâm quán"/>:<iframe title="Vị trí quán trên Google Maps" className="h-64 w-full rounded-2xl border-0" loading="lazy" referrerPolicy="no-referrer-when-downgrade" src={`https://maps.google.com/maps?q=${encodeURIComponent(point?`${point.latitude},${point.longitude}`:query||"Hà Nội")}&z=19&output=embed`}/>}
  {mapError&&<p className="text-xs text-amber-700">{mapError}</p>}
  <p className="text-xs leading-5 text-slate-500">Mở Google Maps, chọn điểm quán rồi sao chép link đầy đủ hoặc tọa độ. Link rút gọn maps.app.goo.gl cần mở ra trước khi lấy tọa độ.</p>
  <div className="flex gap-2"><input value={link} onChange={e=>setLink(e.target.value)} aria-label="Link hoặc tọa độ Google Maps" className="min-w-0 flex-1 rounded-xl border p-3 text-sm" placeholder="Dán link Google Maps hoặc vĩ độ, kinh độ"/><button type="button" onClick={applyLink} className="rounded-xl border p-3 text-sm">Chọn điểm</button></div>
  <button type="button" disabled={busy} onClick={locate} className="rounded-xl border px-4 py-3 text-sm">Lấy GPS tại vị trí đang đứng</button>
  {point&&<p className="rounded-xl bg-emerald-50 p-3 text-sm text-emerald-900">Tâm đã chọn: {point.latitude.toFixed(7)}, {point.longitude.toFixed(7)} · Bán kính 5m</p>}
  <p className="text-xs text-slate-500">{saved?`Tâm đang áp dụng: ${saved.latitude.toFixed(7)}, ${saved.longitude.toFixed(7)}`:"Chưa lưu tâm quán. Nhân viên chưa thể chấm công GPS."}</p>
  <button type="button" disabled={!point||busy} onClick={save} className="rounded-xl bg-emerald-700 px-5 py-3 font-bold text-white disabled:opacity-40">{busy?"Đang xử lý…":"Lưu địa điểm quán"}</button>
 </section>;
}
