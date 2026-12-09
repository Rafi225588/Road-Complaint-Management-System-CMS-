
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.AdminInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AdminInvitationRepository extends JpaRepository<AdminInvitation, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AdminInvitation> findByTokenHash(String tokenHash);

    boolean existsByEmailIgnoreCaseAndAcceptedAtIsNullAndExpiresAtAfter(
            String email,
            LocalDateTime now
    );
}
