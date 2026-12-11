package com.example.project_back.repository;

import com.example.project_back.constant.AttendanceStatus;
import com.example.project_back.entity.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceRepository
    extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {
  List<Attendance> findByWorkDate(LocalDate workDate);

  List<Attendance> findByUserIdAndWorkDateBetween(
      Long userId, LocalDate startDate, LocalDate endDate);

  Optional<Attendance> findTopByUserIdAndStatusOrderByCheckInTimeDesc(
      Long userId, AttendanceStatus status);

  Optional<Attendance> findByUserIdAndWorkDateAndShiftTemplateId(
      Long userId, LocalDate workDate, Long shiftTemplateId);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select x from Attendance x where x.id=:id")
  java.util.Optional<Attendance> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
