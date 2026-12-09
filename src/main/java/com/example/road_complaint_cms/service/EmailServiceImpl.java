package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.exception.EmailSendingException;
import com.example.road_complaint_cms.iservice.IEmailService;

import lombok.RequiredArgsConstructor;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements IEmailService {
    private static final String SUBJECT_PREFIX = "Road Complaint CMS - ";

    private final JavaMailSender mailSender;

    @Override
    public void sendOtpEmail(String recipientEmail, String otp) {
        send(
                recipientEmail,
                "Email Verification",
                "Your email verification OTP is: " + otp +
                        "\n\nThis OTP will expire in 5 minutes." +
                        "\nDo not share this OTP with anyone.",
                "Failed to send verification email"
        );
    }

    @Override
    public void sendAdminInvitationEmail(String recipientEmail, String invitationLink) {
        send(
                recipientEmail,
                "Admin Invitation",
                "You have been invited to join the Road Complaint CMS as an Admin." +
                        "\n\nUse the following link to accept your invitation and set your password:" +
                        "\n" + invitationLink +
                        "\n\nThis invitation will expire in 24 hours." +
                        "\nIf you did not expect this invitation, you can ignore this email.",
                "Failed to send admin invitation email"
        );
    }

    @Override
    public void sendEmailChangeOtp(String recipientEmail, String otp) {
        send(
                recipientEmail,
                "Email Change Verification",
                "You requested to change your Road Complaint CMS account email." +
                        "\n\nYour email change verification OTP is: " + otp +
                        "\n\nThis OTP will expire in 5 minutes." +
                        "\nDo not share this OTP with anyone." +
                        "\n\nIf you did not request this change, you can ignore this email.",
                "Failed to send email change verification OTP"
        );
    }

    @Override
    public void sendEmailChangeNotification(String oldEmail, String newEmail) {
        send(
                oldEmail,
                "Email Change Security Alert",
                "The email address associated with your Road Complaint CMS account has been changed." +
                        "\n\nPrevious email: " + oldEmail +
                        "\nNew email: " + newEmail +
                        "\n\nIf you made this change, no further action is required." +
                        "\n\nIf you did not make this change, please contact the system administrator immediately.",
                "Failed to send email change security notification"
        );
    }

    @Override
    public void sendPasswordResetOtp(String recipientEmail, String otp, int validityMinutes) {
        send(
                recipientEmail,
                "Password Reset Code",
                "We received a request to reset the password for your Road Complaint CMS account." +
                        "\n\nYour password reset code is: " + otp +
                        "\n\nThis code will expire in " + validityMinutes + " minutes." +
                        "\nDo not share this code with anyone." +
                        "\n\nIf you did not request a password reset, you can ignore this email. Your password will not change.",
                "Failed to send password reset email"
        );
    }

    @Override
    public void sendPasswordChangedNotification(String recipientEmail) {
        send(
                recipientEmail,
                "Password Changed",
                "The password for your Road Complaint CMS account has just been reset." +
                        "\n\nIf you made this change, no further action is required." +
                        "\n\nIf you did not make this change, please contact the system administrator immediately.",
                "Failed to send password change notification"
        );
    }

    private void send(String recipientEmail, String subject, String text, String failureMessage) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject(SUBJECT_PREFIX + subject);
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new EmailSendingException(failureMessage, exception);
        }
    }
}
