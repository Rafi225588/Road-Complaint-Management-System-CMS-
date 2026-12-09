
package com.example.road_complaint_cms.iservice;

public interface IEmailService {

    void sendOtpEmail(String recipientEmail, String otp);

    void sendAdminInvitationEmail(String recipientEmail, String invitationLink);

    void sendEmailChangeOtp(String recipientEmail, String otp);

    void sendEmailChangeNotification(String oldEmail, String newEmail);

    void sendPasswordResetOtp(String recipientEmail, String otp, int validityMinutes);

    void sendPasswordChangedNotification(String recipientEmail);
}
