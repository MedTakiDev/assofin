import { components } from './generated/schema';

/**
 * The API's types, generated from the contract (FE-05): `docs/api/openapi.json`, which the back
 * end's OpenApiContractTest keeps equal to the real API. Never edit `generated/`: run
 * `npm run generate:api`. Front-end CI (`npm run check:api`) fails if it is out of date.
 *
 * The names are the contract's public ones (`UserProfile`, `Role`...), not the back end's classes.
 *
 * Who may import what (ESLint, no-restricted-imports):
 * - `generated/`: only this file;
 * - this file: only a feature's model files, `*.model.ts` (or `*.dto.ts` in core/auth), which
 *   name the types for their feature: `export type Role = ApiSchemas['Role'];`.
 * Components and services import those model files, never the API types directly.
 */
export type ApiSchemas = components['schemas'];
