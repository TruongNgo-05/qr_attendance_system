import { describe, it, expect } from "vitest";
import {
  normalizeUser,
  normalizeShift,
  normalizeSchedule,
  normalizeAttendance,
} from "./api";
describe("Hợp đồng Spring Boot và React", () => {
  it("phone and active", () =>
    expect(normalizeUser({ phone: "0912345678", active: false }).isActive).toBe(
      false,
    ));
  it("does not fabricate salary", () =>
    expect(normalizeUser({ phone: "0912345678" }).hourlyRate).toBeUndefined());
  it("shift DTO", () =>
    expect(
      normalizeShift({ shiftName: "Sáng", requiredStaff: 3 })
        .defaultEmployeesRequired,
    ).toBe(3));
  it("schedule date", () =>
    expect(normalizeSchedule({ workDate: "2026-11-17" }).shiftDate).toBe(
      "2026-11-17",
    ));
  it("fractional hours and early leave", () =>
    expect(
      normalizeAttendance({ workHours: "5.1250", earlyLeaveMinutes: 10 }),
    ).toMatchObject({ totalWorkHours: 5.125, earlyMinutes: 10 }));
});
