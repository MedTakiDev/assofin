package com.association.assofin.shared.error;

/**
 * A business rule refused the request, e.g. "System roles cannot be deleted" ({@link
 * BusinessErrorCodes#PROTECTED_RESOURCE}) or "the role is still assigned to 3 users" ({@link
 * BusinessErrorCodes#RESOURCE_IN_USE}). The status comes from the code.
 */
public class BusinessRuleException extends BusinessException {

    public BusinessRuleException(BusinessErrorCodes code, String message) {
        super(code, message);
    }
}
