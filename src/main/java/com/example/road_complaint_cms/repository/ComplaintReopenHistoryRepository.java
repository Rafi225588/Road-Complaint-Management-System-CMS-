package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.ComplaintReopenHistory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintReopenHistoryRepository extends JpaRepository<ComplaintReopenHistory, Long> {
    List<ComplaintReopenHistory> findAllByComplaintIdOrderByReopenNumberAsc(Long complaintId);

    Optional<ComplaintReopenHistory> findFirstByComplaintIdOrderByReopenNumberDesc(Long complaintId);
}
