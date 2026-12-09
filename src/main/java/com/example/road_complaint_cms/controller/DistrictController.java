
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.response.DistrictOptionResponse;
import com.example.road_complaint_cms.iservice.IDistrictService;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/districts")
@RequiredArgsConstructor
@Validated
public class DistrictController {

    private final IDistrictService districtService;

    @GetMapping
    public ResponseEntity<List<DistrictOptionResponse>> getDistrictsByDivision(
            @RequestParam @Positive Long divisionId
    ) {
        return ResponseEntity.ok(districtService.getDistrictsByDivision(divisionId));
    }
}
