
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ComplaintStatusHistoryResponse {

    private Long id;

    private String previousStatus;

    private String newStatus;

    private String changedBy;

    private String remarks;

    private LocalDateTime changedAt;
}
