export interface paths {
  '/auth/login': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get?: never;
    put?: never;
    post: operations['authenticate'];
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
  '/auth/logout': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get?: never;
    put?: never;
    post: operations['logout'];
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
  '/auth/refresh': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get?: never;
    put?: never;
    /** Renew the session with the refresh cookie */
    post: operations['refresh'];
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
  '/roles': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get: operations['getRoles'];
    put?: never;
    post: operations['create'];
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
  '/roles/{id}': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get?: never;
    put?: never;
    post?: never;
    delete: operations['deleteRole'];
    options?: never;
    head?: never;
    patch: operations['updateRole'];
    trace?: never;
  };
  '/users': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get?: never;
    put?: never;
    /** Create an account */
    post: operations['createUser'];
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
  '/users/me': {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    get: operations['getConnectedUserProfile'];
    put?: never;
    post?: never;
    delete?: never;
    options?: never;
    head?: never;
    patch?: never;
    trace?: never;
  };
}
export type webhooks = Record<string, never>;
export interface components {
  schemas: {
    CreateRoleRequest: {
      name: string;
      permissions: components['schemas']['Permission'][];
    };
    CreateUserRequest: {
      /** Format: email */
      email: string;
      enabled: boolean;
      firstname: string;
      lastname: string;
      password: string;
      /** Format: int64 */
      roleId: number;
    };
    FieldViolation: {
      /** @description Absent for a rule on the whole object */
      field?: string;
      message: string;
    };
    LoginRequest: {
      email: string;
      password: string;
    };
    LoginResponse: {
      message: string;
    };
    PageResponseRole: {
      content: components['schemas']['Role'][];
      /** Format: int32 */
      page: number;
      /** Format: int32 */
      size: number;
      /** Format: int64 */
      totalElements: number;
      /** Format: int32 */
      totalPages: number;
    };
    /**
     * @description A permission, '<domain>:<action>' (ARC-01).
     * @enum {string}
     */
    Permission:
      | 'role:create'
      | 'role:delete'
      | 'role:read'
      | 'role:update'
      | 'user:create'
      | 'user:delete'
      | 'user:read'
      | 'user:update';
    /** @description RFC 9457 Problem Details, the body of every error response */
    ProblemDetail: {
      /**
       * @description Stable error code: branch and translate on it, never on the text
       * @enum {string}
       */
      code:
        | 'BAD_CREDENTIALS'
        | 'AUTHENTICATION_REQUIRED'
        | 'SESSION_EXPIRED'
        | 'ACCESS_DENIED'
        | 'CSRF_TOKEN_INVALID'
        | 'TOO_MANY_ATTEMPTS'
        | 'VALIDATION_FAILED'
        | 'MALFORMED_REQUEST'
        | 'ENDPOINT_NOT_FOUND'
        | 'HTTP_METHOD_NOT_ALLOWED'
        | 'MEDIA_TYPE_NOT_SUPPORTED'
        | 'MEDIA_TYPE_NOT_ACCEPTABLE'
        | 'ENTITY_ALREADY_EXISTS'
        | 'ENTITY_NOT_FOUND'
        | 'DATA_CONFLICT'
        | 'CONCURRENT_MODIFICATION'
        | 'PROTECTED_RESOURCE'
        | 'RESOURCE_IN_USE'
        | 'SERVER_ERROR'
        | 'MAIL_SERVICE_UNAVAILABLE'
        | 'SESSION_STORE_UNAVAILABLE'
        | 'SESSION_REVOCATION_UNAVAILABLE';
      /** @description Client-safe explanation of this occurrence */
      detail: string;
      /** @description 5xx only: the same value as requestId */
      errorId?: string;
      /** @description Validation failures (code VALIDATION_FAILED) only */
      errors?: components['schemas']['FieldViolation'][];
      /** @description Request path */
      instance?: string;
      /** @description The request's X-Request-Id: quote it to support */
      requestId?: string;
      /**
       * Format: int32
       * @description HTTP status
       */
      status: number;
      /** Format: date-time */
      timestamp: string;
      /** @description Fixed title of the code */
      title: string;
      /** @example about:blank */
      type: string;
    };
    Role: {
      /** Format: int64 */
      id: number;
      name: string;
      permissions: components['schemas']['Permission'][];
      system: boolean;
    };
    RoleSummary: {
      name: string;
      permissions: components['schemas']['Permission'][];
    };
    UpdateRoleRequest: {
      name?: string | null;
      permissions?: components['schemas']['Permission'][] | null;
    };
    User: {
      /** Format: date-time */
      createdAt: string;
      email: string;
      enabled: boolean;
      firstname?: string | null;
      /** Format: int64 */
      id: number;
      lastname?: string | null;
      role: string;
    };
    UserProfile: {
      email: string;
      firstname?: string | null;
      /** Format: int64 */
      id: number;
      lastname?: string | null;
      role: components['schemas']['RoleSummary'];
    };
  };
  responses: never;
  parameters: never;
  requestBodies: never;
  headers: never;
  pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
  authenticate: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody: {
      content: {
        'application/json': components['schemas']['LoginRequest'];
      };
    };
    responses: {
      /** @description OK */
      200: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['LoginResponse'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  logout: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody?: never;
    responses: {
      /** @description OK */
      200: {
        headers: {
          [name: string]: unknown;
        };
        content?: never;
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  refresh: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody?: never;
    responses: {
      /** @description Session renewed, or renewed by a concurrent request */
      204: {
        headers: {
          [name: string]: unknown;
        };
        content?: never;
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  getRoles: {
    parameters: {
      query?: {
        /** @description Zero-based page number */
        page?: number;
        /** @description Page size */
        size?: number;
        /** @description Property to sort on */
        sort?: 'id' | 'name' | 'createdAt';
        /** @description Sort direction */
        direction?: 'asc' | 'desc';
      };
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody?: never;
    responses: {
      /** @description OK */
      200: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['PageResponseRole'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  create: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody: {
      content: {
        'application/json': components['schemas']['CreateRoleRequest'];
      };
    };
    responses: {
      /** @description Created */
      201: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['Role'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  deleteRole: {
    parameters: {
      query?: never;
      header?: never;
      path: {
        id: number;
      };
      cookie?: never;
    };
    requestBody?: never;
    responses: {
      /** @description No Content */
      204: {
        headers: {
          [name: string]: unknown;
        };
        content?: never;
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  updateRole: {
    parameters: {
      query?: never;
      header?: never;
      path: {
        id: number;
      };
      cookie?: never;
    };
    requestBody: {
      content: {
        'application/json': components['schemas']['UpdateRoleRequest'];
      };
    };
    responses: {
      /** @description OK */
      200: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['Role'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  createUser: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody: {
      content: {
        'application/json': components['schemas']['CreateUserRequest'];
      };
    };
    responses: {
      /** @description Created */
      201: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['User'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
  getConnectedUserProfile: {
    parameters: {
      query?: never;
      header?: never;
      path?: never;
      cookie?: never;
    };
    requestBody?: never;
    responses: {
      /** @description OK */
      200: {
        headers: {
          [name: string]: unknown;
        };
        content: {
          '*/*': components['schemas']['UserProfile'];
        };
      };
      /** @description Client error. Branch on `code`. */
      '4XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
      /** @description Server error. Quote `errorId` to support. */
      '5XX': {
        headers: {
          [name: string]: unknown;
        };
        content: {
          'application/problem+json': components['schemas']['ProblemDetail'];
        };
      };
    };
  };
}
