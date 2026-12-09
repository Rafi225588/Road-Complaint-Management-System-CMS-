package com.example.road_complaint_cms.dto.request;

import com.example.road_complaint_cms.enums.AssignmentStatus;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ComplaintFilterRequest {
    @Size(max = 50, message = "Tracking number cannot exceed 50 characters")
    private String trackingNumber;

    private Long statusId;

    private AssignmentStatus assignmentStatus;

    private Long divisionId;

    private Long districtId;

    private Long upazilaId;

    private Long problemTypeId;

    private LocalDateTime from;

    private LocalDateTime to;

    @JsonIgnore
    @AssertTrue(message = "From date must be before or equal to To date")
    public boolean isDateRangeValid() {
        return from == null || to == null || !from.isAfter(to);
    }
}
