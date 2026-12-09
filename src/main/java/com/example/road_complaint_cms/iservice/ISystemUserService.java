
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.ChangePasswordRequest;
import com.example.road_complaint_cms.dto.request.UpdateMyProfileRequest;
import com.example.road_complaint_cms.dto.response.SystemUserResponse;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.security.AuthenticatedUser;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ISystemUserService {

    Page<SystemUserResponse> getAllOfficers(
            Long districtId,
            OfficerType officerType,
            Boolean active,
            Pageable pageable,
            AuthenticatedUser authenticatedUser
    );

    SystemUserResponse getOfficerById(
            Long id,
            AuthenticatedUser authenticatedUser
    );

    SystemUserResponse updateOfficerStatus(
            Long id,
            boolean active,
            AuthenticatedUser authenticatedUser
    );

    SystemUserResponse getMyProfile(
            AuthenticatedUser authenticatedUser
    );

    SystemUserResponse updateMyProfile(
            UpdateMyProfileRequest request,
            AuthenticatedUser authenticatedUser
    );

    void changePassword(
            ChangePasswordRequest request,
            AuthenticatedUser authenticatedUser
    );
}
