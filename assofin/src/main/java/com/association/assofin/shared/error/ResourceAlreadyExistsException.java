package com.association.assofin.shared.error;

/** 409: the resource would duplicate an existing one, e.g. "Role with name ADMIN already exists". */
public class ResourceAlreadyExistsException extends BusinessException {

    public ResourceAlreadyExistsException(String message) {
        super(BusinessErrorCodes.ENTITY_ALREADY_EXISTS, message);
    }
}
