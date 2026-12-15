package com.example.road_complaint_cms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.Immutable;

/**
 * Read-only view of any row in the shared users table, citizens included.
 * Used only to show who made a change (for example a citizen who reopened a complaint in the CRM).
 * Everything else in the CMS keeps using {@link User}, which only sees system users.
 */
@Entity
@Immutable
@Table(name = "users")
@Getter
@NoArgsConstructor
public class UserSummary {

    @Id
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "is_system_user", nullable = false)
    private boolean systemUser;
}
