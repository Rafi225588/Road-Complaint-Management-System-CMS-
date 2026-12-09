package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.EmailVerificationOtp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailVerificationOtpRepository
        extends JpaRepository<EmailVerificationOtp, Long> {
    Optional<EmailVerificationOtp> findFirstByUser_IdOrderByIdDesc(Long systemUserId);
}
