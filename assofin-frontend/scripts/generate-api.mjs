// Generates the API's TypeScript types from the contract (FE-05).
//
//   npm run generate:api   validate the contract, then write the types
//   npm run check:api      validate the contract, fail if the committed types are out of date (CI)
//
// Plain Node, so it runs the same on Linux, macOS and Windows. Paths: api-contract.config.cjs.
import { mkdir, readFile, writeFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { createConfig, lint } from '@redocly/openapi-core';
import openapiTS, { astToString } from 'openapi-typescript';
import * as prettier from 'prettier';

const require = createRequire(import.meta.url);
const settings = require('../api-contract.config.cjs');
const root = path.resolve(import.meta.dirname, '..');
const contract = path.resolve(root, settings.contract);
const target = path.resolve(root, settings.generatedFile);
const checkOnly = process.argv.includes('--check');

// 1. A valid OpenAPI document: 'struct' checks it against the specification (required fields
//    such as info.version included), 'no-unresolved-refs' that every $ref points somewhere.
const redocly = await createConfig({ rules: { struct: 'error', 'no-unresolved-refs': 'error' } });
const problems = (await lint({ ref: contract, config: redocly })).filter(
  (p) => p.severity === 'error',
);
if (problems.length > 0) {
  for (const problem of problems) {
    const where = problem.location?.[0]?.pointer ?? '';
    console.error(`${settings.contract}${where}: ${problem.message}`);
  }
  console.error(`\nThe contract is not a valid OpenAPI document (${problems.length} error(s)).`);
  process.exit(1);
}

// 2. The types, formatted like the rest of the code.
const ast = await openapiTS(pathToFileURL(contract), { redocly });
const source = astToString(ast);
const prettierOptions = (await prettier.resolveConfig(target)) ?? {};
const generated = await prettier.format(source, { ...prettierOptions, filepath: target });

if (checkOnly) {
  const committed = await readFile(target, 'utf8').catch(() => '');
  if (committed !== generated) {
    console.error(
      `${settings.generatedFile} is out of date with ${settings.contract}.\n` +
        `Run 'npm run generate:api' in assofin-frontend and commit the result.`,
    );
    process.exit(1);
  }
  console.log(`${settings.generatedFile} matches ${settings.contract}.`);
} else {
  await mkdir(path.dirname(target), { recursive: true });
  await writeFile(target, generated);
  console.log(`${settings.contract} -> ${settings.generatedFile}`);
}
