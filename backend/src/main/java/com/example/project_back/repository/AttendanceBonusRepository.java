package com.example.project_back.repository;
import com.example.project_back.entity.AttendanceBonus;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AttendanceBonusRepository extends JpaRepository<AttendanceBonus,Long> {
 java.util.Optional<AttendanceBonus> findByRequestKey(String key);
}
