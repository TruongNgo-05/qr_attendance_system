package com.example.project_back.repository;

import com.example.project_back.entity.ShopSetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShopSettingRepository extends JpaRepository<ShopSetting, Long> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select s from ShopSetting s where s.settingKey = :key")
  Optional<ShopSetting> lockBySettingKey(@org.springframework.data.repository.query.Param("key") String key);

  Optional<ShopSetting> findBySettingKey(String settingKey);
}
