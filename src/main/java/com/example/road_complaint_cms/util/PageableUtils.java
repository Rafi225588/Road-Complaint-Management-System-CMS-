package com.example.road_complaint_cms.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtils {
    private static final String ID = "id";

    private PageableUtils() {
    }

    public static Pageable withIdTieBreaker(Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getSort().getOrderFor(ID) != null) {
            return pageable;
        }

        Sort sort = pageable.getSort();
        Sort.Direction direction = sort.stream()
                .findFirst()
                .map(Sort.Order::getDirection)
                .orElse(Sort.Direction.DESC);

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort.and(Sort.by(direction, ID))
        );
    }
}
