import client from "./axiosClient";
export const normalizeUser = (u) =>
  u
    ? {
        ...u,
        phoneNumber: u.phoneNumber ?? u.phone,
        isActive: u.isActive ?? u.active,
      }
    : null;
export const normalizeShift = (s) =>
  s
    ? {
        ...s,
        name: s.name ?? s.shiftName,
        code: s.code ?? s.shiftCode,
        plannedEndTime: s.plannedEndTime ?? s.endTime,
        colorCode: s.colorCode ?? s.color,
        defaultEmployeesRequired: s.defaultEmployeesRequired ?? s.requiredStaff,
        isActive: s.isActive ?? s.active,
      }
    : null;
export const normalizeSchedule = (a) =>
  a
    ? {
        ...a,
        shiftDate: a.shiftDate ?? a.workDate,
        startTime: a.startTime ?? a.shiftStartTime,
        plannedEndTime: a.plannedEndTime ?? a.shiftEndTime,
        colorCode: a.colorCode ?? a.shiftColor,
      }
    : null;
export const normalizeAttendance = (a) =>
  a
    ? {
        ...a,
        totalWorkHours: Number(a.totalWorkHours ?? a.workHours ?? 0),
        earlyMinutes: a.earlyMinutes ?? a.earlyLeaveMinutes ?? 0,
      }
    : null;
const userPayload = (d) => ({
  fullName: d.fullName,
  phone: d.phoneNumber ?? d.phone,
  email: d.email,
  role: d.role || "EMPLOYEE",
  hourlyRate: d.role === "ADMIN" ? 0 : Number(d.hourlyRate),
  active: d.isActive ?? d.active,
  avatarUrl: d.avatarUrl,
});
const shiftPayload = (d) => ({
  shiftCode: d.code ?? d.shiftCode ?? "SHIFT_" + Date.now().toString(36),
  shiftName: d.name ?? d.shiftName,
  startTime: d.startTime?.slice(0, 5),
  endTime: (d.plannedEndTime || d.endTime || "23:00").slice(0, 5),
  requiredStaff: Number(d.defaultEmployeesRequired ?? d.requiredStaff ?? 1),
  color: d.colorCode ?? d.color ?? "#10B981",
  salaryMultiplier: Number(d.salaryMultiplier ?? 1),
  active: d.isActive ?? d.active ?? true,
  description: d.description,
});
const dates = (p) => ({
  fromDate:
    p.fromDate || p.from || p.shiftDate || p.workDate || p.dateList?.[0],
  toDate: p.toDate || p.to || p.shiftDate || p.workDate || p.dateList?.at(-1),
  userId: p.userId,
});
export const authApi = {
  requestOtp: (id) => client.post("/auth/request-otp", { identifier: id }),
  verifyOtp: async (id, code) => {
    const r = await client.post("/auth/verify-otp", {
      identifier: id,
      otpCode: code,
    });
    return { ...r, user: normalizeUser(r.user) };
  },
  getMe: async () => normalizeUser(await client.get("/auth/me")),
};
export const employeeApi = {
  getAll: async () => ((await client.get("/users")) || []).map(normalizeUser),
  getById: async (id) => normalizeUser(await client.get("/users/" + id)),
  create: async (d) =>
    normalizeUser(await client.post("/users", userPayload(d))),
  update: async (id, d) =>
    normalizeUser(await client.put("/users/" + id, userPayload(d))),
  delete: (id) => client.delete("/users/" + id),
  toggleStatus: async (id) => {
    const u = await employeeApi.getById(id);
    return employeeApi.update(id, { ...u, isActive: !u.isActive });
  },
};
export const shiftApi = {
  getAll: async () => ((await client.get("/shifts")) || []).map(normalizeShift),
  create: async (d) =>
    normalizeShift(await client.post("/shifts", shiftPayload(d))),
  update: async (id, d) => {
    const original = (await shiftApi.getAll()).find((s) => s.id === id);
    return normalizeShift(
      await client.put("/shifts/" + id, shiftPayload({ ...original, ...d })),
    );
  },
};
export const scheduleApi = {
  getAll: async (p = {}) =>
    ((await client.get("/schedules", { params: dates(p) })) || []).map(
      normalizeSchedule,
    ),
  create: async (d) =>
    normalizeSchedule(
      await client.post("/schedules", {
        userId: Number(d.userId),
        shiftTemplateId: Number(d.shiftTemplateId),
        workDate: d.shiftDate ?? d.workDate,
        note: d.note,
      }),
    ),
  delete: (id) => client.delete("/schedules/" + id),
};
export const attendanceApi = {
  getMyStatus: async () => {
    const current = normalizeAttendance(
      await client.get("/attendances/active"),
    );
    const now = new Date(),
      fmt = (d) =>
        d.toLocaleDateString("en-CA", { timeZone: "Asia/Ho_Chi_Minh" });
    const date = fmt(now),
      prev = fmt(new Date(now.getTime() - 86400000));
    const me = await authApi.getMe();
    const all = await scheduleApi.getAll({
      fromDate: prev,
      toDate: date,
      userId: me.id,
    });
    const todayAssignments = all.filter((a) => a.status === "SCHEDULED");
    const suitable = todayAssignments.find((a) => {
      const start = new Date(`${a.shiftDate}T${a.startTime}+07:00`),
        end = new Date(`${a.shiftDate}T${a.plannedEndTime}+07:00`);
      if (end <= start) end.setDate(end.getDate() + 1);
      return now >= new Date(start.getTime() - 1800000) && now < end;
    });
    return {
      hasActiveAttendance: !!current,
      currentAttendance: current,
      todayAssignments,
      todayAssignment:
        suitable || todayAssignments.find((a) => a.shiftDate === date),
    };
  },
  getQr: () => client.get("/attendances/qr"),
  rotateQr: () => client.post("/attendances/qr/rotate"),
  checkIn: async (_, d) =>
    normalizeAttendance(await client.post("/attendances/check-in", d)),
  checkOut: async (_, id, note = "", qrCode, location = {}) =>
    normalizeAttendance(
      await client.post("/attendances/check-out", {
        attendanceId: id,
        note,
        qrCode,
        ...location,
      }),
    ),
  getAll: async (p = {}) =>
    ((await client.get("/attendances", { params: dates(p) })) || []).map(
      normalizeAttendance,
    ),
  adjust: async (id, d) =>
    normalizeAttendance(await client.post(`/attendances/${id}/adjustments`, d)),
};
const exchange = (x) => ({
  ...x,
  targetEmployeeId: x.targetUserId,
  targetEmployeeName: x.targetUserName,
  requesterReason: x.reason,
  requesterAssignmentId: x.requesterShiftId,
  targetAssignmentId: x.targetShiftId,
});
export const shiftExchangeApi = {
  create: (d) =>
    client.post("/shift-exchanges", {
      requesterShiftId: Number(d.requesterAssignmentId),
      targetUserId: Number(d.targetEmployeeId),
      targetShiftId: Number(d.targetAssignmentId),
      reason: d.requesterReason,
    }),
  getMyExchanges: async () =>
    ((await client.get("/shift-exchanges/my")) || []).map(exchange),
  respond: (id, action, reason = "") =>
    client.put(`/shift-exchanges/${id}/respond`, {
      accept: action === "ACCEPT",
      responseNote: reason,
    }),
  getAll: async () =>
    ((await client.get("/shift-exchanges/all")) || []).map(exchange),
  approve: (id, approve) =>
    client.post(`/shift-exchanges/${id}/approve`, { approve }),
};
export const shiftReplacementApi = {
  create: (d) =>
    client.post("/shift-exchanges/replacements", {
      shiftAssignmentId: Number(d.assignmentId ?? d.shiftAssignmentId),
      replacementUserId: Number(d.replacementUserId),
      reason: d.reason,
      startTime: d.startTime,
      endTime: d.endTime,
    }),
  getMyReplacements: () => client.get("/shift-exchanges/my-replacements"),
  respond: (id, action, reason = "") =>
    client.put(`/shift-exchanges/replacements/${id}/respond`, {
      accept: action === "ACCEPT",
      responseNote: reason,
    }),
  getAll: () => client.get("/shift-exchanges/all-replacements"),
  approve: (id, approve) =>
    client.post(`/shift-exchanges/replacements/${id}/approve`, { approve }),
};
export const reportApi = {
  exportMonthly: async (month,userId) => {
    const params=new URLSearchParams({month});if(userId)params.set("userId",String(userId));
    const response=await fetch(client.defaults.baseURL+"/reports/monthly/export?"+params,{headers:{Authorization:"Bearer "+sessionStorage.getItem("access_token")}});
    if(!response.ok){let message="Không xuất được Excel tháng";try{message=(await response.json()).message||message;}catch{}throw new Error(message);}
    const url=URL.createObjectURL(await response.blob()),link=document.createElement("a");link.href=url;link.download=`bang-cong-${month}-${userId?"NV"+userId:"tat-ca"}.xlsx`;document.body.appendChild(link);link.click();link.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);
  },
  getMonthly: (date) => client.get("/reports/monthly", { params: { date } }),
  getDaily: async (date) => {
    const r = await client.get("/reports/daily", { params: { date } });
    return { ...r, attendances: r.attendances.map(normalizeAttendance) };
  },
};
export const auditApi = { getAll: () => client.get("/audit-logs") };
export const settingApi = {
  getAll: () => client.get("/settings"),
  update: (key, value) =>
    client.put("/settings/" + encodeURIComponent(key), {
      settingValue: String(value),
    }),
};
export const notificationApi = {
  getAll: async () =>
    ((await client.get("/notifications")) || []).map((n) => ({
      ...n,
      isRead: n.isRead ?? n.read,
    })),
  markAsRead: (id) => client.patch(`/notifications/${id}/read`),
};
export const shiftRegistrationApi = {
  getWindow: () => client.get("/shift-registrations/window"),
  getAll: (p = {}) => client.get("/shift-registrations", { params: dates(p) }),
  toggle: (d) => client.post("/shift-registrations/toggle", d),
  create: (d) => client.post("/shift-registrations", d),
  delete: (id) => client.delete("/shift-registrations/" + id),
  autoAssignWeek: (d) => client.post("/schedules/auto-assign", d),
};
export const leaveApi = {
  getAll: () => client.get("/leaves"),
  create: (d) => client.post("/leaves", d),
  approve: (id, approve) => client.post(`/leaves/${id}/approve`, { approve }),
};
export const payrollApi = {
  get: (from, to) => client.get("/payroll", { params: { from, to } }),
  adjust: (d) => client.put("/payroll/adjustment", d),
  export: async (from, to) => {
    const r = await fetch(
      client.defaults.baseURL + `/payroll/export?from=${from}&to=${to}`,
      {
        headers: {
          Authorization: "Bearer " + sessionStorage.getItem("access_token"),
        },
      },
    );
    if (!r.ok) throw new Error("Chưa xuất được bảng lương");
    const u = URL.createObjectURL(await r.blob()),
      a = document.createElement("a");
    a.href = u;
    a.download = "bang-luong.csv";
    a.click();
    URL.revokeObjectURL(u);
  },
};
export const aiScheduleApi = {
  config: () => client.get("/ai-schedules/config"),
  parseImage: (d) => client.post("/ai-schedules/parse",d,{timeout:65000}),
  applyParsedSchedule: (d) => client.post("/ai-schedules/apply",d),
};

export const handoverApi = {
  create: (d) => client.post("/handovers", d),
  mine: () => client.get("/handovers"),
  finish: (id, qrCode, location) => client.post(`/handovers/${id}/finish`, { qrCode, ...location }),
};
export const shopLocationApi = {
  get: () => client.get("/attendance-location"),
  save: (d) => client.put("/attendance-location", d),
};
export const bonusApi = {
  list: () => client.get("/attendance-bonuses"),
  grant: (d) => client.post("/attendance-bonuses", d),
};
