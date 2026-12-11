package com.example.project_back.entity;

import com.example.project_back.common.BaseEntity;
import com.example.project_back.constant.RequestStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "shift_exchange_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftExchangeRequest extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "requester_id", nullable = false)
  private User requester;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "requester_assignment_id", nullable = false)
  private ShiftAssignment requesterAssignment;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "target_employee_id", nullable = false)
  private User targetEmployee;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "target_assignment_id", nullable = false)
  private ShiftAssignment targetAssignment;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 30)
  @Builder.Default
  private RequestStatus status = RequestStatus.PENDING_PARTNER;

  @Column(name = "requester_reason", length = 255)
  private String requesterReason;

  @Column(name = "partner_response_reason", length = 255)
  private String partnerResponseReason;

  private java.time.LocalDateTime respondedAt;
  private Long adminReviewedBy;

  public String getPartnerResponseNote() {
    return partnerResponseReason;
  }

  public void setPartnerResponseNote(String v) {
    partnerResponseReason = v;
  }

  public String getReason() {
    return requesterReason;
  }
}
