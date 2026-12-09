package com.example.road_complaint_cms.entity;

import com.example.road_complaint_cms.util.AppClock;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Entity
@DynamicUpdate
@Table(
        name = "complaints",
        indexes = {
                @Index(name = "idx_complaints_user", columnList = "user_id"),
                @Index(name = "idx_complaints_status", columnList = "status_id"),
                @Index(
                        name = "idx_complaints_location",
                        columnList = "division_id,district_id,upazila_id"
                ),
                @Index(name = "idx_complaints_deleted", columnList = "is_deleted")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class  Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private Division division;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "upazila_id")
    private Upazila upazila;

    @Column(name = "road_name", length = 255)
    private String roadName;

    @Column(name = "road_location", columnDefinition = "TEXT")
    private String roadLocation;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_type_id", nullable = false)
    private ProblemType problemType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private ComplaintStatus status;

    @OneToOne(mappedBy = "complaint", fetch = FetchType.LAZY)
    private ComplaintAssignment assignment;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_by", insertable = false, updatable = false)
    private Long createdById;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by", insertable = false, updatable = false)
    private Long deletedById;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = AppClock.nowUtc();

        if (submittedAt == null) {
            submittedAt = now;
        }

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = AppClock.nowUtc();
    }
}
