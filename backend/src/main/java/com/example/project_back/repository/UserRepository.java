package com.example.project_back.repository;

import com.example.project_back.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
  Optional<User> findByPhoneNumber(String phoneNumber);

  Optional<User> findByEmail(String email);

  @Query(
      "SELECT u FROM User u WHERE u.phoneNumber = :identifier OR LOWER(u.email) ="
          + " LOWER(:identifier)")
  Optional<User> findByIdentifier(@Param("identifier") String identifier);

  default Optional<User> findByPhone(String phone) {
    return findByPhoneNumber(phone);
  }

  boolean existsByPhoneNumber(String phoneNumber);

  boolean existsByEmail(String email);

  List<User> findByIsActiveTrue();

  List<User> findByRoleAndIsActiveTrue(String role);

  default boolean existsByPhone(String phone) {
    return existsByPhoneNumber(phone);
  }

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("select u from User u where u.id=:id")
  Optional<User> lockById(@Param("id") Long id);
}
