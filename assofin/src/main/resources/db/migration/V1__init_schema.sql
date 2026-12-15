-- =============================================================================
-- V1: initial schema (PER-01)
-- =============================================================================
-- Describes the schema of the JPA entities after stage A3 (PER-02, BUG-01, ARC-04).
-- Hibernate only validates it (ddl-auto: validate). A migration that has been applied anywhere
-- must never be edited: change the schema with a new V2__..., V3__... file.
--
-- Seed data is not here: permissions, roles and the first admin come from the code at startup
-- (bootstrap/), which keeps them in step with the permission enums and the ADMIN_* variables.

-- Ids come from one sequence per table. "increment by 50" must match allocationSize = 50 in the
-- entities: Hibernate reserves 50 ids per call to nextval.
create sequence permission_seq start with 1 increment by 50;
create sequence role_seq start with 1 increment by 50;
create sequence role_permission_seq start with 1 increment by 50;
create sequence users_seq start with 1 increment by 50;

-- A permission name such as 'role::read', synced from the code. Never renamed.
create table permission (
    id         bigint                      not null,
    name       varchar(255)                not null,
    created_at timestamp(6) with time zone not null,
    created_by varchar(255),
    updated_at timestamp(6) with time zone,
    updated_by varchar(255),
    constraint pk_permission primary key (id),
    constraint uk_permission_name unique (name)
);

create table role (
    id         bigint                      not null,
    name       varchar(255)                not null,
    version    bigint                      not null, -- optimistic locking (@Version)
    created_at timestamp(6) with time zone not null,
    created_by varchar(255),
    updated_at timestamp(6) with time zone,
    updated_by varchar(255),
    constraint pk_role primary key (id),
    constraint uk_role_name unique (name)
);

-- One grant: a permission given to a role.
create table role_permission (
    id            bigint                      not null,
    role_id       bigint                      not null,
    permission_id bigint                      not null,
    created_at    timestamp(6) with time zone not null,
    created_by    varchar(255),
    updated_at    timestamp(6) with time zone,
    updated_by    varchar(255),
    constraint pk_role_permission primary key (id),
    constraint uk_role_permission_role_permission unique (role_id, permission_id),
    -- Deleting a role deletes its grants (the application does the same through orphanRemoval).
    constraint fk_role_permission_role foreign key (role_id) references role (id) on delete cascade,
    -- A permission still granted to a role cannot be deleted.
    constraint fk_role_permission_permission foreign key (permission_id) references permission (id)
);

-- The unique constraint above starts with role_id, so it already indexes lookups by role.
create index idx_role_permission_permission_id on role_permission (permission_id);

create table users (
    id             bigint                      not null,
    email          varchar(320)                not null,
    password       varchar(255)                not null, -- a {bcrypt}... hash, never the password
    firstname      varchar(255),
    lastname       varchar(255),
    enabled        boolean                     not null,
    account_locked boolean                     not null,
    role_id        bigint                      not null,
    version        bigint                      not null, -- optimistic locking (@Version)
    created_at     timestamp(6) with time zone not null,
    created_by     varchar(255),
    updated_at     timestamp(6) with time zone,
    updated_by     varchar(255),
    constraint pk_users primary key (id),
    constraint uk_users_email unique (email),
    -- User.normalizeEmail stores emails trimmed and lower-cased; this keeps raw SQL to the same rule,
    -- so the unique constraint can't be bypassed with 'John@x.org' next to 'john@x.org'.
    constraint ck_users_email_normalized check (email = lower(btrim(email))),
    -- A role still assigned to a user cannot be deleted.
    constraint fk_users_role foreign key (role_id) references role (id)
);

create index idx_users_role_id on users (role_id);
