'use strict';

const { createSeed } = require('./seed');
const { runSmokeTest } = require('./unorouter');

async function main() {
  const { hospitals } = createSeed();
  const result = await runSmokeTest({ hospitals, logger: null });
  const authentication = result.authenticationSucceeded === true ? 'SUCCEEDED'
    : result.authenticationSucceeded === false ? 'FAILED' : 'UNKNOWN';
  const model = result.modelResponded ? 'YES' : 'NO';
  const valid = result.assessment ? 'YES' : 'NO';

  console.log('UnoRouter live smoke test');
  console.log(`Authentication: ${authentication}`);
  console.log(`Configured model responded: ${model}`);
  console.log(`Valid TriageAssessment response: ${valid}`);
  if (result.reason) console.log(`Result: ${result.reason}`);

  if (!result.assessment) process.exitCode = 1;
}

main().catch(() => {
  console.error('Smoke test failed: unexpected runner error');
  process.exitCode = 1;
});
