package com.example.road_complaint_cms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(
        name = "email_verification_otps",
        indexes = {
                @Index(
                        name = "idx_email_verification_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_email_verification_expires",
                        columnList = "expires_at"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EmailVerificationOtp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "otp_hash", nullable = false, length = 255)
    private String otpHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount = 0;

    @Column(name = "is_verified", nullable = false)
    private boolean verified = false;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "is_used", nullable = false)
    private boolean used = false;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "pending_email", length = 150)
    private String pendingEmail;

    @Column(name = "last_sent_at")
    private LocalDateTime lastSentAt;

    @PreUpdate
    protected void onUpdate() {
        syncUsedFlags();
    }

    private void syncUsedFlags() {
        used = usedAt != null;
        verified = usedAt != null;
        verifiedAt = usedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneOffset.UTC);
        }

        if (lastSentAt == null) {
            lastSentAt = createdAt;
        }
        syncUsedFlags();
    }
}
