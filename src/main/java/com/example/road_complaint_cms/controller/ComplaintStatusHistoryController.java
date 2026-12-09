
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.response.ComplaintStatusHistoryResponse;
import com.example.road_complaint_cms.iservice.IComplaintStatusHistoryService;
import com.example.road_complaint_cms.security.AuthenticatedUser;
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
public class ComplaintStatusHistoryController {

    private final IComplaintStatusHistoryService historyService;

    @GetMapping("/{complaintId}/status-history")
    public ResponseEntity<List<ComplaintStatusHistoryResponse>> getComplaintStatusHistory(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(
                historyService.getComplaintStatusHistory(
                        complaintId,
                        authenticatedUser.getId()
                )
        );
    }
}
