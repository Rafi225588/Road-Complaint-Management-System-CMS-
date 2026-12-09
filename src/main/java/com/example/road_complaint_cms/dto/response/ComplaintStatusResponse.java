package com.example.road_complaint_cms.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@JsonPropertyOrder({"active", "code", "id", "name"})
public class ComplaintStatusResponse {
    private Long id;
    private String code;
    private String name;
    private boolean active;
}
