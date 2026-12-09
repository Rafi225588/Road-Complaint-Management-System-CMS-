package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.District;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, Long> {
    List<District> findAllByDivision_IdOrderByDistrictNameAsc(Long divisionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from District d where d.id = :id")
    Optional<District> lockById(@Param("id") Long id);
}
