package com.association.assofin.role.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.util.Objects;

/**
 * Query parameters of {@code GET /roles}. Every parameter is optional (BUG-09): a missing one gets
 * its default in the compact constructor, before validation runs. {@code Integer}, not {@code int},
 * so "missing" is not silently 0.
 *
 * <p>Only the whitelisted properties can be sorted on, so a client can't sort on an arbitrary (or
 * unindexed) column.
 */
public record RolePageRequestDTO(
        @Schema(description = "Zero-based page number", defaultValue = "0") @Min(0)
        Integer page,

        @Schema(description = "Page size", defaultValue = "20", maximum = "100") @Min(1) @Max(MAX_SIZE)
        Integer size,

        @Schema(
                description = "Property to sort on",
                allowableValues = {"id", "name", "createdAt"},
                defaultValue = "id")
        @Pattern(regexp = "id|name|createdAt", message = "must be one of: id, name, createdAt")
        String sort,

        @Schema(
                description = "Sort direction",
                allowableValues = {"asc", "desc"},
                defaultValue = "asc")
        @Pattern(regexp = "asc|desc", message = "must be asc or desc")
        String direction) {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public RolePageRequestDTO {
        page = Objects.requireNonNullElse(page, 0);
        size = Objects.requireNonNullElse(size, DEFAULT_SIZE);
        sort = Objects.requireNonNullElse(sort, "id");
        direction = Objects.requireNonNullElse(direction, "asc");
    }
}
