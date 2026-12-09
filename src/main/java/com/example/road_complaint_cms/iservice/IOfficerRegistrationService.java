package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.OfficerRegistrationRequest;

public interface IOfficerRegistrationService {

    void registerOfficer(OfficerRegistrationRequest request);
}