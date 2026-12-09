
package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.dto.response.DivisionOptionResponse;
import com.example.road_complaint_cms.entity.Division;
import com.example.road_complaint_cms.iservice.IDivisionService;
import com.example.road_complaint_cms.repository.DivisionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DivisionServiceImpl implements IDivisionService {

    private final DivisionRepository divisionRepository;

    @Override
    public List<DivisionOptionResponse> getAllDivisions() {

        return divisionRepository.findAllByOrderByDivNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private DivisionOptionResponse mapToResponse(Division division) {

        return new DivisionOptionResponse(
                division.getId(),
                division.getDivName(),
                division.getDivBnName()
        );
    }
}
