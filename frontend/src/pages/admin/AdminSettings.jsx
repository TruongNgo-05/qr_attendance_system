// src/pages/admin/AdminSettings.jsx
import ShopLocationCard from "../../components/admin/ShopLocationCard";
import React, { useState, useEffect } from "react";
import { settingApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
import {
  Settings,
  Save,
  Coffee,
  Clock,
  ShieldCheck,
  CheckCircle2,
} from "lucide-react";

export const AdminSettings = () => {
  const toast = useToast();
  const [settings, setSettings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [formState, setFormState] = useState({});

  useEffect(() => {
    settingApi
      .getAll()
      .then((res) => {
        setSettings(res);
        const initial = {};
        res.forEach((item) => {
          initial[item.settingKey] = item.settingValue;
        });
        setFormState(initial);
      })
      .finally(() => setLoading(false));
  }, []);

  const handleChange = (key, value) => {
    setFormState((prev) => ({ ...prev, [key]: value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      for (const [key, value] of Object.entries(formState)) {
        await settingApi.update(key, value);
      }
      toast.success("Đã lưu toàn bộ cấu hình quán nước thành công!");
    } catch {
      toast.error("Có lỗi khi lưu cài đặt");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6 max-w-4xl">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Cấu Hình Hệ Thống Quán
          </h2>
          <p className="text-xs text-slate-500">
            Chọn địa điểm quán, quy định chấm công và thời gian cho phép.
          </p>
        </div>
      </div>

      <ShopLocationCard />
      <form onSubmit={handleSave} className="space-y-5">
        {/* Thông tin thương hiệu */}
        <div className="bg-white rounded-3xl p-5 border border-slate-200/80 shadow-xs space-y-4">
          <h3 className="text-sm font-bold text-slate-800 flex items-center gap-2">
            <Coffee className="w-4 h-4 text-emerald-600" />
            Thông Tin Quán Nước
          </h3>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
            <div>
              <label className="font-bold text-slate-700 block mb-1">
                Tên thương hiệu quán:
              </label>
              <input
                type="text"
                value={formState.shop_name || ""}
                onChange={(e) => handleChange("shop_name", e.target.value)}
                className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
              />
            </div>

            <div>
              <label className="font-bold text-slate-700 block mb-1">
                Địa chỉ dán mã QR:
              </label>
              <input
                type="text"
                value={formState.shop_address || ""}
                onChange={(e) => handleChange("shop_address", e.target.value)}
                className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
              />
            </div>
          </div>
        </div>

        {/* Quy định giờ giấc & Grace period */}
        <div className="bg-white rounded-3xl p-5 border border-slate-200/80 shadow-xs space-y-4">
          <h3 className="text-sm font-bold text-slate-800 flex items-center gap-2">
            <Clock className="w-4 h-4 text-amber-600" />
            Quy Định Đi Trễ & Về Sớm (Grace Period)
          </h3>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
            <div>
              <label className="font-bold text-slate-700 block mb-1">
                Thời gian cho phép đi trễ (Phút):
              </label>
              <input
                type="number"
                min="0"
                max="60"
                value={formState.grace_period_late_minutes || "10"}
                onChange={(e) =>
                  handleChange("grace_period_late_minutes", e.target.value)
                }
                className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                Sau số phút này, hệ thống mới bắt đầu tính vào số phút đi trễ.
              </p>
            </div>

            <div>
              <label className="font-bold text-slate-700 block mb-1">
                Thời gian cho phép về sớm (Phút):
              </label>
              <input
                type="number"
                min="0"
                max="60"
                value={formState.grace_period_early_minutes || "5"}
                onChange={(e) =>
                  handleChange("grace_period_early_minutes", e.target.value)
                }
                className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                Số phút về sớm tối đa được bỏ qua không tính vi phạm.
              </p>
            </div>
          </div>
        </div>

        {/* Chính sách đổi ca & làm thay trực tiếp */}
        <div className="bg-white rounded-3xl p-5 border border-slate-200/80 shadow-xs space-y-4">
          <h3 className="text-sm font-bold text-slate-800 flex items-center gap-2">
            <ShieldCheck className="w-4 h-4 text-emerald-600" />
            Quy Chế Đổi Ca & Làm Thay (Peer-to-Peer)
          </h3>

          <div className="p-4 bg-emerald-50/70 border border-emerald-100 rounded-2xl text-xs space-y-2 text-emerald-950">
            <p className="font-bold flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              Chế độ Trao Đổi Trực Tiếp Giữa Nhân Viên Đang Kích Hoạt
            </p>
            <p className="text-slate-600 leading-relaxed text-[11px]">
              • Khi Nhân viên A gửi yêu cầu đổi ca, ngay khi Nhân viên B nhấn{" "}
              <strong>Đồng ý</strong>, hệ thống sẽ tự động hoán đổi lịch làm
              việc trên bảng phân ca mà không cần Admin phải duyệt thủ công.
            </p>
            <p className="text-slate-600 leading-relaxed text-[11px]">
              • Làm thay toàn ca cập nhật sau khi đồng nghiệp đồng ý. Bàn giao giữa ca chỉ chuyển công khi người nhận quét QR và xác nhận GPS tại quán.
            </p>
          </div>
        </div>

        <div className="flex justify-end pt-2">
          <button
            type="submit"
            disabled={saving}
            className="px-6 py-3 rounded-2xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs shadow-md shadow-emerald-200 flex items-center gap-2 cursor-pointer transition-all"
          >
            <Save className="w-4 h-4" />
            <span>
              {saving ? "Đang lưu cấu hình..." : "Lưu Thay Đổi Cấu Hình"}
            </span>
          </button>
        </div>
      </form>
    </div>
  );
};

export default AdminSettings;
