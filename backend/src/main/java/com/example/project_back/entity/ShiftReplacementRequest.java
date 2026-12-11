package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import com.example.project_back.constant.RequestStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.*;

@Entity
@Table(name = "shift_replacement_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftReplacementRequest extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "requester_id", nullable = false)
  private User requester;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "assignment_id", nullable = false)
  private ShiftAssignment assignment;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "replacement_user_id", nullable = false)
  private User replacementUser;

  @Column(name = "replacement_date", nullable = false)
  private LocalDate replacementDate;

  @Column(name = "start_time", nullable = false)
  private LocalTime startTime;

  @Column(name = "end_time", nullable = false)
  private LocalTime endTime;

  @Column(name = "reason", length = 255)
  private String reason;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 30)
  @Builder.Default
  private RequestStatus status = RequestStatus.PENDING_PARTNER;

  @Column(name = "partner_response_reason", length = 255)
  private String partnerResponseReason;

  private java.time.LocalDateTime respondedAt;
  private Long adminReviewedBy;
  private Long handoverAttendanceId;
  private Long handoverAssignmentId;
  private Long handoverResultAttendanceId;
  private java.time.LocalDateTime completedAt;

  public String getPartnerResponseNote() {
    return partnerResponseReason;
  }

  public void setPartnerResponseNote(String v) {
    partnerResponseReason = v;
  }
}
