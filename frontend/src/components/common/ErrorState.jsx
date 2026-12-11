// src/components/common/ErrorState.jsx
import React from "react";
import { AlertCircle, RotateCcw } from "lucide-react";

export const ErrorState = ({
  message = "Đã có lỗi xảy ra khi tải dữ liệu.",
  onRetry = null,
}) => {
  return (
    <div className="flex flex-col items-center justify-center p-8 text-center bg-rose-50/50 rounded-2xl border border-rose-100">
      <div className="w-12 h-12 rounded-full bg-rose-100 flex items-center justify-center text-rose-600 mb-3">
        <AlertCircle className="w-6 h-6" />
      </div>
      <h3 className="text-sm font-semibold text-rose-900">
        Không thể tải thông tin
      </h3>
      <p className="text-xs text-rose-700 max-w-xs mt-1">{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          className="mt-4 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white border border-rose-200 text-xs font-semibold text-rose-700 hover:bg-rose-50 shadow-sm"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          Thử lại
        </button>
      )}
    </div>
  );
};

export default ErrorState;
