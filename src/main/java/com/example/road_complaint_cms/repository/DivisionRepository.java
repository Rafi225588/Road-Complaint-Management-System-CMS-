
package com.example.road_complaint_cms.repository;

import com.example.road_complaint_cms.entity.Division;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {

    List<Division> findAllByOrderByDivNameAsc();
}
