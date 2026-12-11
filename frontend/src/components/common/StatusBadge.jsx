// src/components/common/StatusBadge.jsx
import React from "react";

const STATUS_CONFIGS = {
  PENDING_ADMIN: { label: "Chờ admin", bg: "bg-amber-50 text-amber-700" },
  PENDING: { label: "Đang chờ", bg: "bg-amber-50 text-amber-700" },
  REJECTED_ADMIN: { label: "Admin từ chối", bg: "bg-rose-50 text-rose-700" },
  REJECTED_PARTNER: {
    label: "Đồng nghiệp từ chối",
    bg: "bg-rose-50 text-rose-700",
  },
  // Attendance
  CHECKED_IN: {
    label: "Đang trong ca",
    bg: "bg-emerald-50 text-emerald-700 border-emerald-200",
  },
  COMPLETED: {
    label: "Đã hoàn thành",
    bg: "bg-slate-50 text-slate-700 border-slate-200",
  },
  CANCELLED: {
    label: "Đã hủy",
    bg: "bg-rose-50 text-rose-700 border-rose-200",
  },

  // Schedules
  SCHEDULED: {
    label: "Đã xếp lịch",
    bg: "bg-sky-50 text-sky-700 border-sky-200",
  },
  IN_PROGRESS: {
    label: "Đang làm việc",
    bg: "bg-amber-50 text-amber-700 border-amber-200",
  },

  // Exchanges & Replacements (Chỉ nhân viên trao đổi với nhau, không cần admin)
  PENDING_PARTNER: {
    label: "Chờ đồng nghiệp đồng ý",
    bg: "bg-amber-50 text-amber-700 border-amber-200",
  },
  APPROVED: {
    label: "Đã hoàn tất",
    bg: "bg-emerald-50 text-emerald-700 border-emerald-200",
  },
  REJECTED: {
    label: "Đã từ chối",
    bg: "bg-rose-50 text-rose-700 border-rose-200",
  },

  // User
  ACTIVE: {
    label: "Đang hoạt động",
    bg: "bg-emerald-50 text-emerald-700 border-emerald-200",
  },
  LOCKED: { label: "Đã khóa", bg: "bg-rose-50 text-rose-700 border-rose-200" },
};

export const StatusBadge = ({ status, customLabel = null }) => {
  const config = STATUS_CONFIGS[status] || {
    label: status,
    bg: "bg-slate-100 text-slate-700 border-slate-200",
  };

  return (
    <span
      className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold border ${config.bg}`}
    >
      <span className="w-1.5 h-1.5 rounded-full bg-current mr-1.5 opacity-70"></span>
      {customLabel || config.label}
    </span>
  );
};

export default StatusBadge;
