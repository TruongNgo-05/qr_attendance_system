// src/pages/admin/EmployeeManagement.jsx
import { useAuth } from "../../hooks/useAuth";
import React, { useState, useEffect } from "react";
import { employeeApi } from "../../services/api";
import { useToast } from "../../context/ToastContext";
import { useForm } from "react-hook-form";
import DataTable from "../../components/common/DataTable";
import StatusBadge from "../../components/common/StatusBadge";
import ConfirmDialog from "../../components/common/ConfirmDialog";
import { formatCurrency } from "../../utils/formatters";
import {
  Users,
  UserPlus,
  Search,
  Lock,
  Unlock,
  Edit2,
  Trash2,
  X,
  Phone,
  Mail,
  DollarSign,
  Shield,
} from "lucide-react";

export const EmployeeManagement = () => {
  const toast = useToast();
  const {user: currentUser} = useAuth();
  const [deleting,setDeleting] = useState(null);
  const [deleteBusy,setDeleteBusy] = useState(false);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  // Modal State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingEmployee, setEditingEmployee] = useState(null);
  const [toggleConfirmEmployee, setToggleConfirmEmployee] = useState(null);

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    watch,
    formState: { errors },
  } = useForm();

  const selectedRole = watch("role", "EMPLOYEE");

  const loadData = async () => {
    try {
      const res = await employeeApi.getAll();
      setEmployees(res);
    } catch {
      toast.error("Không thể tải danh sách nhân viên");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const openCreateModal = () => {
    setEditingEmployee(null);
    reset({
      fullName: "",
      phoneNumber: "",
      email: "",
      hourlyRate: 25000,
      role: "EMPLOYEE",
    });
    setIsModalOpen(true);
  };

  const openEditModal = (emp) => {
    setEditingEmployee(emp);
    setValue("fullName", emp.fullName);
    setValue("phoneNumber", emp.phoneNumber);
    setValue("email", emp.email || "");
    setValue("hourlyRate", emp.hourlyRate);
    setValue("role", emp.role);
    setIsModalOpen(true);
  };

  const onSubmitEmployee = async (data) => {
    try {
      if (editingEmployee) {
        await employeeApi.update(editingEmployee.id, data);
        toast.success(`Cập nhật nhân viên ${data.fullName} thành công!`);
      } else {
        await employeeApi.create(data);
        toast.success(`Tạo mới nhân viên ${data.fullName} thành công!`);
      }
      setIsModalOpen(false);
      await loadData();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  const handleToggleStatus = async () => {
    if (!toggleConfirmEmployee) return;
    try {
      await employeeApi.toggleStatus(toggleConfirmEmployee.id);
      toast.success(
        toggleConfirmEmployee.isActive
          ? `Đã khóa tài khoản ${toggleConfirmEmployee.fullName}`
          : `Đã mở khóa tài khoản ${toggleConfirmEmployee.fullName}`,
      );
      setToggleConfirmEmployee(null);
      await loadData();
    } catch (err) {
      toast.error(err.message || String(err));
    }
  };

  async function deleteAccount(){
    if(deleteBusy || !deleting)return;setDeleteBusy(true);
    try {await employeeApi.delete(deleting.id);setDeleting(null);toast.success("Đã xóa tài khoản khỏi danh sách");await loadData();}
    catch(e){toast.error(e.message);}finally{setDeleteBusy(false);}
  }

  // Lọc tìm kiếm
  const filteredEmployees = employees.filter((emp) => {
    const matchQuery =
      emp.fullName.toLowerCase().includes(searchQuery.toLowerCase()) ||
      emp.phoneNumber.includes(searchQuery) ||
      (emp.email || "").toLowerCase().includes(searchQuery.toLowerCase());
    if (!matchQuery) return false;
    if (statusFilter === "ACTIVE") return emp.isActive;
    if (statusFilter === "LOCKED") return !emp.isActive;
    return true;
  });

  const columns = [
    {
      header: "Nhân viên",
      accessor: "fullName",
      render: (row) => {
        const parts = (row.fullName || "").trim().split(" ");
        const initial =
          parts[parts.length - 1]?.charAt(0)?.toUpperCase() || "U";
        return (
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-full bg-emerald-600 text-white font-bold flex items-center justify-center text-xs shrink-0 shadow-2xs">
              {initial}
            </div>
            <div>
              <div className="font-bold text-slate-900">{row.fullName}</div>
              <div className="text-[11px] text-slate-500 flex flex-wrap items-center gap-x-2.5 gap-y-0.5 mt-0.5">
                <span className="flex items-center gap-1 font-medium">
                  <Phone className="w-3 h-3 text-slate-400" />
                  {row.phoneNumber}
                </span>
                {row.email && (
                  <span className="flex items-center gap-1 text-slate-500">
                    <Mail className="w-3 h-3 text-emerald-600" />
                    {row.email}
                  </span>
                )}
              </div>
            </div>
          </div>
        );
      },
    },
    {
      header: "Vai trò",
      accessor: "role",
      render: (row) => (
        <span
          className={`px-2 py-0.5 rounded-md text-xs font-bold ${
            row.role === "ADMIN"
              ? "bg-purple-100 text-purple-800"
              : "bg-slate-100 text-slate-700"
          }`}
        >
          {row.role === "ADMIN" ? "👑 Admin" : "Nhân viên"}
        </span>
      ),
    },
    {
      header: "Lương / Giờ",
      accessor: "hourlyRate",
      render: (row) => (
        <span className="font-semibold text-slate-800">
          {row.role === "ADMIN" ? "Không tính lương" : formatCurrency(row.hourlyRate)+"/h"}
        </span>
      ),
    },
    {
      header: "Trạng thái",
      accessor: "isActive",
      render: (row) => (
        <StatusBadge status={row.isActive ? "ACTIVE" : "LOCKED"} />
      ),
    },
    {
      header: "Hành động",
      className: "text-right",
      render: (row) => (
        <div className="flex items-center justify-end gap-1.5">
          <button
            onClick={() => openEditModal(row)}
            className="p-1.5 rounded-lg text-slate-500 hover:text-emerald-600 hover:bg-emerald-50 transition-colors"
            title="Chỉnh sửa"
          >
            <Edit2 className="w-4 h-4" />
          </button>
          {row.role !== "ADMIN" && (
            <button
              onClick={() => setToggleConfirmEmployee(row)}
              className={`p-1.5 rounded-lg transition-colors ${
                row.isActive
                  ? "text-slate-500 hover:text-rose-600 hover:bg-rose-50"
                  : "text-slate-500 hover:text-emerald-600 hover:bg-emerald-50"
              }`}
              title={row.isActive ? "Khóa tài khoản" : "Mở khóa tài khoản"}
            >
              {row.isActive ? (
                <Lock className="w-4 h-4" />
              ) : (
                <Unlock className="w-4 h-4" />
              )}
            </button>
          )}
          {row.id !== currentUser?.id && <button title="Xóa tài khoản" onClick={()=>setDeleting(row)} className="inline-flex items-center gap-1 rounded-lg p-1.5 text-xs font-semibold text-rose-600 hover:bg-rose-50"><Trash2 size={16}/>Xóa</button>}
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-5">
      {/* Header & Nút thêm nhân viên */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Quản Lý Nhân Viên
          </h2>
          <p className="text-xs text-slate-500">
            Danh sách nhân viên, tài khoản đăng nhập SĐT và phân quyền
          </p>
        </div>
        <button
          onClick={openCreateModal}
          className="px-4 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold shadow-sm flex items-center justify-center gap-2 cursor-pointer transition-colors"
        >
          <UserPlus className="w-4 h-4" />
          <span>Thêm Nhân Viên Mới</span>
        </button>
      </div>

      {/* Bộ lọc & Tìm kiếm */}
      <div className="bg-white p-3.5 rounded-2xl border border-slate-200/80 shadow-xs flex flex-col sm:flex-row items-center gap-3">
        <div className="relative flex-1 w-full">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            placeholder="Tìm theo tên hoặc số điện thoại..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full pl-9 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:bg-white"
          />
        </div>

        <div className="flex items-center gap-1.5 w-full sm:w-auto">
          {["ALL", "ACTIVE", "LOCKED"].map((st) => (
            <button
              key={st}
              onClick={() => setStatusFilter(st)}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold transition-all ${
                statusFilter === st
                  ? "bg-slate-900 text-white shadow-xs"
                  : "bg-slate-100 text-slate-600 hover:bg-slate-200"
              }`}
            >
              {st === "ALL"
                ? "Tất cả"
                : st === "ACTIVE"
                  ? "Đang hoạt động"
                  : "Đã khóa"}
            </button>
          ))}
        </div>
      </div>

      {/* Bảng nhân viên */}
      <DataTable
        columns={columns}
        data={filteredEmployees}
        loading={loading}
        emptyText="Không có nhân viên nào phù hợp với điều kiện tìm kiếm."
      />

      {/* Modal Thêm / Chỉnh sửa Nhân Viên */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-xs animate-in fade-in">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100">
              <h3 className="text-base font-bold text-slate-900">
                {editingEmployee
                  ? "Chỉnh Sửa Thông Tin Nhân Viên"
                  : "Thêm Nhân Viên Mới"}
              </h3>
              <button
                onClick={() => setIsModalOpen(false)}
                className="text-slate-400 hover:text-slate-600 p-1"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form
              onSubmit={handleSubmit(onSubmitEmployee)}
              className="mt-4 space-y-3.5 text-xs"
            >
              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Họ và tên:
                </label>
                <input
                  type="text"
                  {...register("fullName", {
                    required: "Vui lòng nhập họ và tên",
                  })}
                  placeholder="VD: Nguyễn Văn An"
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium focus:ring-2 focus:ring-emerald-500 focus:bg-white"
                />
                {errors.fullName && (
                  <p className="text-rose-500 text-[11px] mt-1">
                    {errors.fullName.message}
                  </p>
                )}
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Số điện thoại (Định danh đăng nhập):
                </label>
                <input
                  type="tel"
                  {...register("phoneNumber", {
                    required: "Vui lòng nhập số điện thoại",
                    pattern: {
                      value: /^(0|\+84)[3|5|7|8|9][0-9]{8}$/,
                      message: "SĐT không đúng định dạng Việt Nam",
                    },
                  })}
                  placeholder="VD: 0912345678"
                  className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium focus:ring-2 focus:ring-emerald-500 focus:bg-white"
                />
                {errors.phoneNumber && (
                  <p className="text-rose-500 text-[11px] mt-1">
                    {errors.phoneNumber.message}
                  </p>
                )}
              </div>

              <div>
                <label className="font-bold text-slate-700 block mb-1">
                  Email nhân viên (để nhận mã OTP):
                </label>
                <div className="relative">
                  <Mail className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="email"
                    {...register("email", {
                      required: "Vui lòng nhập email nhân viên",
                      pattern: {
                        value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                        message:
                          "Email không đúng định dạng (VD: ten@coffeeshop.vn)",
                      },
                    })}
                    placeholder="VD: an.nguyen@coffeeshop.vn"
                    className="w-full pl-9 pr-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium focus:ring-2 focus:ring-emerald-500 focus:bg-white"
                  />
                </div>
                {errors.email && (
                  <p className="text-rose-500 text-[11px] mt-1">
                    {errors.email.message}
                  </p>
                )}
              </div>

              <div className="grid grid-cols-2 gap-3">
                {selectedRole !== "ADMIN" ? <div>
                  <label className="font-bold text-slate-700 block mb-1">
                    Mức lương / giờ (VNĐ):
                  </label>
                  <input
                    type="number"
                    step="1000"
                    {...register("hourlyRate", { required: selectedRole !== "ADMIN", min: 0 })}
                    placeholder="25000"
                    className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                  />
                </div> : <p className="rounded-xl bg-emerald-50 p-3 text-xs text-emerald-800">Chủ quán chỉ quản trị, không chấm công hoặc tính lương.</p>}
                <div>
                  <label className="font-bold text-slate-700 block mb-1">
                    Vai trò:
                  </label>
                  <select
                    {...register("role")}
                    className="w-full p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-medium"
                  >
                    <option value="EMPLOYEE">Nhân viên</option>
                    <option value="ADMIN">Chủ quán (Admin)</option>
                  </select>
                </div>
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setIsModalOpen(false)}
                  className="px-4 py-2.5 rounded-xl font-semibold text-slate-600 hover:bg-slate-100"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold shadow-sm cursor-pointer"
                >
                  {editingEmployee ? "Lưu thay đổi" : "Tạo nhân viên"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmDialog isOpen={!!deleting} title="Xóa tài khoản?" message={`Xóa ${deleting?.fullName} khỏi danh sách và chặn đăng nhập. Lịch sử công/lương được giữ để đối soát. Không xóa khi nhân viên đang trong ca.`} confirmText={deleteBusy?"Đang xóa…":"Xóa tài khoản"} isDanger onConfirm={deleteAccount} onCancel={()=>{if(!deleteBusy)setDeleting(null);}} />
      {/* Confirm Lock / Unlock Dialog */}
      <ConfirmDialog
        isOpen={!!toggleConfirmEmployee}
        title={
          toggleConfirmEmployee?.isActive
            ? "Khóa tài khoản nhân viên?"
            : "Mở khóa tài khoản?"
        }
        message={
          toggleConfirmEmployee?.isActive
            ? `Nhân viên ${toggleConfirmEmployee.fullName} sẽ không thể đăng nhập hoặc chấm công khi bị khóa.`
            : `Cho phép nhân viên ${toggleConfirmEmployee?.fullName} tiếp tục đăng nhập hệ thống.`
        }
        confirmText={
          toggleConfirmEmployee?.isActive ? "Khóa tài khoản" : "Mở khóa"
        }
        isDanger={toggleConfirmEmployee?.isActive}
        onConfirm={handleToggleStatus}
        onCancel={() => setToggleConfirmEmployee(null)}
      />
    </div>
  );
};

export default EmployeeManagement;
