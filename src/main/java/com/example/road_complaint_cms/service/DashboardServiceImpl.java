package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.constants.ComplaintStatusCodes;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.response.DashboardSummaryResponse;
import com.example.road_complaint_cms.iservice.IDashboardService;
import com.example.road_complaint_cms.repository.ComplaintRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements IDashboardService {
    private final ComplaintRepository complaintRepository;
    private final SystemUserRepository systemUserRepository;

    @Override
    public DashboardSummaryResponse getDashboardSummary() {
        Map<String, Long> countsByStatus = new HashMap<>();
        long totalComplaints = 0;

        for (ComplaintRepository.StatusCount statusCount : complaintRepository.countActiveComplaintsByStatus()) {
            countsByStatus.put(statusCount.getStatusCode(), statusCount.getTotal());
            totalComplaints += statusCount.getTotal();
        }

        DashboardSummaryResponse response = new DashboardSummaryResponse();

        response.setTotalComplaints(totalComplaints);
        response.setNewComplaints(countsByStatus.getOrDefault(ComplaintStatusCodes.NEW, 0L));
        response.setInProgressComplaints(countsByStatus.getOrDefault(ComplaintStatusCodes.IN_PROGRESS, 0L));
        response.setResolvedComplaints(countsByStatus.getOrDefault(ComplaintStatusCodes.RESOLVED, 0L));
        response.setRejectedComplaints(countsByStatus.getOrDefault(ComplaintStatusCodes.REJECTED, 0L));
        response.setTotalOfficers(systemUserRepository.countByRole_NameIgnoreCase(RoleNames.OFFICER));

        return response;
    }
}
