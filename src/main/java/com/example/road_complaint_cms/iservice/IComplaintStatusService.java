package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.RejectComplaintRequest;
import com.example.road_complaint_cms.dto.response.ComplaintStatusResponse;

import java.util.List;

public interface IComplaintStatusService {

    void inProgressComplaint(
            Long complaintId,
            Long systemUserId
    );

    void resolveComplaint(
            Long complaintId,
            Long systemUserId
    );

    void rejectComplaint(
            Long complaintId,
            Long systemUserId,
            RejectComplaintRequest request
    );

    List<ComplaintStatusResponse> getActiveStatuses();
}
