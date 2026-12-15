package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable JSON shape for paged API responses.
 * Spring Data does not guarantee the JSON layout of PageImpl, so controllers
 * return this DTO instead. Field names match the old PageImpl output the
 * frontend already reads (content, number, size, totalElements, totalPages,
 * first, last, numberOfElements, empty).
 */
@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final int number;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;
    private final int numberOfElements;
    private final boolean empty;

    private PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.number = page.getNumber();
        this.size = page.getSize();
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
        this.first = page.isFirst();
        this.last = page.isLast();
        this.numberOfElements = page.getNumberOfElements();
        this.empty = page.isEmpty();
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page);
    }
}
