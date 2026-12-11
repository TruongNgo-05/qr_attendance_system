// src/pages/employee/NotificationsPage.jsx
import React, { useState, useEffect } from "react";
import { useAuth } from "../../context/AuthContext";
import { notificationApi } from "../../services/api";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import EmptyState from "../../components/common/EmptyState";
import {
  Bell,
  CheckCheck,
  Calendar,
  ArrowRightLeft,
  UserCheck,
} from "lucide-react";

export const NotificationsPage = () => {
  const { user } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    if (!user?.id) return;
    try {
      const res = await notificationApi.getAll(user.id);
      setNotifications(res);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [user]);

  const handleMarkAsRead = async (id) => {
    await notificationApi.markAsRead(id);
    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, isRead: true } : n)),
    );
  };

  const handleMarkAllRead = async () => {
    for (const n of notifications) {
      if (!n.isRead) await notificationApi.markAsRead(n.id);
    }
    setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })));
  };

  if (loading) return <LoadingSpinner text="Đang tải thông báo..." />;

  const getIcon = (type) => {
    switch (type) {
      case "SCHEDULE_UPDATE":
        return <Calendar className="w-4 h-4 text-emerald-600" />;
      case "EXCHANGE_REQUEST":
        return <ArrowRightLeft className="w-4 h-4 text-amber-600" />;
      case "REPLACEMENT_REQUEST":
        return <UserCheck className="w-4 h-4 text-sky-600" />;
      default:
        return <Bell className="w-4 h-4 text-purple-600" />;
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-base font-bold text-slate-800">Thông Báo</h2>
          <p className="text-xs text-slate-500">
            Cập nhật lịch làm, đổi ca và duyệt đơn
          </p>
        </div>
        {notifications.some((n) => !n.isRead) && (
          <button
            onClick={handleMarkAllRead}
            className="inline-flex items-center gap-1 text-xs font-bold text-emerald-600 hover:text-emerald-700"
          >
            <CheckCheck className="w-4 h-4" />
            Đọc tất cả
          </button>
        )}
      </div>

      {notifications.length === 0 ? (
        <EmptyState
          title="Không có thông báo mới"
          description="Bạn đã cập nhật mọi thông tin mới nhất từ quán."
        />
      ) : (
        <div className="space-y-2.5">
          {notifications.map((n) => (
            <div
              key={n.id}
              onClick={() => !n.isRead && handleMarkAsRead(n.id)}
              className={`p-3.5 rounded-2xl border transition-all cursor-pointer ${
                !n.isRead
                  ? "bg-emerald-50/60 border-emerald-200 shadow-xs"
                  : "bg-white border-slate-200/80"
              }`}
            >
              <div className="flex items-start gap-3">
                <div className="p-2 rounded-xl bg-white shadow-xs shrink-0 mt-0.5">
                  {getIcon(n.type)}
                </div>
                <div className="flex-1 text-xs">
                  <div className="flex items-center justify-between">
                    <h4 className="font-bold text-slate-800">{n.title}</h4>
                    {!n.isRead && (
                      <span className="w-2 h-2 rounded-full bg-emerald-500 shrink-0" />
                    )}
                  </div>
                  <p className="text-slate-600 mt-1 leading-relaxed">
                    {n.content}
                  </p>
                  <span className="text-[10px] text-slate-400 mt-1.5 block">
                    {n.createdAt}
                  </span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default NotificationsPage;
