package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.response.ComplaintAttachmentResponse;
import com.example.road_complaint_cms.dto.response.ComplaintReopenHistoryResponse;
import com.example.road_complaint_cms.iservice.IComplaintAttachmentService;
import com.example.road_complaint_cms.security.AuthenticatedUser;

import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
@Validated
public class ComplaintAttachmentController {
    private final IComplaintAttachmentService attachmentService;

    @GetMapping("/{complaintId}/attachments")
    public ResponseEntity<List<ComplaintAttachmentResponse>> getAttachments(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(attachmentService.getAttachments(complaintId, authenticatedUser.getId()));
    }

    @GetMapping("/{complaintId}/attachments/{attachmentId}/file")
    public ResponseEntity<Resource> getAttachmentFile(
            @PathVariable @Positive Long complaintId,
            @PathVariable @Positive Long attachmentId,
            @RequestParam(defaultValue = "false") boolean download,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        IComplaintAttachmentService.AttachmentFile file =
                attachmentService.getAttachmentFile(complaintId, attachmentId, authenticatedUser.getId());

        ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .contentLength(file.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.resource());
    }

    @GetMapping("/{complaintId}/reopen-history")
    public ResponseEntity<List<ComplaintReopenHistoryResponse>> getReopenHistory(
            @PathVariable @Positive Long complaintId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return ResponseEntity.ok(attachmentService.getReopenHistory(complaintId, authenticatedUser.getId()));
    }
}
