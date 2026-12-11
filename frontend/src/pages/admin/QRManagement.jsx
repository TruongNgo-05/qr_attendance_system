import React, { useEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";
import "./QRManagement.css";
import { QRCodeSVG } from "qrcode.react";
import { attendanceApi } from "../../services/api";
import { useAuth } from "../../hooks/useAuth";
import { Coffee, Download, Printer, RefreshCw, ShieldCheck } from "lucide-react";
import ConfirmDialog from "../../components/common/ConfirmDialog";

export default function QRManagement() {
  const { user } = useAuth();
  const [qr, setQr] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [confirm, setConfirm] = useState(false);
  const [now, setNow] = useState(new Date());
  const poster = useRef(null);
  useEffect(() => {
    let alive = true;
    const load = () => attendanceApi.getQr().then(x => {
      if (alive) { setQr(x); setError(""); }
    }).catch(e => { if (alive) setError(e.message); });
    load();
    window.addEventListener("focus", load);
    const timer = setInterval(() => setNow(new Date()), 1000);
    return () => { alive = false; clearInterval(timer); window.removeEventListener("focus", load); };
  }, []);
  async function rotate() {
    if (busy) return;
    setConfirm(false);
    setBusy(true);
    try { setQr(await attendanceApi.rotateQr()); setError(""); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  function download() {
    const svg = poster.current?.querySelector("svg");
    if (!svg) return;
    const url = URL.createObjectURL(new Blob([new XMLSerializer().serializeToString(svg)], { type: "image/svg+xml;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url; link.download = "qr-cham-cong-quan.svg"; link.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }
  return (
    <div className="space-y-5">
      <h2 className="text-xl font-bold">QR chấm công cố định tại quán</h2>
      <p className="text-sm text-slate-500">Một mã dùng cho tất cả ca làm. In và đặt tại quầy; mã giữ nguyên cho đến khi admin thay mới.</p>
      {error && <p role="alert" className="rounded-xl bg-rose-50 p-3 text-rose-700">{error}</p>}
      <section className="max-w-lg mx-auto bg-white rounded-3xl border border-slate-200 p-6 sm:p-9 text-center space-y-5">
        <div className="flex justify-center gap-2 text-emerald-700 font-bold"><Coffee />TIỆM TRÀ & CAFE PHỐ</div>
        <p className="text-4xl font-bold text-slate-800 tabular-nums">{now.toLocaleTimeString("vi-VN")}</p>
        <p className="text-xs text-slate-400">{now.toLocaleDateString("vi-VN")}</p>
        <div ref={poster} className="inline-block rounded-2xl border border-slate-100 p-5 max-w-full">
          {qr ? <QRCodeSVG value={qr.qrCodeToken} size={320} marginSize={4} level="M" className="max-w-full h-auto" />
            : <p className="p-10 text-sm">{error || "Đang tải mã QR…"}</p>}
        </div>
        <h3 className="font-bold text-lg">Quét cùng mã để vào / ra ca</h3>
        <p className="text-sm text-emerald-700">Mã cố định · Không đếm ngược · Không tự đổi theo ca</p>
        <div className="flex flex-wrap justify-center gap-3">
          <button disabled={!qr || busy} onClick={download} className="inline-flex items-center gap-2 rounded-xl border px-4 py-3 disabled:opacity-50"><Download size={18} />Tải QR để in</button>
          {user?.role === "ADMIN" && <button disabled={!qr || busy} onClick={() => window.print()} className="inline-flex items-center gap-2 rounded-xl bg-emerald-700 text-white px-4 py-3 disabled:opacity-50"><Printer size={18} />In QR</button>}
          {user?.role === "ADMIN" && <button disabled={!qr || busy} onClick={() => setConfirm(true)} className="inline-flex items-center gap-2 rounded-xl bg-amber-700 text-white px-4 py-3 disabled:opacity-50"><RefreshCw size={18} />{busy ? "Đang thay…" : "Thay mã QR mới"}</button>}
        </div>
        <p className="text-xs text-slate-500 bg-emerald-50 p-4 rounded-xl leading-6 text-left flex gap-2"><ShieldCheck className="shrink-0" size={19} />Nhân viên mở Chấm công trên điện thoại để quét. Khi admin thay mã, bản in cũ hết hiệu lực; tải và in lại mã mới.</p>
      </section>
      {user?.role === "ADMIN" && qr && createPortal(
        <section className="coffee-qr-print" aria-hidden="true">
          <p className="coffee-qr-print-brand">TIỆM TRÀ &amp; CAFE PHỐ</p>
          <h1>CHẤM CÔNG NHÂN VIÊN</h1>
          <QRCodeSVG value={qr.qrCodeToken} size={480} marginSize={4} level="M" />
          <h2>QUÉT MÃ ĐỂ VÀO / RA CA</h2>
          <p>Mở ứng dụng → Chấm công → Quét mã QR → Xác nhận.</p>
          <p>Một mã dùng cho tất cả ca làm tại quán.</p>
        </section>, document.body
      )}
      <ConfirmDialog isOpen={confirm} title="Thay mã QR của quán?" message="Mã cũ sẽ hết hiệu lực ngay. Bạn cần tải và in lại mã mới để đặt tại quầy." confirmText="Thay mã mới" onConfirm={rotate} onCancel={() => setConfirm(false)} />
    </div>
  );
}
