
package com.example.road_complaint_cms.dto.response;

import com.example.road_complaint_cms.enums.AssignmentStatus;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ComplaintAssignmentResponse {

    private Long assignmentId;

    private Long complaintId;

    private String trackingNumber;

    private Long assignedToId;

    private String assignedToName;

    private Long assignedById;

    private String assignedByName;

    private AssignmentStatus status;

    private LocalDateTime assignedAt;

    private LocalDateTime updatedAt;
}
