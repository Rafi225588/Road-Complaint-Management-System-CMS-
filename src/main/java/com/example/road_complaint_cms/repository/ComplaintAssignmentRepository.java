package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.ComplaintAssignment;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import com.example.road_complaint_cms.enums.OfficerType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintAssignmentRepository
        extends JpaRepository<ComplaintAssignment, Long> {
    @EntityGraph(attributePaths = {"complaint", "assignedTo", "assignedBy"})
    Optional<ComplaintAssignment> findByComplaint_Id(Long complaintId);

    @EntityGraph(attributePaths = {"complaint", "assignedTo", "assignedBy"})
    List<ComplaintAssignment> findAllByAssignedTo_IdAndStatusInAndComplaint_DeletedFalseAndComplaint_District_IdOrderByAssignedAtDesc(
            Long systemUserId,
            Collection<AssignmentStatus> statuses,
            Long districtId
    );

    @EntityGraph(attributePaths = {"complaint"})
    List<ComplaintAssignment> findAllByStatusAndComplaint_Status_CodeIgnoreCaseAndComplaint_District_IdOrderByAssignedAtAsc(
            AssignmentStatus assignmentStatus,
            String complaintStatus,
            Long districtId
    );

    List<ComplaintAssignment> findAllByStatusInAndAssignedTo_ActiveFalseAndAssignedTo_OfficerTypeAndComplaint_DeletedFalseAndComplaint_District_IdOrderByAssignedAtAsc(
            Collection<AssignmentStatus> statuses,
            OfficerType officerType,
            Long districtId
    );
}
