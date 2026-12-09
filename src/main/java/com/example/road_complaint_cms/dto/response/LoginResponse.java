
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private Long expiresIn;

    private Long userId;
    private String fullName;
    private String email;
    private String roleName;
    private String officerType;
    private boolean superAdmin;
}
