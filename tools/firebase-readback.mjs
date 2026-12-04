#!/usr/bin/env node
// Reads back what the deployed Firebase backend actually serves: the ruleset for the app's
// database, the Google provider, and the registered Android certificate.
//
// Local use (deploy script): relies on the firebase-tools session token.
// CI use (workflow_dispatch): pass GOOGLE_ACCESS_TOKEN from a service account.
//
//   PROJECT_ID=... APP_ID=... FINGERPRINT=... APP_WEB_CLIENT_ID=... node tools/firebase-readback.mjs
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const project = process.env.PROJECT_ID;
if (!project) {
  console.error('readback failed: PROJECT_ID is required.');
  process.exit(1);
}

const db =
  process.env.DB_ID ||
  (() => {
    const config = JSON.parse(fs.readFileSync('firebase.json', 'utf8'));
    return (Array.isArray(config.firestore) ? config.firestore[0] : config.firestore)?.database || '(default)';
  })();

const rulesFile = process.env.RULES_FILE || 'firestore.rules';
const appId = process.env.APP_ID || '';
const fingerprint = process.env.FINGERPRINT || '';
const expectedClientId = process.env.APP_WEB_CLIENT_ID || '';

const configstore = path.join(os.homedir(), '.config', 'configstore', 'firebase-tools.json');
let token = process.env.GOOGLE_ACCESS_TOKEN;
if (!token) {
  try {
    token = JSON.parse(fs.readFileSync(configstore, 'utf8')).tokens?.access_token;
  } catch {
    token = undefined;
  }
}
if (!token) {
  console.error('readback failed: no access token. Sign in with the Firebase CLI or set GOOGLE_ACCESS_TOKEN.');
  process.exit(1);
}

const api = async (url) => {
  const res = await fetch(url, { headers: { Authorization: `Bearer ${token}` } });
  return { status: res.status, body: await res.json().catch(() => null) };
};

const normalize = (value) => (value || '').replace(/:/g, '').toLowerCase();
const problems = [];
const skipped = [];

// --- Rules actually served for the database ------------------------------------------------
const releaseId = db === '(default)' ? 'cloud.firestore' : `cloud.firestore/${db}`;
const release = await api(`https://firebaserules.googleapis.com/v1/projects/${project}/releases/${releaseId}`);
if (release.status !== 200 || !release.body?.rulesetName) {
  problems.push(`no rules release served for ${db} (HTTP ${release.status})`);
} else {
  const ruleset = await api(`https://firebaserules.googleapis.com/v1/${release.body.rulesetName}`);
  const deployed = ruleset.body?.source?.files?.[0]?.content;
  const local = fs.readFileSync(rulesFile, 'utf8');
  if (typeof deployed !== 'string') {
    problems.push(`could not read ruleset ${release.body.rulesetName} (HTTP ${ruleset.status})`);
  } else if (deployed.trim() !== local.trim()) {
    problems.push(`served ruleset ${release.body.rulesetName} does not match ${rulesFile}`);
  } else {
    console.log(`rules: ${db} serves ${release.body.rulesetName} and it matches ${rulesFile}`);
  }
}

// --- Google provider and the client the app signs in with -----------------------------------
const idp = await api(
  `https://identitytoolkit.googleapis.com/admin/v2/projects/${project}/defaultSupportedIdpConfigs/google.com`
);
if (idp.status !== 200 || idp.body?.enabled !== true) {
  problems.push(`Google sign-in is not enabled (HTTP ${idp.status})`);
} else if (!expectedClientId) {
  skipped.push('Google clientId comparison (APP_WEB_CLIENT_ID is not set)');
} else if (idp.body?.clientId !== expectedClientId) {
  problems.push(
    `Firebase Google clientId ${idp.body?.clientId || '(none)'} does not match the app default_web_client_id ${expectedClientId}`
  );
} else {
  console.log("auth: google.com enabled and its clientId matches the app's default_web_client_id");
}

// --- The APK certificate must be registered for Google Sign-In ------------------------------
if (!appId || !fingerprint) {
  skipped.push('registered certificate check (APP_ID or FINGERPRINT is not set)');
} else {
  const shas = await api(`https://firebase.googleapis.com/v1beta1/projects/${project}/androidApps/${appId}/sha`);
  const registered = (shas.body?.certificates || []).some((cert) => normalize(cert.shaHash) === normalize(fingerprint));
  if (shas.status !== 200) {
    problems.push(`could not list certificates for ${appId} (HTTP ${shas.status})`);
  } else if (!registered) {
    problems.push(`certificate ${fingerprint} is not registered for ${appId}`);
  } else {
    console.log(`sha: ${fingerprint} is registered for ${appId}`);
  }
}

for (const item of skipped) console.log(`skipped: ${item}`);

if (problems.length) {
  for (const problem of problems) console.error(`readback failed: ${problem}`);
  process.exit(1);
}
