package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.VerifyEmailOtpRequest;
import com.example.road_complaint_cms.entity.User;

public interface IEmailVerificationService {
    void sendRegistrationOtp(User systemUser);

    void verifyEmailOtp(VerifyEmailOtpRequest request);

    void resendEmailOtp(String email);

    void requestEmailChange(String newEmail, Long systemUserId);

    void verifyEmailChangeOtp(VerifyEmailOtpRequest request, Long systemUserId);
}
