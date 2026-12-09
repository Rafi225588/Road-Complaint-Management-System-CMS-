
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
        name = "complaint_assignments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_complaint_assignments_complaint",
                        columnNames = "complaint_id"
                )
        },
        indexes = {
                @Index(
                        name = "idx_complaint_assignments_assigned_to",
                        columnList = "assigned_to"
                ),
                @Index(
                        name = "idx_complaint_assignments_status",
                        columnList = "status"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ComplaintAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "complaint_id",
            nullable = false,
            unique = true
    )
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private AssignmentStatus status;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = AppClock.nowUtc();
        assignedAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = AppClock.nowUtc();
    }
}
