
package com.example.road_complaint_cms.entity;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.enums.AssignmentStatus;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "complaint_assignment_history",
        indexes = {
                @Index(
                        name = "idx_assignment_history_assignment",
                        columnList = "complaint_assignment_id"
                ),
                @Index(
                        name = "idx_assignment_history_action_time",
                        columnList = "action_at"
                ),
                @Index(
                        name = "idx_assignment_history_performed_by",
                        columnList = "performed_by"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ComplaintAssignmentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "complaint_assignment_id",
            nullable = false
    )
    private ComplaintAssignment complaintAssignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_officer")
    private User fromOfficer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_officer")
    private User toOfficer;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private AssignmentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private AssignmentStatus newStatus;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "action_at", nullable = false)
    private LocalDateTime actionAt;

    @PrePersist
    protected void onCreate() {
        actionAt = AppClock.nowUtc();
    }
}
