package com.example.project_back.repository;

import com.example.project_back.constant.RequestStatus;
import com.example.project_back.entity.ShiftExchangeRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShiftExchangeRequestRepository extends JpaRepository<ShiftExchangeRequest, Long> {
  List<ShiftExchangeRequest> findByRequesterIdOrTargetEmployeeIdOrderByCreatedAtDesc(
      Long requesterId, Long targetEmployeeId);

  List<ShiftExchangeRequest> findByTargetEmployeeIdAndStatus(
      Long targetEmployeeId, RequestStatus status);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select x from ShiftExchangeRequest x where x.id=:id")
  java.util.Optional<ShiftExchangeRequest> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
