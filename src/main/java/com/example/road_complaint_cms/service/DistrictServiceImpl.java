
package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.dto.response.DistrictOptionResponse;
import com.example.road_complaint_cms.entity.District;
import com.example.road_complaint_cms.iservice.IDistrictService;
import com.example.road_complaint_cms.repository.DistrictRepository;
import com.example.road_complaint_cms.repository.DivisionRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DistrictServiceImpl implements IDistrictService {

    private final DistrictRepository districtRepository;
    private final DivisionRepository divisionRepository;

    @Override
    public List<DistrictOptionResponse> getDistrictsByDivision(Long divisionId) {

        if (!divisionRepository.existsById(divisionId)) {
            throw new EntityNotFoundException("Division not found with ID: " + divisionId);
        }

        return districtRepository.findAllByDivision_IdOrderByDistrictNameAsc(divisionId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private DistrictOptionResponse mapToResponse(District district) {

        return new DistrictOptionResponse(
                district.getId(),
                district.getDistrictName(),
                district.getDistrictBanglaName()
        );
    }
}
