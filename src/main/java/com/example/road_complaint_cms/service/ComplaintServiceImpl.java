package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.util.AppClock;
import com.example.road_complaint_cms.constants.ComplaintStatusCodes;
import com.example.road_complaint_cms.constants.ErrorMessages;
import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.dto.request.ComplaintFilterRequest;
import com.example.road_complaint_cms.dto.response.ComplaintResponse;
import com.example.road_complaint_cms.dto.response.ComplaintSummaryResponse;
import com.example.road_complaint_cms.entity.Complaint;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import com.example.road_complaint_cms.enums.OfficerType;
import com.example.road_complaint_cms.iservice.IComplaintService;
import com.example.road_complaint_cms.repository.ComplaintAssignmentHistoryRepository;
import com.example.road_complaint_cms.repository.ComplaintRepository;
import com.example.road_complaint_cms.repository.SystemUserRepository;
import com.example.road_complaint_cms.service.support.OfficerAccessPolicy;
import com.example.road_complaint_cms.specification.ComplaintSpecification;
import com.example.road_complaint_cms.util.PageableUtils;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComplaintServiceImpl implements IComplaintService {
    private static final String NOT_AUTHORIZED_TO_VIEW = "You are not authorized to view complaints";

    private final ComplaintRepository complaintRepository;
    private final SystemUserRepository systemUserRepository;
    private final ComplaintAssignmentHistoryRepository assignmentHistoryRepository;
    private final OfficerAccessPolicy accessPolicy;

    @Override
    public ComplaintResponse getComplaintById(Long id, Long systemUserId) {
        return mapToResponse(findReadableComplaint(id, systemUserId));
    }

    @Override
    public void checkReadAccess(Long complaintId, Long systemUserId) {
        findReadableComplaint(complaintId, systemUserId);
    }

    @Override
    public Page<ComplaintResponse> getAllComplaints(Long systemUserId, Pageable pageable) {
        Specification<Complaint> specification = ComplaintSpecification.isNotDeleted()
                .and(accessSpecification(getUser(systemUserId)));

        return complaintRepository
                .findAll(specification, PageableUtils.withIdTieBreaker(pageable))
                .map(this::mapToResponse);
    }

    @Override
    public ComplaintResponse getComplaintByTrackingNumber(String trackingNumber, Long systemUserId) {
        Specification<Complaint> specification = ComplaintSpecification.isNotDeleted()
                .and(accessSpecification(getUser(systemUserId)))
                .and(ComplaintSpecification.hasTrackingNumber(trackingNumber));

        return complaintRepository.findOne(specification)
                .map(this::mapToResponse)
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.COMPLAINT_NOT_FOUND));
    }

    @Override
    public Page<ComplaintResponse> searchComplaints(
            ComplaintFilterRequest filter,
            Long systemUserId,
            Pageable pageable
    ) {
        Specification<Complaint> specification = ComplaintSpecification.isNotDeleted()
                .and(accessSpecification(getUser(systemUserId)))
                .and(ComplaintSpecification.hasTrackingNumber(filter.getTrackingNumber()))
                .and(ComplaintSpecification.hasStatus(filter.getStatusId()))
                .and(ComplaintSpecification.hasAssignmentStatus(filter.getAssignmentStatus()))
                .and(ComplaintSpecification.hasDivision(filter.getDivisionId()))
                .and(ComplaintSpecification.hasDistrict(filter.getDistrictId()))
                .and(ComplaintSpecification.hasUpazila(filter.getUpazilaId()))
                .and(ComplaintSpecification.hasProblemType(filter.getProblemTypeId()))
                .and(ComplaintSpecification.submittedBetween(filter.getFrom(), filter.getTo()));

        return complaintRepository
                .findAll(specification, PageableUtils.withIdTieBreaker(pageable))
                .map(this::mapToResponse);
    }

    @Override
    public ComplaintSummaryResponse getComplaintSummary(Long systemUserId) {
        Specification<Complaint> baseSpecification = ComplaintSpecification.isNotDeleted()
                .and(accessSpecification(getUser(systemUserId)));

        ComplaintSummaryResponse response = new ComplaintSummaryResponse();

        response.setTotalComplaints(complaintRepository.count(baseSpecification));
        response.setNewComplaints(countByStatus(baseSpecification, ComplaintStatusCodes.NEW));
        response.setInProgressComplaints(countByStatus(baseSpecification, ComplaintStatusCodes.IN_PROGRESS));
        response.setResolvedComplaints(countByStatus(baseSpecification, ComplaintStatusCodes.RESOLVED));
        response.setRejectedComplaints(countByStatus(baseSpecification, ComplaintStatusCodes.REJECTED));

        return response;
    }

    @Override
    @Transactional
    public void deleteComplaint(Long id) {
        Complaint complaint = complaintRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found with id: " + id));

        complaint.setDeleted(true);
        complaint.setDeletedAt(AppClock.nowUtc());

        complaintRepository.save(complaint);
    }

    private Complaint findReadableComplaint(Long complaintId, Long systemUserId) {
        User user = getUser(systemUserId);

        Specification<Complaint> specification = ComplaintSpecification.isNotDeleted()
                .and(accessSpecification(user))
                .and(ComplaintSpecification.hasId(complaintId));

        return complaintRepository.findOne(specification)
                .or(() -> complaintRepository.findByIdAndDeletedFalse(complaintId)
                        .filter(complaint -> wasReturnedBySupportingOfficer(complaint, user)))
                .orElseThrow(() -> new EntityNotFoundException(ErrorMessages.COMPLAINT_NOT_FOUND));
    }

    private boolean wasReturnedBySupportingOfficer(Complaint complaint, User user) {
        return user.getOfficerType() == OfficerType.SUPPORTING_OFFICER
                && user.getDistrict() != null
                && complaint.getDistrict() != null
                && Objects.equals(complaint.getDistrict().getId(), user.getDistrict().getId())
                && complaint.getAssignment() != null
                && assignmentHistoryRepository
                .existsByComplaintAssignment_IdAndFromOfficer_IdAndPerformedBy_IdAndNewStatus(
                        complaint.getAssignment().getId(),
                        user.getId(),
                        user.getId(),
                        AssignmentStatus.RETURNED
                );
    }

    private long countByStatus(Specification<Complaint> baseSpecification, String statusCode) {
        return complaintRepository.count(baseSpecification.and(ComplaintSpecification.hasStatusCode(statusCode)));
    }

    private Specification<Complaint> accessSpecification(User user) {
        accessPolicy.requireActiveAccount(user, "Account is not authorized");

        if (accessPolicy.hasRole(user, RoleNames.ADMIN)) {
            return (root, query, cb) -> cb.conjunction();
        }

        if (!accessPolicy.hasRole(user, RoleNames.OFFICER)
                || user.getOfficerType() == null
                || user.getDistrict() == null) {
            throw new AccessDeniedException(NOT_AUTHORIZED_TO_VIEW);
        }

        Long districtId = user.getDistrict().getId();
        accessPolicy.requireDistrictSlot(user, districtId, user.getOfficerType());

        return user.getOfficerType() == OfficerType.MAIN_OFFICER
                ? ComplaintSpecification.inDistrict(districtId)
                : ComplaintSpecification.forwardedToSupportingOfficer(user.getId());
    }

    private User getUser(Long systemUserId) {
        return systemUserRepository.findById(systemUserId)
                .orElseThrow(() -> new AccessDeniedException(ErrorMessages.USER_NOT_FOUND));
    }

    private ComplaintResponse mapToResponse(Complaint complaint) {
        ComplaintResponse response = new ComplaintResponse();

        response.setId(complaint.getId());
        response.setTrackingNumber(complaint.getTrackingNumber());
        response.setUserId(complaint.getUserId());
        response.setPhoneNumber(complaint.getPhoneNumber());

        if (complaint.getDivision() != null) {
            response.setDivisionId(complaint.getDivision().getId());
            response.setDivisionName(complaint.getDivision().getDivName());
        }

        if (complaint.getDistrict() != null) {
            response.setDistrictId(complaint.getDistrict().getId());
            response.setDistrictName(complaint.getDistrict().getDistrictName());
        }

        if (complaint.getUpazila() != null) {
            response.setUpazilaId(complaint.getUpazila().getId());
            response.setUpazilaName(complaint.getUpazila().getUpazilaName());
        }

        response.setRoadName(complaint.getRoadName());
        response.setRoadLocation(complaint.getRoadLocation());
        response.setTitle(complaint.getTitle());
        response.setDescription(complaint.getDescription());

        if (complaint.getProblemType() != null) {
            response.setProblemTypeId(complaint.getProblemType().getId());
            response.setProblemTypeName(complaint.getProblemType().getName());
        }

        if (complaint.getStatus() != null) {
            response.setStatusId(complaint.getStatus().getId());
            response.setStatusCode(complaint.getStatus().getCode());
            response.setStatusName(complaint.getStatus().getName());
        }

        response.setAssignmentStatus(
                complaint.getAssignment() != null && complaint.getAssignment().getStatus() != null
                        ? complaint.getAssignment().getStatus().name()
                        : null
        );

        response.setSubmittedAt(complaint.getSubmittedAt());
        response.setResolvedAt(complaint.getResolvedAt());
        response.setCreatedBy(complaint.getCreatedById());
        response.setCreatedAt(complaint.getCreatedAt());
        response.setUpdatedAt(complaint.getUpdatedAt());
        response.setIsDeleted(complaint.isDeleted());
        response.setDeletedAt(complaint.getDeletedAt());
        response.setDeletedBy(complaint.getDeletedById());

        return response;
    }
}
