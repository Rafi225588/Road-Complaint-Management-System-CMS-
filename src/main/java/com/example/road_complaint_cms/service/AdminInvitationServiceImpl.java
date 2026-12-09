package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.request.AcceptAdminInvitationRequest;
import com.example.road_complaint_cms.dto.request.AdminInvitationRequest;
import com.example.road_complaint_cms.entity.AdminInvitation;
import com.example.road_complaint_cms.entity.Role;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IAdminInvitationService;
import com.example.road_complaint_cms.iservice.IEmailService;
import com.example.road_complaint_cms.repository.AdminInvitationRepository;
import com.example.road_complaint_cms.repository.SystemRoleRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.util.TextNormalizer;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminInvitationServiceImpl implements IAdminInvitationService {
    private static final int INVITATION_VALIDITY_HOURS = 24;
    private static final String ACCOUNT_EXISTS_MESSAGE = "An account already exists with this email";

    private final AdminInvitationRepository adminInvitationRepository;
    private final SystemUserRepository systemUserRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final AdminInvitationTokenService tokenService;
    private final IEmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Override
    @PreAuthorize("hasRole('ADMIN') and principal.superAdmin")
    public void sendInvitation(AdminInvitationRequest request, Long superAdminId) {
        User superAdmin = systemUserRepository.findById(superAdminId)
                .orElseThrow(() -> new AccessDeniedException("Super Admin not found"));

        if (!superAdmin.isSuperAdmin()
                || !superAdmin.isActive()
                || !superAdmin.isEmailVerified()
                || superAdmin.getRole() == null
                || !RoleNames.ADMIN.equalsIgnoreCase(superAdmin.getRole().getName())
                || !superAdmin.getRole().isActive()) {
            throw new AccessDeniedException("Only an active Super Admin can send invitations");
        }

        String email = TextNormalizer.normalizeEmail(request.getEmail());

        if (systemUserRepository.isEmailTaken(email)) {
            throw new ConflictException(ACCOUNT_EXISTS_MESSAGE);
        }

        LocalDateTime now = AppClock.nowUtc();

        if (adminInvitationRepository.existsByEmailIgnoreCaseAndAcceptedAtIsNullAndExpiresAtAfter(email, now)) {
            throw new ConflictException("An active invitation already exists for this email");
        }

        String token = tokenService.generateToken();

        AdminInvitation invitation = new AdminInvitation();
        invitation.setEmail(email);
        invitation.setTokenHash(tokenService.hashToken(token));
        invitation.setInvitedBy(superAdmin);
        invitation.setExpiresAt(now.plusHours(INVITATION_VALIDITY_HOURS));

        adminInvitationRepository.save(invitation);

        String invitationLink = frontendBaseUrl.replaceAll("/+$", "")
                + "/accept-admin-invitation?token=" + token;

        emailService.sendAdminInvitationEmail(email, invitationLink);
    }

    @Override
    public void acceptInvitation(AcceptAdminInvitationRequest request) {
        AdminInvitation invitation = adminInvitationRepository
                .findByTokenHash(tokenService.hashToken(request.getToken()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid invitation token"));

        LocalDateTime now = AppClock.nowUtc();

        if (invitation.getAcceptedAt() != null) {
            throw new ConflictException("This invitation has already been accepted");
        }

        if (!invitation.getExpiresAt().isAfter(now)) {
            throw new IllegalArgumentException("This invitation has expired");
        }

        if (systemUserRepository.isEmailTaken(invitation.getEmail())) {
            throw new ConflictException(ACCOUNT_EXISTS_MESSAGE);
        }

        Role adminRole = systemRoleRepository.findByNameIgnoreCase(RoleNames.ADMIN)
                .filter(Role::isActive)
                .orElseThrow(() -> new IllegalStateException("Active ADMIN role not found"));

        User admin = new User();
        admin.setSystemUser(true);
        admin.setFullName(request.getFullName().trim());
        admin.setEmail(invitation.getEmail());
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setPhoneNumber(request.getPhoneNumber());
        admin.setRole(adminRole);
        admin.setSuperAdmin(false);
        admin.setEmailVerified(true);
        admin.setActive(true);

        systemUserRepository.save(admin);

        invitation.setAcceptedAt(now);
        adminInvitationRepository.save(invitation);
    }
}
