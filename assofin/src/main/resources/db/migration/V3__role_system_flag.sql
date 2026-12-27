-- BUG-10: mark the roles the application needs (SystemRole: ADMIN, USER). The API refuses to rename
-- or delete a system role, and to change ADMIN's permissions: a renamed ADMIN stops the application
-- at the next start (AdminUserInitializer finds no ADMIN user but the admin email taken).
alter table role add column system boolean not null default false;

update role
set system     = true,
    updated_at = now(),
    updated_by = 'flyway:V3'
where name in ('ADMIN', 'USER');
