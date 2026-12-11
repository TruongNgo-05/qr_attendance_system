package com.example.project_back.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public final class DateTimeUtils {

  private DateTimeUtils() {}

  public static LocalDate getStartOfWeek(LocalDate date) {
    return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
  }

  public static LocalDate getEndOfWeek(LocalDate date) {
    return date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
  }

  public static int calculateMinutesBetween(LocalTime start, LocalTime end) {
    return (int) ChronoUnit.MINUTES.between(start, end);
  }

  public static int calculateMinutesBetween(LocalDateTime start, LocalDateTime end) {
    return (int) ChronoUnit.MINUTES.between(start, end);
  }
}
