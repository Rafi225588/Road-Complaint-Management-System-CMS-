
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.response.ComplaintAssignmentHistoryResponse;
import com.example.road_complaint_cms.dto.response.ComplaintAssignmentResponse;
import com.example.road_complaint_cms.iservice.IComplaintAssignmentService;
import com.example.road_complaint_cms.security.AuthenticatedUser;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaint-assignments")
@RequiredArgsConstructor
@Validated
public class ComplaintAssignmentController {

    private final IComplaintAssignmentService assignmentService;

    @PostMapping("/{complaintId}/forward")
    public ResponseEntity<Void> forwardToSupportingOfficer(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false) String remarks
    ) {
        assignmentService.forwardToSupportingOfficer(
                complaintId,
                authenticatedUser.getId(),
                remarks
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{complaintId}/return")
    public ResponseEntity<Void> returnToMainOfficer(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false) String remarks
    ) {
        assignmentService.returnToMainOfficer(
                complaintId,
                authenticatedUser.getId(),
                remarks
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<ComplaintAssignmentResponse> getCurrentAssignment(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                assignmentService.getCurrentAssignment(
                        complaintId,
                        authenticatedUser.getId()
                )
        );
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<List<ComplaintAssignmentResponse>> getMyAssignedComplaints(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                assignmentService.getMyAssignedComplaints(authenticatedUser.getId())
        );
    }

    @GetMapping("/my-returned-complaints")
    public ResponseEntity<List<ComplaintAssignmentResponse>> getMyReturnedComplaints(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                assignmentService.getMyReturnedComplaints(authenticatedUser.getId())
        );
    }

    @GetMapping("/{complaintId}/history")
    public ResponseEntity<List<ComplaintAssignmentHistoryResponse>> getAssignmentHistory(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentHistory(
                        complaintId,
                        authenticatedUser.getId()
                )
        );
    }
}
