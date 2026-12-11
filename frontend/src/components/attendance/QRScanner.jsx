import React, { useEffect, useState } from "react";
import { X } from "lucide-react";
export default function QRScanner({ onRead, onClose }) {
  const [error, setError] = useState(""),
    [manual, setManual] = useState("");
  useEffect(() => {
    let cancelled = false,
      done = false,
      reader;
    async function start() {
      try {
        const { Html5Qrcode } = await import("html5-qrcode");
        if (cancelled) return;
        reader = new Html5Qrcode("attendance-camera");
        await reader.start(
          { facingMode: "environment" },
          { fps: 10, qrbox: 220 },
          (text) => {
            if (!done && !cancelled) {
              done = true;
              onRead(text);
            }
          },
          () => {},
        );
        if (cancelled && reader.isScanning) await reader.stop();
      } catch (e) {
        if (!cancelled)
          setError(
            "Chưa mở được camera. Hãy cấp quyền và dùng HTTPS hoặc localhost.",
          );
      }
    }
    start();
    return () => {
      cancelled = true;
      if (reader?.isScanning)
        reader
          .stop()
          .then(() => reader.clear())
          .catch(() => {});
    };
  }, []);
  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Quét QR"
      className="fixed inset-0 z-50 bg-black/70 p-4 flex items-center justify-center"
    >
      <section className="bg-white rounded-2xl p-5 w-full max-w-md space-y-4">
        <div className="flex justify-between">
          <h3 className="font-bold">Quét mã QR tại quầy</h3>
          <button aria-label="Đóng camera" onClick={onClose}>
            <X />
          </button>
        </div>
        <div
          id="attendance-camera"
          className="min-h-48 rounded-xl bg-slate-50 overflow-hidden"
        />
        {error && <p className="text-xs text-rose-600">{error}</p>}
        <details className="text-xs text-slate-500">
          <summary>Dán nội dung QR nếu không có camera</summary>
          <textarea
            aria-label="Nội dung QR"
            className="border rounded-lg p-2 my-3 w-full"
            value={manual}
            onChange={(e) => setManual(e.target.value)}
          />
          <button
            disabled={!manual}
            onClick={() => onRead(manual.trim())}
            className="bg-emerald-600 text-white px-4 py-2 rounded-lg disabled:opacity-40"
          >
            Sử dụng mã
          </button>
        </details>
      </section>
    </div>
  );
}
