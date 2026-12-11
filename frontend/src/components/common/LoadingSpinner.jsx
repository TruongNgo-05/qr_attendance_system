// src/components/common/LoadingSpinner.jsx
import React from "react";
import { Loader2 } from "lucide-react";

export const LoadingSpinner = ({
  text = "Đang tải dữ liệu...",
  size = "md",
}) => {
  const sizeClasses = {
    sm: "w-4 h-4",
    md: "w-7 h-7",
    lg: "w-10 h-10",
  };

  return (
    <div className="flex flex-col items-center justify-center p-8 gap-3 text-slate-500">
      <Loader2
        className={`${sizeClasses[size] || sizeClasses.md} animate-spin text-emerald-600`}
      />
      {text && <p className="text-xs font-medium text-slate-500">{text}</p>}
    </div>
  );
};

export default LoadingSpinner;
