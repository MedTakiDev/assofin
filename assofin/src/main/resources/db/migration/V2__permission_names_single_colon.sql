-- ARC-01: one permission format everywhere, '<domain>:<action>' ('role:read'), as in the front end.
-- Renamed in place: role_permission points to permission.id, so every existing grant is kept.
-- On a fresh database there is nothing to rename yet (rows are created at startup by
-- PermissionInitializer, already in the new format).
update permission
set name       = replace(name, '::', ':'),
    updated_at = now(),
    updated_by = 'flyway:V2'
where name like '%::%';
