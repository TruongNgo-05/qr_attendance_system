package com.example.project_back.repository;

import com.example.project_back.entity.ShiftAssignment;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ShiftAssignmentRepository
    extends JpaRepository<ShiftAssignment, Long>, JpaSpecificationExecutor<ShiftAssignment> {

  List<ShiftAssignment> findByShiftDateBetween(LocalDate startDate, LocalDate endDate);

  List<ShiftAssignment> findByUserIdAndShiftDateBetween(
      Long userId, LocalDate startDate, LocalDate endDate);

  Optional<ShiftAssignment> findByUserIdAndShiftDateAndShiftTemplateId(
      Long userId, LocalDate shiftDate, Long shiftTemplateId);

  @Query(
      "SELECT sa.user.id, COUNT(sa) FROM ShiftAssignment sa "
          + "WHERE sa.shiftDate >= :startDate AND sa.shiftDate <= :endDate "
          + "GROUP BY sa.user.id")
  List<Object[]> countShiftsByUserBetweenDates(
      @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select x from ShiftAssignment x where x.id=:id")
  java.util.Optional<ShiftAssignment> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
