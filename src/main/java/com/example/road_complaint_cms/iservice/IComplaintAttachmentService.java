package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.ComplaintAttachmentResponse;
import com.example.road_complaint_cms.dto.response.ComplaintReopenHistoryResponse;

import org.springframework.core.io.Resource;

import java.util.List;

public interface IComplaintAttachmentService {
    List<ComplaintAttachmentResponse> getAttachments(Long complaintId, Long systemUserId);

    AttachmentFile getAttachmentFile(Long complaintId, Long attachmentId, Long systemUserId);

    List<ComplaintReopenHistoryResponse> getReopenHistory(Long complaintId, Long systemUserId);

    record AttachmentFile(Resource resource, String fileName, String contentType, long size) {
    }
}
