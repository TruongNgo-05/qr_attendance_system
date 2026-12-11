// src/components/common/NotificationBell.jsx
import React, { useState, useEffect } from "react";
import { Bell, CheckCheck } from "lucide-react";
import { notificationApi } from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import { Link } from "react-router-dom";

export const NotificationBell = () => {
  const { user } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    if (!user?.id) return;
    let active=true;
    const load=()=>notificationApi.getAll().then(items=>{if(active)setNotifications(items);}).catch(()=>{});
    load();const timer=setInterval(load,15000);window.addEventListener("focus",load);
    return()=>{active=false;clearInterval(timer);window.removeEventListener("focus",load);};
  }, [user?.id]);

  const unreadCount = notifications.filter((n) => !n.isRead).length;

  const handleMarkAllRead = async () => {
    for (const n of notifications) {
      if (!n.isRead) {
        await notificationApi.markAsRead(n.id);
      }
    }
    setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })));
  };

  return (
    <div className="relative">
      <button
        onClick={() => setOpen(!open)}
        className="relative p-2 rounded-xl text-slate-600 hover:text-slate-900 hover:bg-slate-100 transition-colors"
        title="Thông báo"
      >
        <Bell className="w-5 h-5" />
        {unreadCount > 0 && (
          <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-rose-500 text-[10px] font-bold text-white flex items-center justify-center animate-pulse">
            {unreadCount > 9 ? "9+" : unreadCount}
          </span>
        )}
      </button>

      {open && (
        <>
          <div className="fixed inset-0 z-40" onClick={() => setOpen(false)} />
          <div className="absolute right-0 mt-2 w-80 bg-white rounded-2xl shadow-xl border border-slate-100 z-50 overflow-hidden animate-in fade-in slide-in-from-top-2">
            <div className="p-3.5 bg-slate-50 border-b border-slate-100 flex items-center justify-between">
              <h4 className="text-xs font-bold text-slate-800 uppercase tracking-wider">
                Thông báo ({unreadCount})
              </h4>
              {unreadCount > 0 && (
                <button
                  onClick={handleMarkAllRead}
                  className="text-[11px] font-medium text-emerald-600 hover:text-emerald-700 flex items-center gap-1"
                >
                  <CheckCheck className="w-3.5 h-3.5" />
                  Đọc hết
                </button>
              )}
            </div>

            <div className="max-h-72 overflow-y-auto divide-y divide-slate-50">
              {notifications.length === 0 ? (
                <div className="p-6 text-center text-xs text-slate-400">
                  Không có thông báo mới
                </div>
              ) : (
                notifications.slice(0, 5).map((n) => (
                  <div
                    key={n.id}
                    className={`p-3 hover:bg-slate-50 transition-colors ${
                      !n.isRead ? "bg-emerald-50/40" : ""
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <p className="text-xs font-semibold text-slate-800 leading-tight">
                        {n.title}
                      </p>
                      {!n.isRead && (
                        <span className="w-2 h-2 rounded-full bg-emerald-500 shrink-0 mt-1" />
                      )}
                    </div>
                    <p className="text-[11px] text-slate-500 mt-1 line-clamp-2 leading-relaxed">
                      {n.content}
                    </p>
                    <span className="text-[10px] text-slate-400 mt-1.5 block">
                      {n.createdAt}
                    </span>
                  </div>
                ))
              )}
            </div>

            <Link
              to="/employee/notifications"
              onClick={() => setOpen(false)}
              className="block p-2.5 text-center text-xs font-semibold text-emerald-600 bg-slate-50/50 hover:bg-slate-100 border-t border-slate-100 transition-colors"
            >
              Xem tất cả thông báo
            </Link>
          </div>
        </>
      )}
    </div>
  );
};

export default NotificationBell;
