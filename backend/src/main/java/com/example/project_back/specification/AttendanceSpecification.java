package com.example.project_back.specification;

import com.example.project_back.constant.AttendanceStatus;
import com.example.project_back.entity.Attendance;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public class AttendanceSpecification {

  public static Specification<Attendance> filter(
      Long userId, LocalDate fromDate, LocalDate toDate, AttendanceStatus status) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (userId != null) {
        predicates.add(cb.equal(root.get("user").get("id"), userId));
      }
      if (fromDate != null) {
        LocalDateTime startOfDay = fromDate.atStartOfDay();
        predicates.add(cb.greaterThanOrEqualTo(root.get("checkInTime"), startOfDay));
      }
      if (toDate != null) {
        LocalDateTime endOfDay = toDate.atTime(LocalTime.MAX);
        predicates.add(cb.lessThanOrEqualTo(root.get("checkInTime"), endOfDay));
      }
      if (status != null) {
        predicates.add(cb.equal(root.get("status"), status));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}
