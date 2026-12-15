
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.ChangePasswordRequest;
import com.example.road_complaint_cms.dto.request.RequestEmailChangeRequest;
import com.example.road_complaint_cms.dto.request.UpdateMyProfileRequest;
import com.example.road_complaint_cms.dto.request.VerifyEmailOtpRequest;
import com.example.road_complaint_cms.dto.response.PageResponse;
import com.example.road_complaint_cms.dto.response.SystemUserResponse;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.iservice.IEmailVerificationService;
import com.example.road_complaint_cms.iservice.ISystemUserService;
import com.example.road_complaint_cms.security.AuthenticatedUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/system-users")
@RequiredArgsConstructor
@Validated
public class SystemUserController {

    private final ISystemUserService systemUserService;
    private final IEmailVerificationService emailVerificationService;

    @GetMapping("/officers")
    public ResponseEntity<PageResponse<SystemUserResponse>> getAllOfficers(
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) OfficerType officerType,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                PageResponse.from(
                    systemUserService.getAllOfficers(
                            districtId,
                            officerType,
                            active,
                            pageable,
                            authenticatedUser
                    )
                )
        );
    }

    @GetMapping("/officers/{id}")
    public ResponseEntity<SystemUserResponse> getOfficerById(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                systemUserService.getOfficerById(id, authenticatedUser)
        );
    }

    @PatchMapping("/officers/{id}/status")
    public ResponseEntity<SystemUserResponse> updateOfficerStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                systemUserService.updateOfficerStatus(
                        id,
                        active,
                        authenticatedUser
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<SystemUserResponse> getMyProfile(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                systemUserService.getMyProfile(authenticatedUser)
        );
    }

    @PatchMapping("/me/profile")
    public ResponseEntity<SystemUserResponse> updateMyProfile(
            @Valid @RequestBody UpdateMyProfileRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                systemUserService.updateMyProfile(request, authenticatedUser)
        );
    }

    @PatchMapping("/me/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        systemUserService.changePassword(request, authenticatedUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/email-change/request")
    public ResponseEntity<Void> requestEmailChange(
            @Valid @RequestBody RequestEmailChangeRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        emailVerificationService.requestEmailChange(
                request.getNewEmail(),
                authenticatedUser.getId()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/email-change/verify")
    public ResponseEntity<Void> verifyEmailChange(
            @Valid @RequestBody VerifyEmailOtpRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        emailVerificationService.verifyEmailChangeOtp(
                request,
                authenticatedUser.getId()
        );

        return ResponseEntity.noContent().build();
    }
}
