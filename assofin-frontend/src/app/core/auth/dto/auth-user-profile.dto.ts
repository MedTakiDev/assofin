import { ApiSchemas } from '@core/api/api-types';

/**
 * Every permission the back end declares, '<domain>:<action>' (ARC-01). Generated from the API
 * (FE-05): the back end lists PermissionRegistry in the contract, so a new permission arrives here
 * with `npm run generate:api`.
 */
export type AppPermission = ApiSchemas['Permission'];

/**
 * The body of GET /users/me (`UserProfile` in the contract, BUG-05). `firstname` and `lastname` may be
 * null or absent (e.g. the bootstrap admin). The back end enforces every permission itself; the
 * front end only uses them to show or hide actions.
 */
export type AuthUserProfileDto = ApiSchemas['UserProfile'];
