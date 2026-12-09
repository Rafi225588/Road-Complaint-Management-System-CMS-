
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.response.DivisionOptionResponse;

import java.util.List;

public interface IDivisionService {

    List<DivisionOptionResponse> getAllDivisions();
}
