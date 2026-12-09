package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.PasswordResetOtp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findFirstByUser_IdOrderByIdDesc(Long systemUserId);
}
