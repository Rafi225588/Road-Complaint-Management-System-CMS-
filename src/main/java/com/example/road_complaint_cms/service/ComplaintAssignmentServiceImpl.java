package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.constants.ComplaintStatusCodes;
import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.response.ComplaintAssignmentHistoryResponse;
import com.example.road_complaint_cms.dto.response.ComplaintAssignmentResponse;
import com.example.road_complaint_cms.entity.Complaint;
import com.example.road_complaint_cms.entity.ComplaintAssignment;
import com.example.road_complaint_cms.entity.ComplaintAssignmentHistory;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IComplaintAssignmentService;
import com.example.road_complaint_cms.repository.ComplaintAssignmentHistoryRepository;
import com.example.road_complaint_cms.repository.ComplaintAssignmentRepository;
import com.example.road_complaint_cms.repository.ComplaintRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.service.support.OfficerAccessPolicy;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintAssignmentServiceImpl implements IComplaintAssignmentService {
    private static final String HANDOVER_REMARKS =
            "Reassigned to replacement officer after previous officer was deactivated";

    private static final String REOPENED_REMARKS =
            "Complaint reopened by citizen";

    private static final String INELIGIBLE_OFFICER_MESSAGE =
            "Officer account is inactive, unverified or has insufficient permissions";

    private static final Set<AssignmentStatus> MAIN_OFFICER_STATUSES =
            Set.of(AssignmentStatus.ASSIGNED, AssignmentStatus.RETURNED);

    private static final Set<AssignmentStatus> SUPPORTING_OFFICER_STATUSES =
            Set.of(AssignmentStatus.FORWARDED);

    private final ComplaintRepository complaintRepository;
    private final ComplaintAssignmentRepository assignmentRepository;
    private final ComplaintAssignmentHistoryRepository historyRepository;
    private final SystemUserRepository systemUserRepository;
    private final OfficerAccessPolicy accessPolicy;

    @Override
    public void assignComplaint(Long complaintId) {
        Complaint complaint = complaintRepository
                .findByIdAndDeletedFalse(requireComplaintId(complaintId))
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.COMPLAINT_NOT_FOUND));

        Optional<ComplaintAssignment> existingAssignment =
                assignmentRepository.findByComplaint_Id(complaintId);

        if (existingAssignment.isPresent() && isReopened(complaint, existingAssignment.get())) {
            reassignReopenedComplaint(complaint, existingAssignment.get());
            return;
        }

        if (existingAssignment.isPresent()
                && existingAssignment.get().getStatus() != AssignmentStatus.PENDING_ASSIGNMENT) {
            return;
        }

        if (complaint.getStatus() == null
                || !ComplaintStatusCodes.NEW.equalsIgnoreCase(complaint.getStatus().getCode())) {
            throw new ConflictException("Only NEW complaints can be assigned");
        }

        ComplaintAssignment assignment = existingAssignment.orElseGet(() -> {
            ComplaintAssignment newAssignment = new ComplaintAssignment();
            newAssignment.setComplaint(complaint);
            return newAssignment;
        });

        assignToMainOfficer(complaint, assignment);
    }

    @Override
    public void assignPendingComplaintsToMainOfficer(Long districtId) {
        if (districtId == null) {
            throw new IllegalArgumentException("District ID is required");
        }

        assignmentRepository
                .findAllByStatusAndComplaint_Status_CodeIgnoreCaseAndComplaint_District_IdOrderByAssignedAtAsc(
                        AssignmentStatus.PENDING_ASSIGNMENT,
                        ComplaintStatusCodes.NEW,
                        districtId
                )
                .forEach(assignment -> assignToMainOfficer(assignment.getComplaint(), assignment));
    }

    @Override
    public void assumeDistrictResponsibilities(Long officerId) {
        User officer = getSystemUser(officerId);
        OfficerType officerType = officer.getOfficerType();

        if (officerType == null
                || officer.getDistrict() == null
                || !accessPolicy.isEligibleOfficer(officer, officerType)) {
            return;
        }

        Long districtId = officer.getDistrict().getId();
        accessPolicy.requireDistrictSlot(officer, districtId, officerType);

        if (officerType == OfficerType.MAIN_OFFICER) {
            assignPendingComplaintsToMainOfficer(districtId);
        }

        List<ComplaintAssignment> heldByInactiveOfficers = assignmentRepository
                .findAllByStatusInAndAssignedTo_ActiveFalseAndAssignedTo_OfficerTypeAndComplaint_DeletedFalseAndComplaint_District_IdOrderByAssignedAtAsc(
                        activeStatusesFor(officerType),
                        officerType,
                        districtId
                );

        for (ComplaintAssignment assignment : heldByInactiveOfficers) {
            User previousHolder = assignment.getAssignedTo();
            AssignmentStatus status = assignment.getStatus();

            assignment.setAssignedTo(officer);
            ComplaintAssignment savedAssignment = assignmentRepository.save(assignment);

            saveHistory(savedAssignment, null, previousHolder, officer, status, status, HANDOVER_REMARKS);
        }
    }

    @Override
    public void forwardToSupportingOfficer(Long complaintId, Long mainOfficerId, String remarks) {
        ComplaintAssignment assignment = getAssignment(complaintId);
        Long districtId = getComplaintDistrictId(assignment.getComplaint());

        User mainOfficer = getSystemUser(mainOfficerId);
        accessPolicy.requireEligibleOfficer(mainOfficer, OfficerType.MAIN_OFFICER, INELIGIBLE_OFFICER_MESSAGE);
        accessPolicy.requireDistrictSlot(mainOfficer, districtId, OfficerType.MAIN_OFFICER);

        if (!MAIN_OFFICER_STATUSES.contains(assignment.getStatus())) {
            throw new ConflictException("Complaint cannot be forwarded in its current assignment status");
        }

        if (!isAssignedTo(assignment, mainOfficerId)) {
            throw new AccessDeniedException(
                    "Only the currently assigned Main Officer can forward this complaint"
            );
        }

        User supportingOfficer = systemUserRepository
                .findDistrictSlotHolder(districtId, OfficerType.SUPPORTING_OFFICER)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Supporting Officer not found for this district"
                ));

        accessPolicy.requireEligibleOfficer(
                supportingOfficer,
                OfficerType.SUPPORTING_OFFICER,
                INELIGIBLE_OFFICER_MESSAGE
        );

        moveAssignment(
                assignment,
                mainOfficer,
                supportingOfficer,
                AssignmentStatus.FORWARDED,
                remarks
        );
    }

    @Override
    public void returnToMainOfficer(Long complaintId, Long supportingOfficerId, String remarks) {
        ComplaintAssignment assignment = getAssignment(complaintId);
        Long districtId = getComplaintDistrictId(assignment.getComplaint());

        User supportingOfficer = getSystemUser(supportingOfficerId);
        accessPolicy.requireEligibleOfficer(
                supportingOfficer,
                OfficerType.SUPPORTING_OFFICER,
                INELIGIBLE_OFFICER_MESSAGE
        );
        accessPolicy.requireDistrictSlot(supportingOfficer, districtId, OfficerType.SUPPORTING_OFFICER);

        if (assignment.getStatus() != AssignmentStatus.FORWARDED) {
            throw new ConflictException("Only a forwarded complaint can be returned");
        }

        if (!isAssignedTo(assignment, supportingOfficerId)) {
            throw new AccessDeniedException(
                    "Only the currently assigned Supporting Officer can return this complaint"
            );
        }

        User mainOfficer = systemUserRepository
                .findDistrictSlotHolder(districtId, OfficerType.MAIN_OFFICER)
                .orElseThrow(() -> new EntityNotFoundException("Main Officer mapping not found"));

        accessPolicy.requireEligibleOfficer(mainOfficer, OfficerType.MAIN_OFFICER, INELIGIBLE_OFFICER_MESSAGE);

        moveAssignment(
                assignment,
                supportingOfficer,
                mainOfficer,
                AssignmentStatus.RETURNED,
                remarks
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintAssignmentResponse getCurrentAssignment(Long complaintId, Long systemUserId) {
        ComplaintAssignment assignment = getAssignment(complaintId);
        validateAssignmentReadAccess(getSystemUser(systemUserId), assignment);

        return mapToAssignmentResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignmentResponse> getMyAssignedComplaints(Long systemUserId) {
        User currentUser = getSystemUser(systemUserId);
        accessPolicy.requireOfficerAccount(currentUser);

        OfficerType officerType = currentUser.getOfficerType();

        if (officerType == null
                || currentUser.getDistrict() == null
                || currentUser.getDistrict().getId() == null) {
            throw new AccessDeniedException("Officer type or district is not assigned to this account");
        }

        Long districtId = currentUser.getDistrict().getId();
        accessPolicy.requireDistrictSlot(currentUser, districtId, officerType);

        return assignmentRepository
                .findAllByAssignedTo_IdAndStatusInAndComplaint_DeletedFalseAndComplaint_District_IdOrderByAssignedAtDesc(
                        systemUserId,
                        activeStatusesFor(officerType),
                        districtId
                )
                .stream()
                .map(this::mapToAssignmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignmentResponse> getMyReturnedComplaints(Long systemUserId) {
        User currentUser = getSystemUser(systemUserId);
        accessPolicy.requireOfficerAccount(currentUser);

        if (currentUser.getOfficerType() != OfficerType.SUPPORTING_OFFICER) {
            throw new AccessDeniedException("Only Supporting Officers can view returned complaints");
        }

        Long districtId = accessPolicy.requireOfficerDistrictId(currentUser);
        accessPolicy.requireDistrictSlot(currentUser, districtId, OfficerType.SUPPORTING_OFFICER);

        List<ComplaintAssignmentHistory> returnedHistories = historyRepository
                .findAllByFromOfficer_IdAndPerformedBy_IdAndNewStatusAndComplaintAssignment_Complaint_DeletedFalseAndComplaintAssignment_Complaint_District_IdOrderByActionAtDesc(
                        systemUserId,
                        systemUserId,
                        AssignmentStatus.RETURNED,
                        districtId
                );

        Map<Long, ComplaintAssignment> uniqueAssignments = new LinkedHashMap<>();

        for (ComplaintAssignmentHistory history : returnedHistories) {
            ComplaintAssignment assignment = history.getComplaintAssignment();

            if (assignment != null) {
                uniqueAssignments.putIfAbsent(assignment.getId(), assignment);
            }
        }

        return uniqueAssignments.values().stream()
                .map(this::mapToAssignmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignmentHistoryResponse> getAssignmentHistory(Long complaintId, Long systemUserId) {
        ComplaintAssignment assignment = getAssignment(complaintId);
        validateAssignmentReadAccess(getSystemUser(systemUserId), assignment);

        return historyRepository
                .findAllByComplaintAssignment_IdOrderByActionAtAsc(assignment.getId())
                .stream()
                .map(this::mapToHistoryResponse)
                .toList();
    }

    private void assignToMainOfficer(Complaint complaint, ComplaintAssignment assignment) {
        Long districtId = getComplaintDistrictId(complaint);

        Optional<User> mainOfficer = systemUserRepository
                .findDistrictSlotHolder(districtId, OfficerType.MAIN_OFFICER)
                .filter(officer -> accessPolicy.isEligibleOfficer(officer, OfficerType.MAIN_OFFICER));

        if (mainOfficer.isEmpty()) {
            createPendingAssignment(assignment);
            return;
        }

        AssignmentStatus previousStatus = assignment.getStatus();

        assignment.setAssignedTo(mainOfficer.get());
        assignment.setStatus(AssignmentStatus.ASSIGNED);

        ComplaintAssignment savedAssignment = assignmentRepository.save(assignment);

        saveHistory(
                savedAssignment,
                null,
                null,
                mainOfficer.get(),
                previousStatus,
                AssignmentStatus.ASSIGNED,
                null
        );
    }

    private boolean isReopened(Complaint complaint, ComplaintAssignment assignment) {
        return assignment.getStatus() == AssignmentStatus.COMPLETED
                && complaint.getStatus() != null
                && ComplaintStatusCodes.NEW.equalsIgnoreCase(complaint.getStatus().getCode());
    }

    private void reassignReopenedComplaint(Complaint complaint, ComplaintAssignment assignment) {
        User previousHolder = assignment.getAssignedTo();

        Optional<User> mainOfficer = systemUserRepository
                .findDistrictSlotHolder(getComplaintDistrictId(complaint), OfficerType.MAIN_OFFICER)
                .filter(officer -> accessPolicy.isEligibleOfficer(officer, OfficerType.MAIN_OFFICER));

        AssignmentStatus newStatus = mainOfficer.isPresent()
                ? AssignmentStatus.ASSIGNED
                : AssignmentStatus.PENDING_ASSIGNMENT;

        assignment.setAssignedTo(mainOfficer.orElse(null));
        assignment.setStatus(newStatus);

        ComplaintAssignment savedAssignment = assignmentRepository.save(assignment);

        saveHistory(
                savedAssignment,
                null,
                previousHolder,
                mainOfficer.orElse(null),
                AssignmentStatus.COMPLETED,
                newStatus,
                REOPENED_REMARKS
        );
    }

    private void createPendingAssignment(ComplaintAssignment assignment) {
        if (assignment.getId() != null) {
            return;
        }

        assignment.setStatus(AssignmentStatus.PENDING_ASSIGNMENT);
        ComplaintAssignment savedAssignment = assignmentRepository.save(assignment);

        saveHistory(savedAssignment, null, null, null, null, AssignmentStatus.PENDING_ASSIGNMENT, null);
    }

    private void moveAssignment(
            ComplaintAssignment assignment,
            User fromOfficer,
            User toOfficer,
            AssignmentStatus newStatus,
            String remarks
    ) {
        AssignmentStatus previousStatus = assignment.getStatus();

        assignment.setAssignedTo(toOfficer);
        assignment.setStatus(newStatus);

        ComplaintAssignment savedAssignment = assignmentRepository.save(assignment);

        saveHistory(savedAssignment, fromOfficer, fromOfficer, toOfficer, previousStatus, newStatus, remarks);
    }

    private ComplaintAssignment getAssignment(Long complaintId) {
        ComplaintAssignment assignment = assignmentRepository
                .findByComplaint_Id(requireComplaintId(complaintId))
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.ASSIGNMENT_NOT_FOUND));

        if (assignment.getComplaint() == null || assignment.getComplaint().isDeleted()) {
            throw new EntityNotFoundException(ErrorMessages.COMPLAINT_NOT_FOUND);
        }

        return assignment;
    }

    private User getSystemUser(Long systemUserId) {
        if (systemUserId == null) {
            throw new IllegalArgumentException("System user ID is required");
        }

        return systemUserRepository.findById(systemUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.USER_NOT_FOUND));
    }

    private Long requireComplaintId(Long complaintId) {
        if (complaintId == null) {
            throw new IllegalArgumentException("Complaint ID is required");
        }

        return complaintId;
    }

    private boolean isAssignedTo(ComplaintAssignment assignment, Long officerId) {
        return assignment.getAssignedTo() != null
                && Objects.equals(assignment.getAssignedTo().getId(), officerId);
    }

    private Set<AssignmentStatus> activeStatusesFor(OfficerType officerType) {
        return officerType == OfficerType.MAIN_OFFICER
                ? MAIN_OFFICER_STATUSES
                : SUPPORTING_OFFICER_STATUSES;
    }

    private void validateAssignmentReadAccess(User currentUser, ComplaintAssignment assignment) {
        accessPolicy.requireActiveAccount(currentUser, "Active and verified account is required");

        if (accessPolicy.hasRole(currentUser, RoleNames.ADMIN)) {
            return;
        }

        if (!accessPolicy.hasRole(currentUser, RoleNames.OFFICER)) {
            throw new AccessDeniedException("You do not have permission to view this assignment");
        }

        OfficerType officerType = currentUser.getOfficerType();

        if (officerType == null) {
            throw new AccessDeniedException("Officer type is not assigned");
        }

        Long districtId = getComplaintDistrictId(assignment.getComplaint());
        accessPolicy.requireDistrictSlot(currentUser, districtId, officerType);

        if (officerType == OfficerType.MAIN_OFFICER) {
            return;
        }

        boolean isCurrentlyForwardedToUser = isAssignedTo(assignment, currentUser.getId())
                && assignment.getStatus() == AssignmentStatus.FORWARDED;

        boolean hasReturnedThisComplaint = historyRepository
                .existsByComplaintAssignment_IdAndFromOfficer_IdAndPerformedBy_IdAndNewStatus(
                        assignment.getId(),
                        currentUser.getId(),
                        currentUser.getId(),
                        AssignmentStatus.RETURNED
                );

        if (!isCurrentlyForwardedToUser && !hasReturnedThisComplaint) {
            throw new AccessDeniedException(
                    "Supporting Officer can only view complaints forwarded to them or returned by them"
            );
        }
    }

    private Long getComplaintDistrictId(Complaint complaint) {
        if (complaint == null || complaint.getDistrict() == null || complaint.getDistrict().getId() == null) {
            throw new IllegalStateException("Complaint district information is missing");
        }

        return complaint.getDistrict().getId();
    }

    private ComplaintAssignmentResponse mapToAssignmentResponse(ComplaintAssignment assignment) {
        if (assignment == null || assignment.getComplaint() == null) {
            throw new IllegalStateException("Assignment or its complaint information is missing");
        }

        Complaint complaint = assignment.getComplaint();
        ComplaintAssignmentResponse response = new ComplaintAssignmentResponse();

        response.setAssignmentId(assignment.getId());
        response.setComplaintId(complaint.getId());
        response.setTrackingNumber(complaint.getTrackingNumber());

        if (assignment.getAssignedTo() != null) {
            response.setAssignedToId(assignment.getAssignedTo().getId());
            response.setAssignedToName(assignment.getAssignedTo().getFullName());
        }

        if (assignment.getAssignedBy() != null) {
            response.setAssignedById(assignment.getAssignedBy().getId());
            response.setAssignedByName(assignment.getAssignedBy().getFullName());
        }

        response.setStatus(assignment.getStatus());
        response.setAssignedAt(assignment.getAssignedAt());
        response.setUpdatedAt(assignment.getUpdatedAt());

        return response;
    }

    private ComplaintAssignmentHistoryResponse mapToHistoryResponse(ComplaintAssignmentHistory history) {
        if (history == null
                || history.getComplaintAssignment() == null
                || history.getComplaintAssignment().getComplaint() == null) {
            throw new IllegalStateException("Assignment history or its complaint information is missing");
        }

        ComplaintAssignmentHistoryResponse response = new ComplaintAssignmentHistoryResponse();

        response.setId(history.getId());
        response.setComplaintId(history.getComplaintAssignment().getComplaint().getId());

        if (history.getPerformedBy() != null) {
            response.setPerformedById(history.getPerformedBy().getId());
            response.setPerformedByName(history.getPerformedBy().getFullName());
        }

        if (history.getFromOfficer() != null) {
            response.setFromOfficerId(history.getFromOfficer().getId());
            response.setFromOfficerName(history.getFromOfficer().getFullName());
        }

        if (history.getToOfficer() != null) {
            response.setToOfficerId(history.getToOfficer().getId());
            response.setToOfficerName(history.getToOfficer().getFullName());
        }

        response.setPreviousStatus(history.getPreviousStatus());
        response.setNewStatus(history.getNewStatus());
        response.setRemarks(history.getRemarks());
        response.setActionAt(history.getActionAt());

        return response;
    }

    private void saveHistory(
            ComplaintAssignment assignment,
            User performedBy,
            User fromOfficer,
            User toOfficer,
            AssignmentStatus previousStatus,
            AssignmentStatus newStatus,
            String remarks
    ) {
        ComplaintAssignmentHistory history = new ComplaintAssignmentHistory();

        history.setComplaintAssignment(assignment);
        history.setPerformedBy(performedBy);
        history.setFromOfficer(fromOfficer);
        history.setToOfficer(toOfficer);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);

        historyRepository.save(history);
    }
}
