package com.association.assofin.shared.error;

/** 404: the requested resource doesn't exist, e.g. "Role with id 5 not found". */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(BusinessErrorCodes.ENTITY_NOT_FOUND, message);
    }
}
