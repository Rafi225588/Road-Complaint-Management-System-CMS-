package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.dto.request.ResetPasswordRequest;
import com.example.road_complaint_cms.entity.PasswordResetOtp;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.iservice.IEmailService;
import com.example.road_complaint_cms.iservice.IPasswordResetService;
import com.example.road_complaint_cms.repository.PasswordResetOtpRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.util.OtpGenerator;
import com.example.road_complaint_cms.util.TextNormalizer;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = IllegalArgumentException.class)
public class PasswordResetServiceImpl implements IPasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    static final int OTP_VALIDITY_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_SENDS_PER_WINDOW = 5;
    private static final int SEND_WINDOW_MINUTES = 60;

    private static final String INVALID_CODE_MESSAGE =
            "The reset code is incorrect or has expired. Check the code or request a new one.";

    private final SystemUserRepository systemUserRepository;
    private final PasswordResetOtpRepository passwordResetOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final IEmailService emailService;
    private final OtpGenerator otpGenerator;

    @Override
    public void requestPasswordReset(String email) {
        String normalizedEmail = TextNormalizer.normalizeEmail(email);
        String otp = otpGenerator.generate();
        String otpHash = passwordEncoder.encode(otp);

        Optional<User> eligibleUser = systemUserRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .filter(user -> user.isActive() && user.isEmailVerified());

        if (eligibleUser.isEmpty()) {
            return;
        }

        User systemUser = eligibleUser.get();
        LocalDateTime now = AppClock.nowUtc();

        PasswordResetOtp resetOtp = passwordResetOtpRepository
                .findFirstByUser_IdOrderByIdDesc(systemUser.getId())
                .orElseGet(() -> {
                    PasswordResetOtp newRecord = new PasswordResetOtp();
                    newRecord.setUser(systemUser);
                    newRecord.setSendWindowStartedAt(now);
                    return newRecord;
                });

        if (resetOtp.getLastSentAt() != null &&
                now.isBefore(resetOtp.getLastSentAt().plusSeconds(RESEND_COOLDOWN_SECONDS))) {
            return;
        }

        if (resetOtp.getSendWindowStartedAt() == null
                || !now.isBefore(resetOtp.getSendWindowStartedAt().plusMinutes(SEND_WINDOW_MINUTES))) {
            resetOtp.setSendWindowStartedAt(now);
            resetOtp.setSendCount(0);
        }

        if (resetOtp.getSendCount() >= MAX_SENDS_PER_WINDOW) {
            log.warn("Password reset rate limit reached for user id {}", systemUser.getId());
            return;
        }

        resetOtp.setOtpHash(otpHash);
        resetOtp.setExpiresAt(now.plusMinutes(OTP_VALIDITY_MINUTES));
        resetOtp.setUsedAt(null);
        resetOtp.setAttemptCount(0);
        resetOtp.setLastSentAt(now);
        resetOtp.setSendCount(resetOtp.getSendCount() + 1);

        passwordResetOtpRepository.save(resetOtp);

        Long userId = systemUser.getId();
        String recipient = systemUser.getEmail();
        sendAfterCommit(
                () -> emailService.sendPasswordResetOtp(recipient, otp, OTP_VALIDITY_MINUTES),
                "password reset code",
                userId
        );
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirm password do not match"
            );
        }

        String normalizedEmail = TextNormalizer.normalizeEmail(request.getEmail());

        User systemUser = systemUserRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .filter(user -> user.isActive() && user.isEmailVerified())
                .orElseThrow(() -> new IllegalArgumentException(INVALID_CODE_MESSAGE));

        PasswordResetOtp resetOtp = passwordResetOtpRepository
                .findFirstByUser_IdOrderByIdDesc(systemUser.getId())
                .orElseThrow(() -> new IllegalArgumentException(INVALID_CODE_MESSAGE));

        if (resetOtp.getUsedAt() != null ||
                !AppClock.nowUtc().isBefore(resetOtp.getExpiresAt())) {
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        if (resetOtp.getAttemptCount() >= MAX_ATTEMPTS) {
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        if (!passwordEncoder.matches(request.getOtp(), resetOtp.getOtpHash())) {
            resetOtp.setAttemptCount(resetOtp.getAttemptCount() + 1);
            passwordResetOtpRepository.save(resetOtp);
            throw new IllegalArgumentException(INVALID_CODE_MESSAGE);
        }

        if (passwordEncoder.matches(request.getNewPassword(), systemUser.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "New password must be different from your current password"
            );
        }

        systemUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        resetOtp.setUsedAt(AppClock.nowUtc());

        systemUserRepository.save(systemUser);
        passwordResetOtpRepository.save(resetOtp);

        String recipient = systemUser.getEmail();
        sendAfterCommit(
                () -> emailService.sendPasswordChangedNotification(recipient),
                "password changed notification",
                systemUser.getId()
        );
    }

    private void sendAfterCommit(Runnable send, String description, Long userId) {
        Runnable sendSafely = () -> {
            try {
                send.run();
            } catch (RuntimeException exception) {
                log.error("Failed to send {} to user id {}", description, userId, exception);
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    CompletableFuture.runAsync(sendSafely);
                }
            });
        } else {
            CompletableFuture.runAsync(sendSafely);
        }
    }}
