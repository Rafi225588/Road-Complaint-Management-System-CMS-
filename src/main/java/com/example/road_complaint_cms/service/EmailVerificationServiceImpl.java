package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.dto.request.VerifyEmailOtpRequest;
import com.example.road_complaint_cms.entity.EmailVerificationOtp;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IComplaintAssignmentService;
import com.example.road_complaint_cms.iservice.IEmailService;
import com.example.road_complaint_cms.iservice.IEmailVerificationService;
import com.example.road_complaint_cms.repository.EmailVerificationOtpRepository;
import com.example.road_complaint_cms.repository.DistrictRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.util.OtpGenerator;
import com.example.road_complaint_cms.util.TextNormalizer;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = IllegalArgumentException.class)
public class EmailVerificationServiceImpl implements IEmailVerificationService {
    private static final int OTP_VALIDITY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

    private static final String RESEND_COOLDOWN_MESSAGE = "Please wait 60 seconds before requesting another OTP";
    private static final String EMAIL_TAKEN_MESSAGE = "This email is already registered with another account";
    private static final String CURRENT_EMAIL_UNVERIFIED_MESSAGE =
            "Your current email must be verified before changing it";

    private final SystemUserRepository systemUserRepository;
    private final EmailVerificationOtpRepository otpRepository;
    private final DistrictRepository districtRepository;
    private final PasswordEncoder passwordEncoder;
    private final IEmailService emailService;
    private final IComplaintAssignmentService complaintAssignmentService;
    private final OtpGenerator otpGenerator;

    @Override
    public void sendRegistrationOtp(User systemUser) {
        EmailVerificationOtp otpRecord = new EmailVerificationOtp();
        otpRecord.setUser(systemUser);

        String otp = issueOtp(otpRecord, AppClock.nowUtc());
        emailService.sendOtpEmail(systemUser.getEmail(), otp);
    }

    @Override
    public void verifyEmailOtp(VerifyEmailOtpRequest request) {
        User systemUser = findUserByEmail(request.getEmail());

        if (systemUser.isEmailVerified()) {
            throw new ConflictException("Email is already verified");
        }

        EmailVerificationOtp otpRecord = findOtpRecord(systemUser.getId(), "OTP record not found");
        verifyOtpCode(otpRecord, request.getOtp());

        if (systemUser.getDistrict() == null || systemUser.getOfficerType() == null) {
            throw new IllegalStateException("Officer registration information is incomplete");
        }

        districtRepository.lockById(systemUser.getDistrict().getId());

        if (systemUserRepository.isDistrictSlotTaken(
                systemUser.getDistrict().getId(),
                systemUser.getOfficerType()
        )) {
            throw new ConflictException(ErrorMessages.OFFICER_SLOT_TAKEN);
        }

        LocalDateTime now = AppClock.nowUtc();
        otpRecord.setUsedAt(now);
        systemUser.setEmailVerified(true);

        if (systemUser.isActive()) {
            systemUser.setDistrictAssignedAt(now);
        }

        otpRepository.save(otpRecord);
        systemUserRepository.save(systemUser);

        complaintAssignmentService.assumeDistrictResponsibilities(systemUser.getId());
    }

    @Override
    public void resendEmailOtp(String email) {
        User systemUser = findUserByEmail(email);

        if (systemUser.isEmailVerified()) {
            throw new ConflictException("Email is already verified");
        }

        EmailVerificationOtp otpRecord = findOtpRecord(systemUser.getId(), "OTP record not found");

        if (otpRecord.getUsedAt() != null) {
            throw new IllegalArgumentException("OTP has already been used");
        }

        LocalDateTime now = AppClock.nowUtc();

        if (isInCooldown(otpRecord, now)) {
            throw new IllegalArgumentException(RESEND_COOLDOWN_MESSAGE);
        }

        String otp = issueOtp(otpRecord, now);
        emailService.sendOtpEmail(systemUser.getEmail(), otp);
    }

    @Override
    public void requestEmailChange(String newEmail, Long systemUserId) {
        User systemUser = findCurrentUser(systemUserId);
        String normalizedEmail = TextNormalizer.normalizeEmail(newEmail);

        if (!systemUser.isEmailVerified()) {
            throw new ConflictException(CURRENT_EMAIL_UNVERIFIED_MESSAGE);
        }

        if (systemUser.getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("New email must be different from your current email");
        }

        if (systemUserRepository.isEmailTaken(normalizedEmail)) {
            throw new ConflictException(EMAIL_TAKEN_MESSAGE);
        }

        LocalDateTime now = AppClock.nowUtc();

        EmailVerificationOtp otpRecord = otpRepository
                .findFirstByUser_IdOrderByIdDesc(systemUserId)
                .orElseGet(() -> {
                    EmailVerificationOtp newRecord = new EmailVerificationOtp();
                    newRecord.setUser(systemUser);
                    return newRecord;
                });

        boolean samePendingEmail = normalizedEmail.equalsIgnoreCase(
                otpRecord.getPendingEmail() == null ? "" : otpRecord.getPendingEmail()
        );

        if (samePendingEmail && otpRecord.getUsedAt() == null && isInCooldown(otpRecord, now)) {
            throw new IllegalArgumentException(RESEND_COOLDOWN_MESSAGE);
        }

        otpRecord.setPendingEmail(normalizedEmail);

        String otp = issueOtp(otpRecord, now);
        emailService.sendEmailChangeOtp(normalizedEmail, otp);
    }

    @Override
    public void verifyEmailChangeOtp(VerifyEmailOtpRequest request, Long systemUserId) {
        User systemUser = findCurrentUser(systemUserId);
        String requestedEmail = TextNormalizer.normalizeEmail(request.getEmail());

        if (!systemUser.isEmailVerified()) {
            throw new ConflictException(CURRENT_EMAIL_UNVERIFIED_MESSAGE);
        }

        EmailVerificationOtp otpRecord = findOtpRecord(systemUserId, "Email change OTP record not found");

        if (otpRecord.getPendingEmail() == null
                || !otpRecord.getPendingEmail().equalsIgnoreCase(requestedEmail)) {
            throw new IllegalArgumentException("No pending email change request found for this email");
        }

        verifyOtpCode(otpRecord, request.getOtp());

        if (systemUserRepository.isEmailTaken(requestedEmail)) {
            throw new ConflictException(EMAIL_TAKEN_MESSAGE);
        }

        String oldEmail = systemUser.getEmail();

        systemUser.setEmail(requestedEmail);
        systemUser.setEmailVerified(true);

        otpRecord.setUsedAt(AppClock.nowUtc());
        otpRecord.setPendingEmail(null);

        systemUserRepository.save(systemUser);
        otpRepository.save(otpRecord);

        emailService.sendEmailChangeNotification(oldEmail, requestedEmail);
    }

    private String issueOtp(EmailVerificationOtp otpRecord, LocalDateTime now) {
        String otp = otpGenerator.generate();

        otpRecord.setOtpHash(passwordEncoder.encode(otp));
        otpRecord.setExpiresAt(now.plusMinutes(OTP_VALIDITY_MINUTES));
        otpRecord.setAttemptCount(0);
        otpRecord.setUsedAt(null);
        otpRecord.setLastSentAt(now);

        otpRepository.save(otpRecord);

        return otp;
    }

    private void verifyOtpCode(EmailVerificationOtp otpRecord, String otp) {
        if (otpRecord.getUsedAt() != null) {
            throw new IllegalArgumentException("OTP has already been used");
        }

        if (!AppClock.nowUtc().isBefore(otpRecord.getExpiresAt())) {
            throw new IllegalArgumentException("OTP has expired");
        }

        if (otpRecord.getAttemptCount() >= MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Maximum OTP attempts exceeded");
        }

        if (!passwordEncoder.matches(otp, otpRecord.getOtpHash())) {
            otpRecord.setAttemptCount(otpRecord.getAttemptCount() + 1);
            otpRepository.save(otpRecord);
            throw new IllegalArgumentException("Invalid OTP");
        }
    }

    private boolean isInCooldown(EmailVerificationOtp otpRecord, LocalDateTime now) {
        return otpRecord.getLastSentAt() != null
                && now.isBefore(otpRecord.getLastSentAt().plusSeconds(RESEND_COOLDOWN_SECONDS));
    }

    private User findUserByEmail(String email) {
        return systemUserRepository
                .findByEmailIgnoreCase(TextNormalizer.normalizeEmail(email))
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.USER_NOT_FOUND));
    }

    private User findCurrentUser(Long systemUserId) {
        if (systemUserId == null) {
            throw new AuthenticationCredentialsNotFoundException(ErrorMessages.AUTHENTICATION_REQUIRED);
        }

        return systemUserRepository
                .findById(systemUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.USER_NOT_FOUND));
    }

    private EmailVerificationOtp findOtpRecord(Long systemUserId, String notFoundMessage) {
        return otpRepository
                .findFirstByUser_IdOrderByIdDesc(systemUserId)
                .orElseThrow(() -> new EntityNotFoundException(notFoundMessage));
    }
}
