
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.AcceptAdminInvitationRequest;
import com.example.road_complaint_cms.dto.request.AdminInvitationRequest;

public interface IAdminInvitationService {

    void sendInvitation(AdminInvitationRequest request, Long superAdminId);

    void acceptInvitation(AcceptAdminInvitationRequest request);
}
