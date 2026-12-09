
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.RejectComplaintRequest;
import com.example.road_complaint_cms.dto.response.ComplaintStatusResponse;
import com.example.road_complaint_cms.iservice.IComplaintStatusService;
import com.example.road_complaint_cms.security.AuthenticatedUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
@Validated
public class ComplaintStatusController {

    private final IComplaintStatusService complaintStatusService;

    @GetMapping("/statuses")
    public ResponseEntity<List<ComplaintStatusResponse>> getActiveStatuses() {
        return ResponseEntity.ok(
                complaintStatusService.getActiveStatuses()
        );
    }

    @PostMapping("/{complaintId}/in-progress")
    public ResponseEntity<Void> markAsInProgress(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        complaintStatusService.inProgressComplaint(
                complaintId,
                authenticatedUser.getId()
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{complaintId}/resolve")
    public ResponseEntity<Void> resolveComplaint(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        complaintStatusService.resolveComplaint(
                complaintId,
                authenticatedUser.getId()
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{complaintId}/reject")
    public ResponseEntity<Void> rejectComplaint(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody RejectComplaintRequest request
    ) {
        complaintStatusService.rejectComplaint(
                complaintId,
                authenticatedUser.getId(),
                request
        );

        return ResponseEntity.ok().build();
    }
}
