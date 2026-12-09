
package com.example.road_complaint_cms.entity;

import com.example.road_complaint_cms.util.AppClock;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "complaint_status_histories",
        indexes = {
                @Index(
                        name = "idx_complaint_status_history_complaint",
                        columnList = "complaint_id"
                ),
                @Index(
                        name = "idx_complaint_status_history_changed_at",
                        columnList = "changed_at"
                ),
                @Index(
                        name = "idx_complaint_status_history_changed_by",
                        columnList = "changed_by"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ComplaintStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_status_id")
    private ComplaintStatus previousStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "new_status_id", nullable = false)
    private ComplaintStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @PrePersist
    protected void onCreate() {
        changedAt = AppClock.nowUtc();
    }
}
