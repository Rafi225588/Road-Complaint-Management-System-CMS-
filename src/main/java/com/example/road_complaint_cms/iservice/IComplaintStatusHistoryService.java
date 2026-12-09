
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.ComplaintStatusHistoryResponse;

import java.util.List;

public interface IComplaintStatusHistoryService {

    List<ComplaintStatusHistoryResponse> getComplaintStatusHistory(
            Long complaintId,
            Long systemUserId
    );
}
