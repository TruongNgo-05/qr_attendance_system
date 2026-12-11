package com.example.project_back.entity;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import lombok.*;

@Entity
@Table(name = "shift_registrations")
@Getter
@Setter
@NoArgsConstructor
public class ShiftRegistration {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private Long shiftTemplateId;
  private LocalDate shiftDate;
  private String note;
  private LocalDateTime createdAt;
}
