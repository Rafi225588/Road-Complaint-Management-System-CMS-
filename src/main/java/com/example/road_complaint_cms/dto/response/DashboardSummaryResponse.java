
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardSummaryResponse {

    private Long totalComplaints;

    private Long newComplaints;

    private Long inProgressComplaints;

    private Long resolvedComplaints;

    private Long rejectedComplaints;

    private Long totalOfficers;
}
