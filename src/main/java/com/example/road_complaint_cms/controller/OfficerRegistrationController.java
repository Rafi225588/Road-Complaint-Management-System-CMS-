
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.OfficerRegistrationRequest;
import com.example.road_complaint_cms.dto.request.ResendEmailOtpRequest;
import com.example.road_complaint_cms.dto.request.VerifyEmailOtpRequest;
import com.example.road_complaint_cms.iservice.IEmailVerificationService;
import com.example.road_complaint_cms.iservice.IOfficerRegistrationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/officers")
@RequiredArgsConstructor
public class OfficerRegistrationController {

    private final IOfficerRegistrationService officerRegistrationService;
    private final IEmailVerificationService emailVerificationService;


    @PostMapping("/register")
    public ResponseEntity<Void> registerOfficer(
            @Valid @RequestBody OfficerRegistrationRequest request
    ) {
        officerRegistrationService.registerOfficer(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(
            @Valid @RequestBody VerifyEmailOtpRequest request
    ) {
        emailVerificationService.verifyEmailOtp(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<Void> resendEmailOtp(
            @Valid @RequestBody ResendEmailOtpRequest request
    ) {
        emailVerificationService.resendEmailOtp(request.getEmail());
        return ResponseEntity.ok().build();
    }
}
