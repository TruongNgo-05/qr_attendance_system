package com.example.project_back.repository;

import com.example.project_back.entity.OtpVerification;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
  Optional<OtpVerification> findTopByPhoneNumberOrderByIdDesc(String phone);

  @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("select x from OtpVerification x where x.id=:id")
  Optional<OtpVerification> lockById(
      @org.springframework.data.repository.query.Param("id") Long id);
}
