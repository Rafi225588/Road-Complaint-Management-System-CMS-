package com.example.road_complaint_cms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "complaint_reopen_histories")
@Getter
@NoArgsConstructor
public class ComplaintReopenHistory {
    @Id
    private Long id;

    @Column(name = "complaint_id", nullable = false)
    private Long complaintId;

    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "reopen_number", nullable = false)
    private Integer reopenNumber;

    @Column(name = "reopened_at", nullable = false)
    private LocalDateTime reopenedAt;
}
