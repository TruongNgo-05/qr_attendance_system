package com.example.project_back.service;

import com.example.project_back.entity.ShiftAssignment;
import java.time.*;

public final class ShiftRules {
  private ShiftRules() {}

  public static LocalDateTime start(ShiftAssignment a) {
    return a.getShiftDate()
        .atTime(a.getStartTime() != null ? a.getStartTime() : a.getShiftTemplate().getStartTime());
  }

  public static LocalDateTime end(ShiftAssignment a) {
    var e =
        a.getShiftDate()
            .atTime(a.getEndTime() != null ? a.getEndTime() : a.getShiftTemplate().getEndTime());
    return e.isAfter(start(a)) ? e : e.plusDays(1);
  }

  public static boolean overlap(ShiftAssignment a, ShiftAssignment b) {
    return start(a).isBefore(end(b)) && start(b).isBefore(end(a));
  }
}
