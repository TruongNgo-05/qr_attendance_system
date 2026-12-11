package com.example.project_back.repository;

import com.example.project_back.entity.ShiftRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftRegistrationRepository extends JpaRepository<ShiftRegistration, Long> {
  @org.springframework.data.jpa.repository.Modifying
  @org.springframework.data.jpa.repository.Query("delete from ShiftRegistration r where r.shiftDate < :cutoff")
  int deleteExpiredBefore(@org.springframework.data.repository.query.Param("cutoff") java.time.LocalDate cutoff);
}
