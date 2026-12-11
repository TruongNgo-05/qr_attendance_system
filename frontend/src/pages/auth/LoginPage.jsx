// src/pages/auth/LoginPage.jsx
import React, { useState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";
import { authApi } from "../../services/api";
import {
  Coffee,
  Phone,
  Mail,
  ShieldCheck,
  ArrowRight,
  Loader2,
  QrCode,
  Smartphone,
  CheckCircle2,
  X,
  RotateCcw,
  Sparkles,
  BookmarkCheck,
} from "lucide-react";

export const LoginPage = () => {
  const { loginWithIdentifierAndOtp } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const [step, setStep] = useState("IDENTIFIER"); // 'IDENTIFIER' | 'OTP'
  const [identifier, setIdentifier] = useState("");
  const [loading, setLoading] = useState(false);
  const [maskedEmail, setMaskedEmail] = useState("");
  const [mockOtpHint, setMockOtpHint] = useState("");
  const [resendCountdown, setResendCountdown] = useState(0);

  // Ghi nhớ thiết bị
  const [savedDevicePhone, setSavedDevicePhone] = useState("");
  const [savedDeviceUserName, setSavedDeviceUserName] = useState("");

  // Modal hỏi lưu số điện thoại trên thiết bị sau khi đăng nhập thành công
  const [showSavePhoneModal, setShowSavePhoneModal] = useState(false);
  const [pendingUser, setPendingUser] = useState(null);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
  } = useForm({
    defaultValues: {
      identifier: "",
      otpCode: "",
    },
  });

  const currentInputValue = watch("identifier", "");
  const isEmailFormat = currentInputValue.includes("@");

  // Kiểm tra số điện thoại đã lưu trên thiết bị này
  useEffect(() => {
    const savedPhone = localStorage.getItem("saved_device_phone");
    const savedName = localStorage.getItem("saved_device_user_name");
    if (savedPhone) {
      setSavedDevicePhone(savedPhone);
      setSavedDeviceUserName(savedName || "Nhân viên");
      setValue("identifier", savedPhone);
    }
  }, [setValue]);

  // Bộ đếm thời gian gửi lại mã OTP
  useEffect(() => {
    if (resendCountdown <= 0) return;
    const timer = setInterval(() => {
      setResendCountdown((prev) => prev - 1);
    }, 1000);
    return () => clearInterval(timer);
  }, [resendCountdown]);

  // Xóa số điện thoại đã ghi nhớ trên máy này
  const handleRemoveSavedPhone = () => {
    localStorage.removeItem("saved_device_phone");
    localStorage.removeItem("saved_device_user_name");
    setSavedDevicePhone("");
    setSavedDeviceUserName("");
    toast.info("Đã hủy ghi nhớ số điện thoại trên thiết bị này.");
  };

  // Chọn nhanh số điện thoại đã lưu
  const handleUseSavedPhone = () => {
    setValue("identifier", savedDevicePhone);
    toast.success(`Đã tự động điền SĐT: ${savedDevicePhone}`);
  };

  // Gửi mã OTP qua Email
  const onSendOtp = async (data) => {
    const cleanId = data.identifier?.trim();
    if (!cleanId) return;

    setLoading(true);
    try {
      const res = await authApi.requestOtp(cleanId);
      setIdentifier(cleanId);
      setMaskedEmail(res.maskedEmail || res.email);
      setMockOtpHint(res.devCode || "");
      setValue("otpCode", "");
      setStep("OTP");
      setResendCountdown(60);
      toast.success(res.message);
    } catch (err) {
      toast.error(err.message || String(err));
    } finally {
      setLoading(false);
    }
  };

  // Gửi lại mã OTP
  const handleResendOtp = async () => {
    if (resendCountdown > 0) return;
    setLoading(true);
    try {
      const res = await authApi.requestOtp(identifier);
      setMockOtpHint(res.devCode || "");
      setValue("otpCode", "");
      setResendCountdown(60);
      toast.info(`Đã gửi lại mã OTP tới email ${res.maskedEmail}`);
    } catch (err) {
      toast.error(err.message || String(err));
    } finally {
      setLoading(false);
    }
  };

  // Xác thực mã OTP
  const onVerifyOtp = async (data) => {
    setLoading(true);
    try {
      const loggedUser = await loginWithIdentifierAndOtp(
        identifier,
        data.otpCode,
      );

      // Lưu lại thông tin user vừa xác thực thành công
      setPendingUser(loggedUser);

      // Kiểm tra xem số điện thoại của user này đã được lưu trên máy chưa
      const existingSavedPhone = localStorage.getItem("saved_device_phone");
      if (existingSavedPhone === loggedUser.phoneNumber) {
        // Đã lưu rồi thì trực tiếp chuyển trang
        finishLogin(loggedUser);
      } else {
        // Chưa lưu hoặc số khác -> Hiển thị Modal "Bạn có muốn lưu số điện thoại này không?"
        setShowSavePhoneModal(true);
      }
    } catch (err) {
      toast.error(err.message || String(err));
    } finally {
      setLoading(false);
    }
  };

  // Đồng ý lưu số điện thoại trên máy này
  const handleConfirmSavePhone = () => {
    if (pendingUser?.phoneNumber) {
      localStorage.setItem("saved_device_phone", pendingUser.phoneNumber);
      localStorage.setItem("saved_device_user_name", pendingUser.fullName);
      setSavedDevicePhone(pendingUser.phoneNumber);
      setSavedDeviceUserName(pendingUser.fullName);
      toast.success(
        `Đã lưu SĐT ${pendingUser.phoneNumber} trên máy này. Lần sau quét QR hoặc đăng nhập sẽ tự động điền!`,
      );
    }
    setShowSavePhoneModal(false);
    finishLogin(pendingUser);
  };

  // Bỏ qua không lưu
  const handleSkipSavePhone = () => {
    setShowSavePhoneModal(false);
    toast.info("Bạn đã chọn không lưu số điện thoại trên máy này.");
    finishLogin(pendingUser);
  };

  // Điều hướng sau khi hoàn tất đăng nhập
  const finishLogin = (loggedUser) => {
    if (!loggedUser) return;
    toast.success(`Xin chào ${loggedUser.fullName}!`);
    if (loggedUser.role === "ADMIN") {
      navigate("/admin/dashboard");
    } else {
      navigate("/employee/attendance");
    }
  };

  return (
    <div className="min-h-screen bg-slate-100 flex flex-col items-center justify-center p-4">
      <div className="w-full max-w-md bg-white rounded-3xl shadow-xl border border-slate-100 overflow-hidden">
        {/* Banner đầu trang phong cách Zalo Mini App */}
        <div className="bg-gradient-to-br from-emerald-600 via-teal-600 to-emerald-700 p-6 text-white text-center relative overflow-hidden">
          <div className="w-16 h-16 rounded-2xl bg-white/20 backdrop-blur-xs flex items-center justify-center mx-auto mb-3 shadow-inner">
            <Coffee className="w-8 h-8 text-white" />
          </div>
          <h2 className="text-xl font-bold">Tiệm Trà & Cafe Phố</h2>
          <p className="text-xs text-emerald-100 mt-1">
            Hệ thống Chấm Công & Phân Ca Quét Mã QR Cố Định
          </p>

          <div className="mt-4 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/15 text-[11px] font-medium backdrop-blur-xs">
            <QrCode className="w-3.5 h-3.5" />
            <span>Đăng nhập SĐT/Email & Lấy mã OTP qua Email</span>
          </div>
        </div>

        {/* Khối nhận diện thiết bị đã lưu SĐT */}
        {savedDevicePhone && step === "IDENTIFIER" && (
          <div className="mx-6 mt-5 p-3.5 bg-emerald-50/90 border border-emerald-200/90 rounded-2xl flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-9 h-9 rounded-xl bg-emerald-600 text-white flex items-center justify-center shrink-0 shadow-2xs">
                <Smartphone className="w-5 h-5" />
              </div>
              <div className="min-w-0">
                <p className="text-[10px] uppercase font-bold text-emerald-800 tracking-wider flex items-center gap-1">
                  <BookmarkCheck className="w-3.5 h-3.5 text-emerald-600 inline" />
                  Máy đã ghi nhớ SĐT
                </p>
                <p className="text-xs font-black text-slate-800 truncate">
                  {savedDevicePhone}{" "}
                  <span className="font-normal text-slate-500">
                    ({savedDeviceUserName})
                  </span>
                </p>
              </div>
            </div>
            <div className="flex items-center gap-1 shrink-0">
              <button
                type="button"
                onClick={handleUseSavedPhone}
                className="px-2.5 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-bold shadow-2xs transition-colors cursor-pointer"
              >
                Dùng SĐT này
              </button>
              <button
                type="button"
                onClick={handleRemoveSavedPhone}
                title="Hủy ghi nhớ trên máy này"
                className="p-1 rounded-lg text-slate-400 hover:text-rose-600 hover:bg-white transition-colors"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}

        {/* Form Đăng Nhập */}
        <div className="p-6">
          {step === "IDENTIFIER" ? (
            <form onSubmit={handleSubmit(onSendOtp)} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5 flex items-center justify-between">
                  <span>Số điện thoại hoặc Email</span>
                  <span className="text-[10px] text-emerald-600 font-normal lowercase">
                    {isEmailFormat ? "định dạng Email" : "định dạng SĐT"}
                  </span>
                </label>
                <div className="relative">
                  {isEmailFormat ? (
                    <Mail className="w-5 h-5 text-emerald-600 absolute left-3.5 top-1/2 -translate-y-1/2 transition-colors" />
                  ) : (
                    <Phone className="w-5 h-5 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2 transition-colors" />
                  )}
                  <input
                    type="text"
                    {...register("identifier", {
                      required:
                        "Vui lòng nhập số điện thoại hoặc email nhân viên",
                      validate: (val) => {
                        const clean = (val || "").trim();
                        const isPhone = /^(0|\+84)[3|5|7|8|9][0-9]{8}$/.test(
                          clean,
                        );
                        const isEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
                          clean,
                        );
                        if (!isPhone && !isEmail) {
                          return "Vui lòng nhập SĐT Việt Nam hợp lệ (09...) hoặc Email (ten@...)";
                        }
                        return true;
                      },
                    })}
                    placeholder="VD: 0912345678 hoặc an.nguyen@coffeeshop.vn"
                    className="w-full pl-11 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-sm font-semibold text-slate-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:bg-white"
                  />
                </div>
                {errors.identifier && (
                  <p className="text-xs text-rose-500 mt-1 font-medium">
                    {errors.identifier.message}
                  </p>
                )}
                <p className="text-[11px] text-slate-500 mt-1.5 leading-relaxed">
                  Hệ thống sẽ gửi mã xác thực OTP 6 số đến{" "}
                  <strong>Email</strong> liên kết của bạn.
                </p>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full py-3.5 px-4 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold rounded-xl text-sm shadow-md shadow-emerald-200 flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                {loading ? (
                  <Loader2 className="w-4 h-4 animate-spin" />
                ) : (
                  <>
                    <span>Lấy mã OTP qua Email</span>
                    <ArrowRight className="w-4 h-4" />
                  </>
                )}
              </button>
            </form>
          ) : (
            <form onSubmit={handleSubmit(onVerifyOtp)} className="space-y-4">
              <div className="p-3.5 bg-emerald-50 rounded-2xl border border-emerald-100 text-xs text-emerald-900 space-y-1">
                <div className="flex items-center gap-2 font-bold text-emerald-800">
                  <Mail className="w-4 h-4 text-emerald-600" />
                  <span>Mã OTP đã được gửi đến Email:</span>
                </div>
                <p className="font-bold text-slate-900 pl-6 text-sm">
                  {maskedEmail}
                </p>
                {mockOtpHint && (
                  <div className="mt-2 pt-2 border-t border-emerald-200/60 flex items-center justify-between">
                    <span className="text-[11px] text-emerald-700">
                      Mã kiểm thử:{" "}
                      <strong className="text-slate-900">{mockOtpHint}</strong>
                    </span>
                    <button
                      type="button"
                      onClick={() => setValue("otpCode", mockOtpHint)}
                      className="text-[10px] font-bold text-emerald-700 hover:text-emerald-900 underline cursor-pointer"
                    >
                      Điền mã này
                    </button>
                  </div>
                )}
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Nhập mã OTP (6 số)
                </label>
                <div className="relative">
                  <ShieldCheck className="w-5 h-5 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
                  <input
                    type="text"
                    maxLength={6}
                    {...register("otpCode", {
                      required: "Vui lòng nhập mã OTP",
                      minLength: { value: 6, message: "Mã OTP gồm 6 chữ số" },
                    })}
                    placeholder="123456"
                    className="w-full pl-11 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-base font-bold tracking-widest text-slate-800 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:bg-white text-center"
                  />
                </div>
                {errors.otpCode && (
                  <p className="text-xs text-rose-500 mt-1 font-medium">
                    {errors.otpCode.message}
                  </p>
                )}
              </div>

              {/* Bộ đếm và gửi lại mã OTP */}
              <div className="flex items-center justify-between text-xs text-slate-500">
                <span>Chưa nhận được email?</span>
                {resendCountdown > 0 ? (
                  <span className="font-semibold text-slate-400">
                    Gửi lại sau ({resendCountdown}s)
                  </span>
                ) : (
                  <button
                    type="button"
                    onClick={handleResendOtp}
                    disabled={loading}
                    className="font-bold text-emerald-600 hover:text-emerald-700 flex items-center gap-1 cursor-pointer"
                  >
                    <RotateCcw className="w-3.5 h-3.5" />
                    <span>Gửi lại OTP qua Mail</span>
                  </button>
                )}
              </div>

              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => setStep("IDENTIFIER")}
                  className="w-1/3 py-3 px-3 bg-slate-100 hover:bg-slate-200 text-slate-600 font-semibold rounded-xl text-xs transition-colors cursor-pointer"
                >
                  Đổi SĐT/Email
                </button>
                <button
                  type="submit"
                  disabled={loading}
                  className="flex-1 py-3 px-4 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold rounded-xl text-sm shadow-md shadow-emerald-200 flex items-center justify-center gap-2 transition-all cursor-pointer"
                >
                  {loading ? (
                    <Loader2 className="w-4 h-4 animate-spin" />
                  ) : (
                    <span>Xác nhận & Vào ca</span>
                  )}
                </button>
              </div>
            </form>
          )}
        </div>
      </div>

      {/* ========================================================= */}
      {/* MODAL THÔNG BÁO: BẠN CÓ MUỐN LƯU SỐ ĐIỆN THOẠI NÀY KHÔNG? */}
      {/* ========================================================= */}
      {showSavePhoneModal && pendingUser && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <div className="bg-white rounded-3xl max-w-sm w-full p-6 shadow-2xl border border-slate-100 text-center animate-in zoom-in-95">
            <div className="w-16 h-16 rounded-2xl bg-emerald-100 text-emerald-700 mx-auto flex items-center justify-center mb-4 shadow-inner">
              <Smartphone className="w-8 h-8" />
            </div>

            <h3 className="text-base font-black text-slate-900 tracking-tight">
              Lưu số điện thoại trên máy này?
            </h3>

            <p className="text-xs text-slate-600 mt-2 leading-relaxed">
              Bạn có muốn lưu số điện thoại{" "}
              <strong className="text-emerald-700 font-bold text-sm">
                {pendingUser.phoneNumber}
              </strong>{" "}
              vào thiết bị này không?
            </p>

            <div className="mt-4 p-3 bg-emerald-50 rounded-2xl border border-emerald-100 text-left space-y-1.5 text-xs text-emerald-900">
              <div className="flex items-start gap-2">
                <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                <span>
                  Sau này mở máy, bạn chỉ cần <strong>1 chạm</strong> để đăng
                  nhập bằng số điện thoại.
                </span>
              </div>
              <div className="flex items-start gap-2">
                <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                <span>
                  <strong>Tự động điền SĐT</strong> khi quét mã QR ca làm việc
                  tiếp theo tại quán.
                </span>
              </div>
            </div>

            <div className="mt-6 flex flex-col gap-2">
              <button
                type="button"
                onClick={handleConfirmSavePhone}
                className="w-full py-3 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm shadow-md shadow-emerald-200 transition-colors flex items-center justify-center gap-2 cursor-pointer"
              >
                <Sparkles className="w-4 h-4" />
                <span>Lưu số điện thoại trên máy này</span>
              </button>
              <button
                type="button"
                onClick={handleSkipSavePhone}
                className="w-full py-2.5 px-4 rounded-xl text-slate-500 hover:text-slate-800 hover:bg-slate-100 text-xs font-semibold transition-colors cursor-pointer"
              >
                Để sau / Không lưu
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default LoginPage;
