package com.association.assofin.role.dto.request;

/**
 * The rules for a role name, shared by create and update (BUG-10, from BUG-03): upper case letters,
 * digits and underscores, starting with a letter, at most 50 characters, and never starting with
 * {@code ROLE_}: Spring Security adds that prefix itself, so {@code ROLE_ADMIN} would become
 * {@code ROLE_ROLE_ADMIN}. The pattern allows no spaces, so names never need trimming.
 */
final class RoleNameRules {

    static final String PATTERN = "^(?!ROLE_)[A-Z][A-Z0-9_]*$";
    static final String MESSAGE =
            "must be upper case letters, digits or _, start with a letter, and not start with ROLE_";
    static final int MAX_LENGTH = 50;

    private RoleNameRules() {}
}
