package com.example.project_back.repository;

import com.example.project_back.entity.ShiftTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShiftTemplateRepository extends JpaRepository<ShiftTemplate, Long> {
  Optional<ShiftTemplate> findByCode(String code);

  List<ShiftTemplate> findByIsActiveTrueOrderByStartTimeAsc();

  default Optional<ShiftTemplate> findByShiftCode(String code) {
    return findByCode(code);
  }
}
