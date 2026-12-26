import { permissionGuard } from './permission-guard';

describe('permissionGuard', () => {
  // permissionGuard is a factory: permissionGuard('role') is the guard for the role:read permission.
  // Its redirects are tested with TST-01 (front end, stage B7).
  it('builds a guard for a feature', () => {
    expect(permissionGuard('role')).toBeTypeOf('function');
  });
});
