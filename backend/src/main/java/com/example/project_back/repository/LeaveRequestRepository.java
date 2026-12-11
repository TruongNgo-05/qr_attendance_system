package com.example.project_back.repository;

import com.example.project_back.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select x from LeaveRequest x where x.id=:id")
  java.util.Optional<LeaveRequest> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
