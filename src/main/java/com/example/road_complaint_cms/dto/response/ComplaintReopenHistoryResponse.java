package com.example.road_complaint_cms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ComplaintReopenHistoryResponse {

    private Long id;
    private Long complaintId;
    private Integer reopenNumber;
    private String reason;
    private LocalDateTime reopenedAt;
}
