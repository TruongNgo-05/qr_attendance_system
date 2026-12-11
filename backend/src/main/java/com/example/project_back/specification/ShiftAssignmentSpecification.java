package com.example.project_back.specification;

import com.example.project_back.constant.ShiftStatus;
import com.example.project_back.entity.ShiftAssignment;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public class ShiftAssignmentSpecification {

  public static Specification<ShiftAssignment> filter(
      Long userId, Long shiftTemplateId, LocalDate fromDate, LocalDate toDate, ShiftStatus status) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (userId != null) {
        predicates.add(cb.equal(root.get("user").get("id"), userId));
      }
      if (shiftTemplateId != null) {
        predicates.add(cb.equal(root.get("shiftTemplate").get("id"), shiftTemplateId));
      }
      if (fromDate != null) {
        predicates.add(cb.greaterThanOrEqualTo(root.get("shiftDate"), fromDate));
      }
      if (toDate != null) {
        predicates.add(cb.lessThanOrEqualTo(root.get("shiftDate"), toDate));
      }
      if (status != null) {
        predicates.add(cb.equal(root.get("status"), status));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}
