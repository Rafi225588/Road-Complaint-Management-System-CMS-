package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.constants.ComplaintStatusCodes;
import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.dto.request.RejectComplaintRequest;
import com.example.road_complaint_cms.dto.response.ComplaintStatusResponse;
import com.example.road_complaint_cms.entity.Complaint;
import com.example.road_complaint_cms.entity.ComplaintAssignment;
import com.example.road_complaint_cms.entity.ComplaintAssignmentHistory;
import com.example.road_complaint_cms.entity.ComplaintStatus;
import com.example.road_complaint_cms.entity.ComplaintStatusHistory;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IComplaintStatusService;
import com.example.road_complaint_cms.repository.ComplaintAssignmentHistoryRepository;
import com.example.road_complaint_cms.repository.ComplaintAssignmentRepository;
import com.example.road_complaint_cms.repository.ComplaintRepository;
import com.example.road_complaint_cms.repository.ComplaintStatusHistoryRepository;
import com.example.road_complaint_cms.repository.ComplaintStatusRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.service.support.OfficerAccessPolicy;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintStatusServiceImpl implements IComplaintStatusService {
    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusRepository complaintStatusRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintAssignmentHistoryRepository complaintAssignmentHistoryRepository;
    private final SystemUserRepository systemUserRepository;
    private final OfficerAccessPolicy accessPolicy;

    private record StatusChange(User officer, Complaint complaint, ComplaintAssignment assignment) {
    }

    @Override
    public void inProgressComplaint(Long complaintId, Long systemUserId) {
        StatusChange change = authorizeStatusChange(complaintId, systemUserId);
        validateTransition(change.complaint(), ComplaintStatusCodes.NEW);

        changeStatus(change, ComplaintStatusCodes.IN_PROGRESS, null);
    }

    @Override
    public void resolveComplaint(Long complaintId, Long systemUserId) {
        StatusChange change = authorizeStatusChange(complaintId, systemUserId);
        validateTransition(change.complaint(), ComplaintStatusCodes.IN_PROGRESS);

        changeStatus(change, ComplaintStatusCodes.RESOLVED, null);
        completeAssignment(change);
    }

    @Override
    public void rejectComplaint(Long complaintId, Long systemUserId, RejectComplaintRequest request) {
        StatusChange change = authorizeStatusChange(complaintId, systemUserId);
        validateTransition(change.complaint(), ComplaintStatusCodes.NEW, ComplaintStatusCodes.IN_PROGRESS);

        changeStatus(change, ComplaintStatusCodes.REJECTED, request.getReason().trim());
        completeAssignment(change);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintStatusResponse> getActiveStatuses() {
        return complaintStatusRepository.findAllByActiveTrueOrderByIdAsc()
                .stream()
                .map(status -> new ComplaintStatusResponse(
                        status.getId(),
                        status.getCode(),
                        status.getName(),
                        status.isActive()
                ))
                .toList();
    }

    private StatusChange authorizeStatusChange(Long complaintId, Long systemUserId) {
        User officer = systemUserRepository.findById(systemUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.OFFICER_NOT_FOUND));

        if (!officer.isActive()) {
            throw new AccessDeniedException("Officer account is inactive");
        }

        if (!officer.isEmailVerified()) {
            throw new AccessDeniedException("Officer email is not verified");
        }

        if (!accessPolicy.isOfficerAccount(officer)) {
            throw new AccessDeniedException("Only active Officers can change complaint status");
        }

        if (officer.getOfficerType() != OfficerType.MAIN_OFFICER) {
            throw new AccessDeniedException("Only Main Officers can change complaint status");
        }

        Complaint complaint = complaintRepository.findByIdAndDeletedFalse(complaintId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.COMPLAINT_NOT_FOUND));

        if (complaint.getDistrict() == null) {
            throw new IllegalStateException("Complaint district is missing");
        }

        accessPolicy.requireDistrictSlot(officer, complaint.getDistrict().getId(), OfficerType.MAIN_OFFICER);

        ComplaintAssignment assignment = complaintAssignmentRepository.findByComplaint_Id(complaintId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.ASSIGNMENT_NOT_FOUND));

        if (assignment.getAssignedTo() == null
                || !Objects.equals(assignment.getAssignedTo().getId(), officer.getId())) {
            throw new AccessDeniedException("This complaint is not currently assigned to you");
        }

        if (assignment.getStatus() != AssignmentStatus.ASSIGNED
                && assignment.getStatus() != AssignmentStatus.RETURNED) {
            throw new ConflictException("Complaint is not currently available to the Main Officer");
        }

        return new StatusChange(officer, complaint, assignment);
    }

    private void validateTransition(Complaint complaint, String... allowedStatusCodes) {
        if (complaint.getStatus() == null || !complaint.getStatus().isActive()) {
            throw new ConflictException("Complaint status is missing or inactive");
        }

        String currentStatus = complaint.getStatus().getCode();

        for (String allowedStatusCode : allowedStatusCodes) {
            if (allowedStatusCode.equalsIgnoreCase(currentStatus)) {
                return;
            }
        }

        throw new ConflictException("Invalid complaint status transition from " + currentStatus);
    }

    private void changeStatus(StatusChange change, String newStatusCode, String remarks) {
        Complaint complaint = change.complaint();

        ComplaintStatus newStatus = complaintStatusRepository
                .findByCodeIgnoreCase(newStatusCode)
                .filter(ComplaintStatus::isActive)
                .orElseThrow(() -> new IllegalStateException(
                        "Target complaint status not found or inactive"
                ));

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(complaint);
        history.setPreviousStatus(complaint.getStatus());
        history.setNewStatus(newStatus);
        history.setChangedBy(change.officer());
        history.setRemarks(remarks);

        complaint.setStatus(newStatus);
        complaint.setResolvedAt(ComplaintStatusCodes.RESOLVED.equals(newStatusCode) ? AppClock.nowUtc() : null);

        complaintStatusHistoryRepository.save(history);
        complaintRepository.save(complaint);
    }

    private void completeAssignment(StatusChange change) {
        ComplaintAssignment assignment = change.assignment();
        AssignmentStatus previousStatus = assignment.getStatus();

        assignment.setStatus(AssignmentStatus.COMPLETED);
        complaintAssignmentRepository.save(assignment);

        ComplaintAssignmentHistory history = new ComplaintAssignmentHistory();
        history.setComplaintAssignment(assignment);
        history.setPerformedBy(change.officer());
        history.setFromOfficer(assignment.getAssignedTo());
        history.setToOfficer(null);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(AssignmentStatus.COMPLETED);
        history.setRemarks("Complaint " + AssignmentStatus.COMPLETED);

        complaintAssignmentHistoryRepository.save(history);
    }
}
