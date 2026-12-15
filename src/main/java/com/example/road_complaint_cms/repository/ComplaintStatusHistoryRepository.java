
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.ComplaintStatusHistory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintStatusHistoryRepository
        extends JpaRepository<ComplaintStatusHistory, Long> {

    @EntityGraph(attributePaths = {"previousStatus", "newStatus", "changedByActor"})
    List<ComplaintStatusHistory>
    findAllByComplaint_IdOrderByChangedAtAsc(Long complaintId);
}
