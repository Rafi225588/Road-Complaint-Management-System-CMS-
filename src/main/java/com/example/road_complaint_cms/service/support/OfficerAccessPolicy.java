package com.example.road_complaint_cms.service.support;

import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.repository.SystemUserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class OfficerAccessPolicy {
    private final SystemUserRepository systemUserRepository;

    public boolean hasActiveAccount(User user) {
        return user != null
                && user.isActive()
                && user.isEmailVerified()
                && user.getRole() != null
                && user.getRole().isActive();
    }

    public boolean hasRole(User user, String roleName) {
        return user != null
                && user.getRole() != null
                && roleName.equalsIgnoreCase(user.getRole().getName());
    }

    public boolean isOfficerAccount(User user) {
        return hasActiveAccount(user) && hasRole(user, RoleNames.OFFICER);
    }

    public boolean isEligibleOfficer(User user, OfficerType officerType) {
        return isOfficerAccount(user) && user.getOfficerType() == officerType;
    }

    public void requireActiveAccount(User user, String message) {
        if (!hasActiveAccount(user)) {
            throw new AccessDeniedException(message);
        }
    }

    public void requireOfficerAccount(User user) {
        if (!isOfficerAccount(user)) {
            throw new AccessDeniedException(ErrorMessages.OFFICER_ACCOUNT_REQUIRED);
        }
    }

    public void requireEligibleOfficer(User user, OfficerType officerType, String message) {
        if (!isEligibleOfficer(user, officerType)) {
            throw new AccessDeniedException(message);
        }
    }

    public void requireDistrictSlot(User officer, Long districtId, OfficerType officerType) {
        if (officer == null || officer.getId() == null || districtId == null || officerType == null) {
            throw new AccessDeniedException(ErrorMessages.OFFICER_NOT_ASSIGNED_TO_DISTRICT);
        }

        boolean holdsSlot = systemUserRepository
                .findDistrictSlotHolder(districtId, officerType)
                .filter(holder -> Objects.equals(holder.getId(), officer.getId()))
                .isPresent();

        if (!holdsSlot) {
            throw new AccessDeniedException(ErrorMessages.OFFICER_NOT_ASSIGNED_TO_DISTRICT);
        }
    }

    public Long requireOfficerDistrictId(User officer) {
        if (officer.getDistrict() == null || officer.getDistrict().getId() == null) {
            throw new AccessDeniedException("Officer district is not assigned");
        }
        return officer.getDistrict().getId();
    }

    public boolean holdsOwnDistrictSlot(User officer) {
        return officer != null
                && officer.getId() != null
                && officer.getDistrict() != null
                && officer.getOfficerType() != null
                && systemUserRepository
                .findDistrictSlotHolder(officer.getDistrict().getId(), officer.getOfficerType())
                .filter(holder -> Objects.equals(holder.getId(), officer.getId()))
                .isPresent();
    }
}
