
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

    private Integer divisionId;
    private Integer districtId;
    private Integer upazilaId;

    private String roadName;
    private String roadLocation;
    private String title;
    private String description;

    private Long problemTypeId;
    private Long statusId;

    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;

    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean isDeleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
}
