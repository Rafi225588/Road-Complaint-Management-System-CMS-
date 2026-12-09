
package com.example.road_complaint_cms.dto.response;

import com.example.road_complaint_cms.enums.AssignmentStatus;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ComplaintAssignmentHistoryResponse {

    private Long id;

    private Long complaintId;

    private Long performedById;

    private String performedByName;

    private Long fromOfficerId;

    private String fromOfficerName;

    private Long toOfficerId;

    private String toOfficerName;

    private AssignmentStatus previousStatus;

    private AssignmentStatus newStatus;

    private String remarks;

    private LocalDateTime actionAt;
}
