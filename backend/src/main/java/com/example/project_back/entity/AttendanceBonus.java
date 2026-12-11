package com.example.project_back.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="attendance_bonuses") @Getter @Setter @NoArgsConstructor
public class AttendanceBonus {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long attendanceId;
 private Long userId;
 @Column(precision=14,scale=2,nullable=false) private BigDecimal amount;
 @Column(length=20,nullable=false) private String paymentMode;
 private LocalDate payrollMonth;
 @Column(length=500,nullable=false) private String reason;
 private Long grantedBy;
 private LocalDateTime createdAt;
 @Column(length=64,nullable=false,unique=true) private String requestKey;
}
