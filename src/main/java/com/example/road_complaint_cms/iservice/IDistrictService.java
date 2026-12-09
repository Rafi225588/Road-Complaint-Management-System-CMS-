
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.DistrictOptionResponse;

import java.util.List;

public interface IDistrictService {

    List<DistrictOptionResponse> getDistrictsByDivision(Long divisionId);
}
