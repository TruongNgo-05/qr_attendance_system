// src/routes/AppRoutes.jsx
import React, { lazy, Suspense } from "react";
import {
  PayrollPage,
  ApprovalPage,
} from "../pages/shared/WorkflowPages";
import { Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "./ProtectedRoute";
import { useAuth } from "../context/AuthContext";

// Layouts
import EmployeeLayout from "../layouts/EmployeeLayout";
import AdminLayout from "../layouts/AdminLayout";

// Auth Pages
const LoginPage = lazy(() => import("../pages/auth/LoginPage"));

// Employee Pages (Zalo Mini App)
const ShiftRegistrationPage = lazy(() => import("../pages/employee/ShiftRegistrationPage"));
const PeerRequestsPage = lazy(() => import("../pages/employee/PeerRequestsPage"));
const AttendancePage = lazy(() => import("../pages/employee/AttendancePage"));
const AttendanceHistoryPage = lazy(
  () => import("../pages/employee/AttendanceHistoryPage"),
);
const ProfilePage = lazy(() => import("../pages/employee/ProfilePage"));
const NotificationsPage = lazy(
  () => import("../pages/employee/NotificationsPage"),
);

// Admin Pages
const AdminDashboard = lazy(() => import("../pages/admin/AdminDashboard"));
const EmployeeManagement = lazy(
  () => import("../pages/admin/EmployeeManagement"),
);
const ShiftManagement = lazy(() => import("../pages/admin/ShiftManagement"));
const ScheduleManagement = lazy(
  () => import("../pages/admin/ScheduleManagement"),
);
const AttendanceManagement = lazy(
  () => import("../pages/admin/AttendanceManagement"),
);
const AttendanceReports = lazy(
  () => import("../pages/admin/AttendanceReports"),
);
const QRManagement = lazy(() => import("../pages/admin/QRManagement"));
const AdminSettings = lazy(() => import("../pages/admin/AdminSettings"));

export const AppRoutes = () => {
  const { user,loading } = useAuth();
  if(loading)return <div className="p-8 text-center text-slate-500">Đang xác minh phiên đăng nhập…</div>;

  return (
    <Suspense
      fallback={
        <div className="p-8 text-center text-sm text-slate-500">
          Đang tải màn hình…
        </div>
      }
    >
      <Routes>
        {/* Route Đăng nhập */}
        <Route path="/login" element={<LoginPage />} />

        {/* Điều hướng gốc */}
        <Route
          path="/"
          element={
            user?.role === "ADMIN" ? (
              <Navigate to="/admin/dashboard" replace />
            ) : (
              <Navigate to="/employee/attendance" replace />
            )
          }
        />

        {/* Tuyến đường Nhân Viên (Zalo Mini App Experience) */}
        <Route
          path="/employee"
          element={
            <ProtectedRoute allowedRoles={["EMPLOYEE"]}>
              <EmployeeLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<Navigate to="attendance" replace />} />
          <Route path="attendance" element={<AttendancePage />} />
          <Route path="requests" element={<PeerRequestsPage />} />
          <Route path="register" element={<ShiftRegistrationPage />} />
          <Route path="history" element={<AttendanceHistoryPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="notifications" element={<NotificationsPage />} />
        </Route>

        {/* Tuyến đường Quản Trị Viên (Admin) */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute allowedRoles={["ADMIN"]}>
              <AdminLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<Navigate to="dashboard" replace />} />
          <Route path="dashboard" element={<AdminDashboard />} />
          <Route path="employees" element={<EmployeeManagement />} />
          <Route path="shifts" element={<ShiftManagement />} />
          <Route path="schedules" element={<ScheduleManagement />} />
          <Route path="attendance" element={<AttendanceManagement />} />
          <Route path="payroll" element={<PayrollPage />} />
          <Route path="approvals" element={<ApprovalPage />} />
          <Route path="reports" element={<AttendanceReports />} />
          <Route path="qr-code" element={<QRManagement />} />
          <Route path="settings" element={<AdminSettings />} />
        </Route>

        {/* Tuyến đường bắt lỗi 404 */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Suspense>
  );
};

export default AppRoutes;
