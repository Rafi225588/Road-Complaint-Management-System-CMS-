
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.ComplaintResponse;
import java.util.List;

public interface IComplaintService {

    ComplaintResponse getComplaintById(Long id);

    List<ComplaintResponse> getAllComplaints();

    ComplaintResponse getComplaintByTrackingNumber(String trackingNumber);

    void deleteComplaint(Long id);

}
