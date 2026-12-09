
package com.example.road_complaint_cms.specification;

import com.example.road_complaint_cms.constants.RoleNames;
import com.example.road_complaint_cms.entity.User;
import com.example.road_complaint_cms.enums.OfficerType;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public final class SystemUserSpecification {

    private SystemUserSpecification() {
    }


    public static Specification<User> withFilters(
            Long districtId,
            OfficerType officerType,
            Boolean active
    ) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(
                    criteriaBuilder.equal(
                            criteriaBuilder.lower(
                                    root.get("role").get("name")
                            ),
                            RoleNames.OFFICER.toLowerCase()
                    )
            );

            if (districtId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("district").get("id"),
                                districtId
                        )
                );
            }

            if (officerType != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("officerType"),
                                officerType
                        )
                );
            }

            if (active != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("active"),
                                active
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
