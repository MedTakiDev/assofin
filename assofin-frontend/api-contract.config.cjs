/**
 * Where the API contract and the types generated from it live (FE-05). The only place these paths
 * are written: scripts/generate-api.mjs and eslint.config.js read them from here. The back end's
 * side is the `openapi.contract` property in assofin/pom.xml.
 */
module.exports = {
  /** The OpenAPI document the back end's OpenApiContractTest keeps equal to the real API. */
  contract: '../docs/api/openapi.json',
  /** Generated, committed, never edited by hand. */
  generatedDir: 'src/app/core/api/generated',
  generatedFile: 'src/app/core/api/generated/schema.ts',
};
