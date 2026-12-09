package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.request.OfficerRegistrationRequest;
import com.example.road_complaint_cms.entity.District;
import com.example.road_complaint_cms.entity.Role;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IEmailVerificationService;
import com.example.road_complaint_cms.iservice.IOfficerRegistrationService;
import com.example.road_complaint_cms.repository.DistrictRepository;
import com.example.road_complaint_cms.repository.SystemRoleRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.util.TextNormalizer;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OfficerRegistrationServiceImpl implements IOfficerRegistrationService {
    private final SystemUserRepository systemUserRepository;
    private final SystemRoleRepository systemRoleRepository;
    private final DistrictRepository districtRepository;
    private final PasswordEncoder passwordEncoder;
    private final IEmailVerificationService emailVerificationService;

    @Override
    public void registerOfficer(OfficerRegistrationRequest request) {
        String email = TextNormalizer.normalizeEmail(request.getEmail());
        String employeeId = request.getEmployeeId().trim();

        if (systemUserRepository.isEmailTaken(email)) {
            throw new ConflictException("Email is already registered");
        }

        if (systemUserRepository.existsByEmployeeId(employeeId)) {
            throw new ConflictException("Employee ID is already registered");
        }

        District district = districtRepository.findById(request.getDistrictId())
                .orElseThrow(() -> new EntityNotFoundException("District not found"));

        if (systemUserRepository.isDistrictSlotTaken(
                request.getDistrictId(),
                request.getOfficerType()
        )) {
            throw new ConflictException(ErrorMessages.OFFICER_SLOT_TAKEN);
        }

        Role officerRole = systemRoleRepository
                .findByNameIgnoreCase(RoleNames.OFFICER)
                .orElseThrow(() -> new IllegalStateException("OFFICER role not found"));

        if (!officerRole.isActive()) {
            throw new IllegalStateException("OFFICER role is inactive");
        }

        User systemUser = new User();
        systemUser.setSystemUser(true);
        systemUser.setFullName(request.getFullName().trim());
        systemUser.setEmail(email);
        systemUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        systemUser.setPhoneNumber(normalizePhoneNumber(request.getPhoneNumber()));
        systemUser.setEmployeeId(employeeId);
        systemUser.setDesignation(request.getDesignation().trim());
        systemUser.setRole(officerRole);
        systemUser.setDistrict(district);
        systemUser.setOfficerType(request.getOfficerType());
        systemUser.setEmailVerified(false);
        systemUser.setActive(true);

        emailVerificationService.sendRegistrationOtp(systemUserRepository.save(systemUser));
    }

    private String normalizePhoneNumber(String phoneNumber) {
        String phone = phoneNumber.trim();

        if (phone.startsWith("+880")) {
            return phone;
        }

        if (phone.startsWith("880")) {
            return "+" + phone;
        }

        return "+88" + phone;
    }
}
