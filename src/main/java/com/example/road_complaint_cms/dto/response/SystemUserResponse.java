
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class SystemUserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String employeeId;
    private String designation;
    private Long roleId;
    private String roleName;
    private Long requestedDistrictId;
    private String requestedDistrictName;
    private String officerType;
    private Boolean emailVerified;
    private Boolean active;
    private Boolean holdsDistrictSlot;
    private LocalDateTime districtAssignedAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
