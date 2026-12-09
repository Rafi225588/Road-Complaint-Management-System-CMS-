
package com.example.road_complaint_cms.controller;

import com.example.road_complaint_cms.dto.response.DivisionOptionResponse;
import com.example.road_complaint_cms.iservice.IDivisionService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/divisions")
@RequiredArgsConstructor
public class DivisionController {

    private final IDivisionService divisionService;

    @GetMapping
    public ResponseEntity<List<DivisionOptionResponse>> getAllDivisions() {
        return ResponseEntity.ok(divisionService.getAllDivisions());
    }
}
