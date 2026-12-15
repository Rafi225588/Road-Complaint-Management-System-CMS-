
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.request.ComplaintFilterRequest;
import com.example.road_complaint_cms.dto.response.PageResponse;
import com.example.road_complaint_cms.dto.response.ComplaintResponse;
import com.example.road_complaint_cms.dto.response.ComplaintSummaryResponse;
import com.example.road_complaint_cms.iservice.IComplaintService;
import com.example.road_complaint_cms.security.AuthenticatedUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
@Validated
public class ComplaintController {

    private final IComplaintService complaintService;

    @GetMapping("/summary")
    public ResponseEntity<ComplaintSummaryResponse> getComplaintSummary(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                complaintService.getComplaintSummary(authenticatedUser.getId())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                complaintService.getComplaintById(id, authenticatedUser.getId())
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<ComplaintResponse>> getAllComplaints(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PageableDefault(
                    size = 10,
                    sort = "submittedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                PageResponse.from(
                    complaintService.getAllComplaints(authenticatedUser.getId(), pageable)
                )
        );
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ComplaintResponse> getComplaintByTrackingNumber(
            @PathVariable @NotBlank String trackingNumber,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                complaintService.getComplaintByTrackingNumber(
                        trackingNumber,
                        authenticatedUser.getId()
                )
        );
    }

    @PostMapping("/search")
    public ResponseEntity<PageResponse<ComplaintResponse>> searchComplaints(
            @Valid @RequestBody ComplaintFilterRequest filter,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PageableDefault(
                    size = 4,
                    sort = "submittedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                PageResponse.from(
                    complaintService.searchComplaints(
                            filter,
                            authenticatedUser.getId(),
                            pageable
                    )
                )
        );
    }
}
