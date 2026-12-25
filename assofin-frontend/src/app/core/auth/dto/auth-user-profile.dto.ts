/**
 * Every permission the back end declares, in its '<domain>:<action>' format (ARC-01).
 * Keep in sync with the back end's RolePermissions and UserPermissions enums
 * (generating this union from the API is a possible follow-up).
 */
export type AppPermission =
  // Role management
  | 'role:read'
  | 'role:create'
  | 'role:update'
  | 'role:delete'

  // User management
  | 'user:read' // 👈 Evaluated by the Route Guard
  | 'user:create' // 👈 Evaluated by the Component Layer
  | 'user:update' // 👈 Evaluated by the Component Layer
  | 'user:delete'; // 👈 Evaluated by the Component Layer


/**
 * The body of GET /users/me, exactly as the back end sends it (UserProfileResponseDTO, BUG-05).
 * `firstname` and `lastname` may be null (e.g. the bootstrap admin). `permissions` is sorted.
 * The back end enforces every permission itself; the front end only uses them to show or hide actions.
 */
export interface AuthUserProfileDto {
  id: number;
  email: string;
  firstname: string | null;
  lastname: string | null;
  role: {
    name: string;
    permissions: AppPermission[];
  };
}
