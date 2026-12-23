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


export interface AuthUserProfileDto {
  id: string;
  email: string;
  firstname: string;
  lastname: string;
  role: {
    name: string;
    permissions: AppPermission[]; // 👈 Array of granular permissions granted to this user
  };          // e.g., "Finance Manager"
}


//todo refactor the code above to meet the best practices permissions / roles / userProfile
