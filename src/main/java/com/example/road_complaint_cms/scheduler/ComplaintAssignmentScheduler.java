package com.example.road_complaint_cms.scheduler;

import com.example.road_complaint_cms.constants.ComplaintStatusCodes;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import com.example.road_complaint_cms.iservice.IComplaintAssignmentService;
import com.example.road_complaint_cms.repository.ComplaintRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintAssignmentScheduler {
    private final ComplaintRepository complaintRepository;
    private final IComplaintAssignmentService assignmentService;

    @Scheduled(fixedDelayString = "${app.assignment.scan-interval-ms:30000}")
    public void assignUnassignedComplaints() {
        for (Long complaintId : complaintRepository.findUnassignedComplaintIds(ComplaintStatusCodes.NEW)) {
            assign(complaintId);
        }

        for (Long complaintId : complaintRepository.findComplaintIdsWithAssignmentStatus(
                ComplaintStatusCodes.NEW, AssignmentStatus.COMPLETED)) {
            assign(complaintId);
        }
    }

    private void assign(Long complaintId) {
        try {
            assignmentService.assignComplaint(complaintId);
        } catch (Exception exception) {
            log.error("Failed to assign complaint ID: {}", complaintId, exception);
        }
    }
}
