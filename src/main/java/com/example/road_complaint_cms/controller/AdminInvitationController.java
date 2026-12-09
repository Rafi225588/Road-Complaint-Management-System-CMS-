
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.AcceptAdminInvitationRequest;
import com.example.road_complaint_cms.dto.request.AdminInvitationRequest;
import com.example.road_complaint_cms.iservice.IAdminInvitationService;
import com.example.road_complaint_cms.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin-invitations")
@RequiredArgsConstructor
public class AdminInvitationController {

    private final IAdminInvitationService adminInvitationService;

    @PostMapping
    public ResponseEntity<Void> sendInvitation(
            @Valid @RequestBody AdminInvitationRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {

        adminInvitationService.sendInvitation(
                request,
                authenticatedUser.getId()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/accept")
    public ResponseEntity<Void> acceptInvitation(
            @Valid @RequestBody AcceptAdminInvitationRequest request
    ) {

        adminInvitationService.acceptInvitation(request);

        return ResponseEntity.noContent().build();
    }
}
