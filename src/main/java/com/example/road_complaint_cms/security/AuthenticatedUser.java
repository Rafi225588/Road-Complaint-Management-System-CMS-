
package com.example.road_complaint_cms.security;

import com.example.road_complaint_cms.enums.OfficerType;
import lombok.Getter;

@Getter
public class AuthenticatedUser {

    private final Long id;
    private final String email;
    private final String roleName;
    private final OfficerType officerType;
    private final boolean superAdmin;

    public AuthenticatedUser(
            Long id,
            String email,
            String roleName,
            OfficerType officerType,
            boolean superAdmin
    ) {
        this.id = id;
        this.email = email;
        this.roleName = roleName;
        this.officerType = officerType;
        this.superAdmin = superAdmin;
    }
}
