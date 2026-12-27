import { ApiSchemas } from '@core/api/api-types';

/**
 * The body of POST /auth/login: only a message. The tokens are HttpOnly cookies, never in the
 * body (AUTH-02); the user comes from GET /users/me.
 */
export type AuthResponseDto = ApiSchemas['LoginResponse'];
