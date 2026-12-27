package com.association.assofin.shared.web;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * One page of a list endpoint, for every feature (BUG-09). A stable JSON shape of our own instead of
 * Spring Data's {@code Page}, whose serialized form is an internal detail Spring warns against
 * exposing.
 *
 * @param content the items of this page
 * @param page zero-based page number
 * @param size the requested page size
 * @param totalElements number of items over all pages
 * @param totalPages number of pages
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    /** Maps a Spring Data page; {@code mapper} runs on each element, so call it inside the transaction. */
    public static <E, T> PageResponse<T> from(Page<E> page, Function<? super E, ? extends T> mapper) {
        List<T> content = page.getContent().stream().<T>map(mapper).toList();
        return new PageResponse<>(
                content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
