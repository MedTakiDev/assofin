package com.association.assofin.shared.error;

import java.util.Objects;

/**
 * Base class of every expected business failure: a missing resource, a duplicate, a broken rule.
 * {@link GlobalExceptionHandler} turns it into a response whose HTTP status comes from {@link
 * #getCode()}, so the status always matches the catalog.
 *
 * <p>The message is shown to the client as is: write it for a user, and never put internal details
 * (SQL, class names, other users' data) in it. Use a subclass, or add one, instead of throwing {@code
 * IllegalArgumentException} or {@code RuntimeException} from a service: those become a 500.
 */
public abstract class BusinessException extends RuntimeException {

    private final BusinessErrorCodes code;

    protected BusinessException(BusinessErrorCodes code, String message) {
        super(Objects.requireNonNull(message, "message"));
        this.code = Objects.requireNonNull(code, "code");
    }

    public BusinessErrorCodes getCode() {
        return code;
    }
}
