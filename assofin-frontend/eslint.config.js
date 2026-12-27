// @ts-check
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');
const apiContract = require('./api-contract.config.cjs');

// FE-05: the generated API types stay behind each feature's model files. Patterns cover the alias
// and relative paths.
const generatedTypes = {
  group: ['@core/api/generated', '@core/api/generated/*', '**/api/generated', '**/api/generated/*'],
  message: 'Import the API types through @core/api/api-types, in a *.model.ts file.',
};
const apiTypes = {
  group: ['@core/api/api-types', '**/api/api-types'],
  message:
    "Only a feature's *.model.ts (or core/auth *.dto.ts) imports the API types; import that model file instead.",
};

module.exports = defineConfig([
  // Generated from the API contract (npm run generate:api, FE-05): not written by hand, not linted.
  { ignores: [`${apiContract.generatedDir}/**`] },
  {
    files: ['**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommended,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    processor: angular.processInlineTemplates,
    rules: {
      // FE-08: logs go through the app's logger (LOG-01 front end), and types are never switched off.
      'no-console': 'error',
      '@typescript-eslint/no-explicit-any': 'error',
      '@angular-eslint/directive-selector': [
        'error',
        {
          type: 'attribute',
          prefix: 'app',
          style: 'camelCase',
        },
      ],
      '@angular-eslint/component-selector': [
        'error',
        {
          type: 'element',
          prefix: 'app',
          style: 'kebab-case',
        },
      ],
    },
  },
  // FE-05: who may import the API types (see core/api/api-types.ts).
  {
    files: ['src/**/*.ts'],
    rules: { 'no-restricted-imports': ['error', { patterns: [generatedTypes, apiTypes] }] },
  },
  {
    files: ['src/**/*.model.ts', 'src/app/core/auth/dto/*.dto.ts'],
    rules: { 'no-restricted-imports': ['error', { patterns: [generatedTypes] }] },
  },
  {
    files: ['src/app/core/api/api-types.ts'],
    rules: { 'no-restricted-imports': 'off' },
  },
  {
    files: ['**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
    rules: {},
  },
]);
