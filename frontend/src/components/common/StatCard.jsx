// src/components/common/StatCard.jsx
import React from "react";

export const StatCard = ({
  title,
  value,
  subtitle = null,
  icon: Icon,
  color = "emerald", // emerald, sky, amber, purple, rose
  trend = null,
}) => {
  const colorMap = {
    emerald: "bg-emerald-50 text-emerald-600 border-emerald-100",
    sky: "bg-sky-50 text-sky-600 border-sky-100",
    amber: "bg-amber-50 text-amber-600 border-amber-100",
    purple: "bg-purple-50 text-purple-600 border-purple-100",
    rose: "bg-rose-50 text-rose-600 border-rose-100",
  };

  return (
    <div className="bg-white rounded-2xl p-4 sm:p-5 border border-slate-100 shadow-sm hover:shadow-md transition-shadow">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wider">
            {title}
          </p>
          <h3 className="text-xl sm:text-2xl font-bold text-slate-800 mt-1">
            {value}
          </h3>
          {subtitle && (
            <p className="text-xs text-slate-500 mt-1">{subtitle}</p>
          )}
        </div>
        {Icon && (
          <div
            className={`p-2.5 rounded-xl border ${colorMap[color] || colorMap.emerald}`}
          >
            <Icon className="w-5 h-5" />
          </div>
        )}
      </div>
      {trend && (
        <div className="mt-3 pt-3 border-t border-slate-50 flex items-center gap-1.5 text-xs text-slate-500">
          {trend}
        </div>
      )}
    </div>
  );
};

export default StatCard;
