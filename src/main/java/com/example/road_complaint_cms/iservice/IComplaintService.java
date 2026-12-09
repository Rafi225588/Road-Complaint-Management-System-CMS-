package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.ComplaintFilterRequest;
import com.example.road_complaint_cms.dto.response.ComplaintResponse;
import com.example.road_complaint_cms.dto.response.ComplaintSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IComplaintService {
    ComplaintResponse getComplaintById(Long id, Long systemUserId);

    void checkReadAccess(Long complaintId, Long systemUserId);

    Page<ComplaintResponse> getAllComplaints(Long systemUserId, Pageable pageable);

    ComplaintResponse getComplaintByTrackingNumber(String trackingNumber, Long systemUserId);

    Page<ComplaintResponse> searchComplaints(
            ComplaintFilterRequest filter,
            Long systemUserId,
            Pageable pageable
    );

    ComplaintSummaryResponse getComplaintSummary(Long systemUserId);

    void deleteComplaint(Long id);
}