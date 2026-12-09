
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.ComplaintAssignmentHistory;
import com.example.road_complaint_cms.enums.AssignmentStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintAssignmentHistoryRepository
        extends JpaRepository<ComplaintAssignmentHistory, Long> {

    @EntityGraph(attributePaths = {
            "complaintAssignment", "complaintAssignment.complaint", "performedBy", "fromOfficer", "toOfficer"
    })
    List<ComplaintAssignmentHistory>
    findAllByComplaintAssignment_IdOrderByActionAtAsc(Long assignmentId);

    @EntityGraph(attributePaths = {
            "complaintAssignment",
            "complaintAssignment.complaint",
            "complaintAssignment.assignedTo",
            "complaintAssignment.assignedBy"
    })
    List<ComplaintAssignmentHistory>
    findAllByFromOfficer_IdAndPerformedBy_IdAndNewStatusAndComplaintAssignment_Complaint_DeletedFalseAndComplaintAssignment_Complaint_District_IdOrderByActionAtDesc(
            Long officerId,
            Long performedById,
            AssignmentStatus status,
            Long districtId
    );

    boolean existsByComplaintAssignment_IdAndFromOfficer_IdAndPerformedBy_IdAndNewStatus(
            Long assignmentId,
            Long officerId,
            Long performedById,
            AssignmentStatus status
    );
}
