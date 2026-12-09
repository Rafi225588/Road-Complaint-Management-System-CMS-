
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.ComplaintStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintStatusRepository
        extends JpaRepository<ComplaintStatus, Long> {

    Optional<ComplaintStatus> findByCodeIgnoreCase(String code);

    List<ComplaintStatus> findAllByActiveTrueOrderByIdAsc();
}
