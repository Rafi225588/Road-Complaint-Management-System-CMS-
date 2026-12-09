package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplaintSummaryResponse {

    private long totalComplaints;
    private long newComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long rejectedComplaints;
}