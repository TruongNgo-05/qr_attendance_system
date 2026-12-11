package com.example.project_back.repository;

import com.example.project_back.entity.PayrollAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollAdjustmentRepository extends JpaRepository<PayrollAdjustment, Long> {
  java.util.Optional<PayrollAdjustment> findByUserIdAndMonth(
      Long userId, java.time.LocalDate month);
}
