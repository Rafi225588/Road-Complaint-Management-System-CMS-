package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.request.ChangePasswordRequest;
import com.example.road_complaint_cms.dto.request.UpdateMyProfileRequest;
import com.example.road_complaint_cms.dto.response.SystemUserResponse;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IComplaintAssignmentService;
import com.example.road_complaint_cms.iservice.ISystemUserService;
import com.example.road_complaint_cms.repository.DistrictRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.security.AuthenticatedUser;
import com.example.road_complaint_cms.service.support.OfficerAccessPolicy;
import com.example.road_complaint_cms.specification.SystemUserSpecification;
import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.util.PageableUtils;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SystemUserServiceImpl implements ISystemUserService {
    private final SystemUserRepository systemUserRepository;
    private final DistrictRepository districtRepository;
    private final OfficerAccessPolicy accessPolicy;
    private final PasswordEncoder passwordEncoder;
    private final IComplaintAssignmentService complaintAssignmentService;

    @Override
    public Page<SystemUserResponse> getAllOfficers(
            Long districtId,
            OfficerType officerType,
            Boolean active,
            Pageable pageable,
            AuthenticatedUser authenticatedUser
    ) {
        requireAuthenticated(authenticatedUser);

        if (isAdmin(authenticatedUser)) {
            return findOfficers(districtId, officerType, active, pageable);
        }

        if (isMainOfficer(authenticatedUser)) {
            Long ownDistrictId = getOfficerDistrictId(authenticatedUser.getId());
            return findOfficers(ownDistrictId, OfficerType.SUPPORTING_OFFICER, active, pageable);
        }

        throw new AccessDeniedException("You are not allowed to view officers");
    }

    @Override
    public SystemUserResponse getOfficerById(Long id, AuthenticatedUser authenticatedUser) {
        requireAuthenticated(authenticatedUser);

        User officer = findOfficer(id);

        if (isAdmin(authenticatedUser)) {
            return mapToResponse(officer);
        }

        if (isMainOfficer(authenticatedUser)) {
            Long ownDistrictId = getOfficerDistrictId(authenticatedUser.getId());
            Long officerDistrictId = officer.getDistrict() != null
                    ? officer.getDistrict().getId()
                    : null;

            if (officer.getOfficerType() != OfficerType.SUPPORTING_OFFICER
                    || !Objects.equals(ownDistrictId, officerDistrictId)) {
                throw new AccessDeniedException("You are not allowed to view this officer");
            }

            return mapToResponse(officer);
        }

        throw new AccessDeniedException("You are not allowed to view officer details");
    }

    @Override
    @Transactional
    public SystemUserResponse updateOfficerStatus(Long id, boolean active, AuthenticatedUser authenticatedUser) {
        requireAuthenticated(authenticatedUser);

        if (!isAdmin(authenticatedUser)) {
            throw new AccessDeniedException("Only admin can update officer status");
        }

        User officer = findOfficer(id);

        if (active) {
            reactivateOfficer(officer);
        } else {
            deactivateOfficer(officer);
        }

        return mapToResponse(officer);
    }

    @Override
    public SystemUserResponse getMyProfile(AuthenticatedUser authenticatedUser) {
        return mapToResponse(getCurrentUser(authenticatedUser));
    }

    @Override
    @Transactional
    public SystemUserResponse updateMyProfile(UpdateMyProfileRequest request, AuthenticatedUser authenticatedUser) {
        User systemUser = getCurrentUser(authenticatedUser);

        systemUser.setFullName(request.getFullName().trim());
        systemUser.setPhoneNumber(request.getPhoneNumber().trim());

        return mapToResponse(systemUserRepository.save(systemUser));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request, AuthenticatedUser authenticatedUser) {
        User systemUser = getCurrentUser(authenticatedUser);

        if (!passwordEncoder.matches(request.getCurrentPassword(), systemUser.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        if (passwordEncoder.matches(request.getNewPassword(), systemUser.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }

        systemUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        systemUserRepository.save(systemUser);
    }

    private void deactivateOfficer(User officer) {
        officer.setActive(false);
        officer.setDistrictAssignedAt(null);
        systemUserRepository.save(officer);
    }

    private void reactivateOfficer(User officer) {
        boolean needsSlot = officer.isEmailVerified()
                && !accessPolicy.holdsOwnDistrictSlot(officer);

        if (!needsSlot) {
            officer.setActive(true);
            systemUserRepository.save(officer);
            return;
        }

        if (officer.getDistrict() == null || officer.getOfficerType() == null) {
            throw new ConflictException(
                    "Officer district or officer type is missing; the officer cannot be reactivated"
            );
        }

        districtRepository.lockById(officer.getDistrict().getId());

        if (systemUserRepository.isDistrictSlotTaken(
                officer.getDistrict().getId(),
                officer.getOfficerType()
        )) {
            throw new ConflictException(
                    "Another officer already holds the "
                            + formatOfficerType(officer.getOfficerType())
                            + " slot for "
                            + officer.getDistrict().getDistrictName()
                            + ". This officer cannot be reactivated while the slot is occupied."
            );
        }

        officer.setActive(true);
        officer.setDistrictAssignedAt(AppClock.nowUtc());
        systemUserRepository.saveAndFlush(officer);

        complaintAssignmentService.assumeDistrictResponsibilities(officer.getId());
    }

    private Page<SystemUserResponse> findOfficers(
            Long districtId,
            OfficerType officerType,
            Boolean active,
            Pageable pageable
    ) {
        Page<User> officers = systemUserRepository.findAll(
                SystemUserSpecification.withFilters(districtId, officerType, active),
                PageableUtils.withIdTieBreaker(pageable)
        );

        return officers.map(this::mapToResponse);
    }

    private User findOfficer(Long id) {
        return systemUserRepository
                .findByIdAndRole_NameIgnoreCase(id, RoleNames.OFFICER)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.OFFICER_NOT_FOUND));
    }

    private User getCurrentUser(AuthenticatedUser authenticatedUser) {
        requireAuthenticated(authenticatedUser);

        return systemUserRepository
                .findById(authenticatedUser.getId())
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.USER_NOT_FOUND));
    }

    private Long getOfficerDistrictId(Long officerId) {
        return systemUserRepository
                .findById(officerId)
                .filter(accessPolicy::holdsOwnDistrictSlot)
                .map(officer -> officer.getDistrict().getId())
                .orElseThrow(() -> new AccessDeniedException(ErrorMessages.OFFICER_NOT_ASSIGNED_TO_DISTRICT));
    }

    private void requireAuthenticated(AuthenticatedUser authenticatedUser) {
        if (authenticatedUser == null) {
            throw new AuthenticationCredentialsNotFoundException(ErrorMessages.AUTHENTICATION_REQUIRED);
        }
    }

    private boolean isAdmin(AuthenticatedUser user) {
        return RoleNames.ADMIN.equalsIgnoreCase(user.getRoleName());
    }

    private boolean isMainOfficer(AuthenticatedUser user) {
        return RoleNames.OFFICER.equalsIgnoreCase(user.getRoleName())
                && user.getOfficerType() == OfficerType.MAIN_OFFICER;
    }

    private boolean isOfficer(User systemUser) {
        return systemUser.getRole() != null
                && RoleNames.OFFICER.equalsIgnoreCase(systemUser.getRole().getName());
    }

    private String formatOfficerType(OfficerType officerType) {
        return officerType == OfficerType.MAIN_OFFICER ? "Main Officer" : "Supporting Officer";
    }

    private SystemUserResponse mapToResponse(User systemUser) {
        SystemUserResponse response = new SystemUserResponse();

        response.setId(systemUser.getId());
        response.setFullName(systemUser.getFullName());
        response.setEmail(systemUser.getEmail());
        response.setPhoneNumber(systemUser.getPhoneNumber());
        response.setEmployeeId(systemUser.getEmployeeId());
        response.setDesignation(systemUser.getDesignation());

        if (systemUser.getRole() != null) {
            response.setRoleId(systemUser.getRole().getId());
            response.setRoleName(systemUser.getRole().getName());
        }

        if (systemUser.getDistrict() != null) {
            response.setRequestedDistrictId(systemUser.getDistrict().getId());
            response.setRequestedDistrictName(systemUser.getDistrict().getDistrictName());
        }

        if (systemUser.getOfficerType() != null) {
            response.setOfficerType(systemUser.getOfficerType().name());
        }

        response.setEmailVerified(systemUser.isEmailVerified());
        response.setActive(systemUser.isActive());
        response.setLastLoginAt(systemUser.getLastLoginAt());
        response.setCreatedAt(systemUser.getCreatedAt());
        response.setUpdatedAt(systemUser.getUpdatedAt());

        if (isOfficer(systemUser)) {
            boolean holdsSlot = accessPolicy.holdsOwnDistrictSlot(systemUser);
            response.setHoldsDistrictSlot(holdsSlot);
            response.setDistrictAssignedAt(holdsSlot ? systemUser.getDistrictAssignedAt() : null);
        }

        return response;
    }
}
