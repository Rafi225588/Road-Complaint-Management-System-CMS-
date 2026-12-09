package com.example.road_complaint_cms.entity;

import com.example.road_complaint_cms.enums.OfficerType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_role", columnList = "role_id"),
                @Index(name = "idx_users_status", columnList = "is_active,is_deleted")
        }
)
@SQLRestriction("is_system_user = true")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "nid_number", unique = true, length = 17)
    private String nidNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "division_id", nullable = true)
    private Division division;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "district_id", nullable = true)
    private District district;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "upazila_id", nullable = true)
    private Upazila upazila;

    @Column(name = "village_road_area", length = 255)
    private String villageRoadArea;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "is_system_user", nullable = false, columnDefinition = "bit(1) default b'0'")
    private boolean systemUser = false;

    @Column(name = "employee_id", unique = true, length = 50)
    private String employeeId;

    @Column(name = "designation", length = 150)
    private String designation;

    @Enumerated(EnumType.STRING)
    @Column(name = "officer_type", length = 30)
    private OfficerType officerType;

    @Column(name = "district_assigned_at")
    private LocalDateTime districtAssignedAt;

    @Column(name = "is_super_admin", nullable = false, columnDefinition = "bit(1) default b'0'")
    private boolean superAdmin = false;

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public void setEmailVerified(boolean verified) {
        if (!verified) {
            emailVerifiedAt = null;
        } else if (emailVerifiedAt == null) {
            emailVerifiedAt = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }
}
