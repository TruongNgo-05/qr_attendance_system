// src/components/attendance/LiveTimer.jsx
import React, { useState, useEffect } from "react";
import { Clock } from "lucide-react";

export const LiveTimer = ({ startTime }) => {
  const [elapsed, setElapsed] = useState({ hours: 0, minutes: 0, seconds: 0 });

  useEffect(() => {
    if (!startTime) return;

    const startMs = new Date(startTime).getTime();

    const updateTimer = () => {
      const nowMs = new Date().getTime();
      const diffSec = Math.max(0, Math.floor((nowMs - startMs) / 1000));

      const hours = Math.floor(diffSec / 3600);
      const minutes = Math.floor((diffSec % 3600) / 60);
      const seconds = diffSec % 60;

      setElapsed({ hours, minutes, seconds });
    };

    updateTimer();
    const interval = setInterval(updateTimer, 1000);
    return () => clearInterval(interval);
  }, [startTime]);

  const pad = (n) => String(n).padStart(2, "0");

  return (
    <div className="flex flex-col items-center justify-center p-4 bg-amber-50/80 border border-amber-200/80 rounded-2xl">
      <div className="flex items-center gap-1.5 text-amber-700 text-xs font-semibold uppercase tracking-wider mb-1">
        <Clock
          className="w-3.5 h-3.5 animate-spin"
          style={{ animationDuration: "6s" }}
        />
        Thời gian ca làm việc thực tế
      </div>
      <div className="text-3xl sm:text-4xl font-extrabold font-mono text-amber-900 tracking-tight">
        {pad(elapsed.hours)}:{pad(elapsed.minutes)}:{pad(elapsed.seconds)}
      </div>
      <p className="text-[11px] text-amber-700/80 mt-1">
        Đang được tính tự động từ giờ check-in
      </p>
    </div>
  );
};

export default LiveTimer;
