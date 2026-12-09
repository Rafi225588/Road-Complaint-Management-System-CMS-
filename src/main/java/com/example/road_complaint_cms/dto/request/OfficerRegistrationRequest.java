
package com.example.road_complaint_cms.dto.request;

import com.example.road_complaint_cms.enums.OfficerType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OfficerRegistrationRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name cannot exceed 150 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(?:\\+8801[3-9]\\d{8}|8801[3-9]\\d{8}|01[3-9]\\d{8})$",
            message = "Please provide a valid Bangladesh mobile number"
    )
    private String phoneNumber;

    @NotBlank(message = "Employee ID is required")
    @Size(max = 50, message = "Employee ID cannot exceed 50 characters")
    private String employeeId;

    @NotBlank(message = "Designation is required")
    @Size(max = 150, message = "Designation cannot exceed 150 characters")
    private String designation;

    @NotNull(message = "District is required")
    @Positive(message = "Please select a valid district")
    private Long districtId;

    @NotNull(message = "Officer type is required")
    private OfficerType officerType;
}
