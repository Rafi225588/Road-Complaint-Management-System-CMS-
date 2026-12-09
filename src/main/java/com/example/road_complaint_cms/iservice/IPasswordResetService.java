package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.ResetPasswordRequest;

public interface IPasswordResetService {
    void requestPasswordReset(String email);

    void resetPassword(ResetPasswordRequest request);
}
