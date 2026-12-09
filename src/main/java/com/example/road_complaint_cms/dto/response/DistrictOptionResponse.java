package com.example.road_complaint_cms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DistrictOptionResponse {

    private Long id;
    private String districtName;
    private String districtBanglaName;
}