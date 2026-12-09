package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.ComplaintAssignmentHistoryResponse;
import com.example.road_complaint_cms.dto.response.ComplaintAssignmentResponse;

import java.util.List;

public interface IComplaintAssignmentService {
    void assignComplaint(Long complaintId);

    void assignPendingComplaintsToMainOfficer(Long districtId);

    void assumeDistrictResponsibilities(Long officerId);

    void forwardToSupportingOfficer(
            Long complaintId,
            Long mainOfficerId,
            String remarks
    );

    void returnToMainOfficer(
            Long complaintId,
            Long supportingOfficerId,
            String remarks
    );

    ComplaintAssignmentResponse getCurrentAssignment(
            Long complaintId,
            Long systemUserId
    );

    List<ComplaintAssignmentResponse> getMyAssignedComplaints(
            Long systemUserId
    );

    List<ComplaintAssignmentResponse> getMyReturnedComplaints(
            Long systemUserId
    );

    List<ComplaintAssignmentHistoryResponse> getAssignmentHistory(
            Long complaintId,
            Long systemUserId
    );
}
