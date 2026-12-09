
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintResponse {

    private Long id;
    private String trackingNumber;
    private Long userId;
    private String phoneNumber;

    private Long divisionId;
    private String divisionName;

    private Long districtId;
    private String districtName;

    private Long upazilaId;
    private String upazilaName;

    private String roadName;
    private String roadLocation;
    private String title;
    private String description;

    private Long problemTypeId;
    private String problemTypeName;

    private Long statusId;
    private String statusCode;
    private String statusName;
    private String assignmentStatus;

    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;

    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean isDeleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
}
