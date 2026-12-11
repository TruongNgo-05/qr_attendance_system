package com.example.project_back.repository;

import com.example.project_back.constant.RequestStatus;
import com.example.project_back.entity.ShiftReplacementRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShiftReplacementRequestRepository
    extends JpaRepository<ShiftReplacementRequest, Long> {
  List<ShiftReplacementRequest> findByRequesterIdOrReplacementUserIdOrderByCreatedAtDesc(
      Long requesterId, Long replacementUserId);

  boolean existsByHandoverAttendanceIdAndStatusIn(Long attendanceId, java.util.Collection<RequestStatus> statuses);

  List<ShiftReplacementRequest> findByReplacementUserIdAndStatus(
      Long replacementUserId, RequestStatus status);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select x from ShiftReplacementRequest x where x.id=:id")
  java.util.Optional<ShiftReplacementRequest> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
