package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.Complaint;
import com.example.road_complaint_cms.enums.AssignmentStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {
    @Override
    @EntityGraph(attributePaths = {"division", "district", "upazila", "problemType", "status", "assignment"})
    Page<Complaint> findAll(Specification<Complaint> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"division", "district", "upazila", "problemType", "status", "assignment"})
    Optional<Complaint> findOne(Specification<Complaint> spec);

    @EntityGraph(attributePaths = {"division", "district", "upazila", "problemType", "status", "assignment"})
    Optional<Complaint> findByIdAndDeletedFalse(Long id);

    @Query("""
            select c.id from Complaint c
            where c.deleted = false
              and upper(c.status.code) = upper(:statusCode)
              and c.assignment is null
            order by c.submittedAt asc
            """)
    List<Long> findUnassignedComplaintIds(@Param("statusCode") String statusCode);

    @Query("""
            select c.id from Complaint c
            join c.assignment a
            where c.deleted = false
              and upper(c.status.code) = upper(:statusCode)
              and a.status = :assignmentStatus
            order by c.submittedAt asc
            """)
    List<Long> findComplaintIdsWithAssignmentStatus(
            @Param("statusCode") String statusCode,
            @Param("assignmentStatus") AssignmentStatus assignmentStatus
    );

    @Query("""
            select upper(s.code) as statusCode, count(c) as total
            from Complaint c left join c.status s
            where c.deleted = false
            group by upper(s.code)
            """)
    List<StatusCount> countActiveComplaintsByStatus();

    interface StatusCount {
        String getStatusCode();

        long getTotal();
    }
}
