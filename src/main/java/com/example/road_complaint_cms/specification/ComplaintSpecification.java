
package com.example.road_complaint_cms.specification;

import com.example.road_complaint_cms.entity.Complaint;
import com.example.road_complaint_cms.entity.ComplaintAssignment;
import com.example.road_complaint_cms.enums.AssignmentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class ComplaintSpecification {

    private ComplaintSpecification() {
    }


    public static Specification<Complaint> isNotDeleted() {
        return (root, query, cb) ->
                cb.isFalse(root.get("deleted"));
    }

    public static Specification<Complaint> hasId(Long complaintId) {
        return (root, query, cb) ->
                cb.equal(root.get("id"), complaintId);
    }

    public static Specification<Complaint> hasStatusCode(String statusCode) {
        return (root, query, cb) ->
                cb.equal(cb.upper(root.get("status").get("code")), statusCode.toUpperCase());
    }

    public static Specification<Complaint> inDistrict(Long districtId) {
        return (root, query, cb) ->
                cb.equal(root.get("district").get("id"), districtId);
    }

    public static Specification<Complaint> forwardedToSupportingOfficer(Long officerId) {
        return (root, query, cb) -> {
            var subquery = query.subquery(Long.class);
            var assignment = subquery.from(ComplaintAssignment.class);

            subquery.select(assignment.get("complaint").get("id"))
                    .where(
                            cb.equal(assignment.get("complaint").get("id"), root.get("id")),
                            cb.equal(assignment.get("assignedTo").get("id"), officerId),
                            cb.equal(assignment.get("status"), AssignmentStatus.FORWARDED)
                    );

            return cb.exists(subquery);
        };
    }


    public static Specification<Complaint> hasAssignmentStatus(AssignmentStatus assignmentStatus) {
        return (root, query, cb) -> {
            if (assignmentStatus == null) {
                return cb.conjunction();
            }

            var subquery = query.subquery(Long.class);
            var assignment = subquery.from(ComplaintAssignment.class);

            subquery.select(assignment.get("complaint").get("id"))
                    .where(
                            cb.equal(assignment.get("complaint").get("id"), root.get("id")),
                            cb.equal(assignment.get("status"), assignmentStatus)
                    );

            return cb.exists(subquery);
        };
    }


    public static Specification<Complaint> hasTrackingNumber(String trackingNumber) {
        return (root, query, cb) ->
                trackingNumber == null || trackingNumber.isBlank()
                        ? cb.conjunction()
                        : cb.equal(
                        cb.lower(root.get("trackingNumber")),
                        trackingNumber.trim().toLowerCase()
                );
    }

    public static Specification<Complaint> hasStatus(Long statusId) {
        return (root, query, cb) ->
                statusId == null ? cb.conjunction()
                        : cb.equal(root.get("status").get("id"), statusId);
    }

    public static Specification<Complaint> hasDivision(Long divisionId) {
        return (root, query, cb) ->
                divisionId == null ? cb.conjunction()
                        : cb.equal(root.get("division").get("id"), divisionId);
    }

    public static Specification<Complaint> hasDistrict(Long districtId) {
        return (root, query, cb) ->
                districtId == null ? cb.conjunction()
                        : cb.equal(root.get("district").get("id"), districtId);
    }

    public static Specification<Complaint> hasUpazila(Long upazilaId) {
        return (root, query, cb) ->
                upazilaId == null ? cb.conjunction()
                        : cb.equal(root.get("upazila").get("id"), upazilaId);
    }

    public static Specification<Complaint> hasProblemType(Long problemTypeId) {
        return (root, query, cb) ->
                problemTypeId == null ? cb.conjunction()
                        : cb.equal(root.get("problemType").get("id"), problemTypeId);
    }

    public static Specification<Complaint> submittedBetween(
            LocalDateTime from,
            LocalDateTime to
    ) {
        return (root, query, cb) -> {
            if (from != null && to != null) {
                return cb.between(root.get("submittedAt"), from, to);
            } else if (from != null) {
                return cb.greaterThanOrEqualTo(root.get("submittedAt"), from);
            } else if (to != null) {
                return cb.lessThanOrEqualTo(root.get("submittedAt"), to);
            }
            return cb.conjunction();
        };
    }
}
