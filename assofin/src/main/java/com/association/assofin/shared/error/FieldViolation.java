package com.association.assofin.shared.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.jspecify.annotations.Nullable;

/**
 * One validation failure in a problem's {@code errors} list. {@code field} is the request field or
 * parameter name, or absent for a rule on the whole object (e.g. "passwords must match"). The
 * rejected value is never included: for a password field it would be the password.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FieldViolation(@Nullable String field, String message) {}
