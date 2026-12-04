#!/usr/bin/env bash
# One-shot Firebase release: register this build's signing certificate, refresh
# app/google-services.json, then deploy the Firestore rules and Google sign-in and
# read back what the backend actually serves.
#
#   tools/deploy-firebase.sh
#   SHA1="B0:7D:41:..." tools/deploy-firebase.sh     # override the fingerprint
#   PROJECT_ID=... APP_ID=... tools/deploy-firebase.sh
#
# Requires an interactive Firebase CLI login first (this script never asks for one):
#   npx -y firebase-tools@latest login --no-localhost
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

PROJECT_ID="${PROJECT_ID:-gen-lang-client-0551581338}"
PACKAGE_NAME="${PACKAGE_NAME:-com.aistudio.pufflerush.vqxmzk}"
APK="${APK:-app/build/outputs/apk/debug/app-debug.apk}"
CONFIG="app/google-services.json"
APP_CONFIG="app/src/main/res/values/firebase_applet_config.xml"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}"
export PACKAGE_NAME

say() { printf '\n==> %s\n' "$*"; }
die() {
  printf 'error: %s\n' "$*" >&2
  exit 1
}

fa() { npx -y firebase-tools@latest "$@"; }

# apksigner runs on Java, which this project keeps outside PATH.
if ! command -v java >/dev/null 2>&1 && [[ -x "$HOME/tools/jdk21/bin/java" ]]; then
  export JAVA_HOME="$HOME/tools/jdk21"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

# --- Login ---------------------------------------------------------------------------------
say "Checking Firebase CLI login"
if ! fa login:list --json 2>/dev/null | grep -q '"user"'; then
  die "Firebase CLI is not signed in. Run: npx -y firebase-tools@latest login --no-localhost"
fi

# --- Which database the app opens ----------------------------------------------------------
# firebase.json decides where the rules go; the app resource must agree, or the deploy
# would protect a database nobody talks to.
DB_ID=$(node -e '
  const config = require("./firebase.json");
  const firestore = Array.isArray(config.firestore) ? config.firestore[0] : config.firestore;
  process.stdout.write(firestore?.database || "(default)");
')
APP_DB=$(sed -n 's:.*<string name="firestore_database_id"[^>]*>\(.*\)</string>.*:\1:p' "$APP_CONFIG")
[[ -n "$APP_DB" ]] || die "No firestore_database_id string in $APP_CONFIG."
[[ "$DB_ID" == "$APP_DB" ]] ||
  die "firebase.json deploys to '$DB_ID' but the app opens '$APP_DB' ($APP_CONFIG). Make them match."
say "Firestore database: $DB_ID"

# --- Android app id ------------------------------------------------------------------------
APP_ID="${APP_ID:-}"
if [[ -z "$APP_ID" && -f "$CONFIG" ]]; then
  APP_ID=$(node -e '
    const config = require("./'"$CONFIG"'");
    const match = (config.client || []).find(
      (entry) => entry?.client_info?.android_client_info?.package_name === process.env.PACKAGE_NAME
    );
    process.stdout.write(match?.client_info?.mobilesdk_app_id || "");
  ' 2>/dev/null || true)
fi
[[ -n "$APP_ID" ]] || die "No Android app id for $PACKAGE_NAME in $CONFIG. Set APP_ID=<mobilesdk_app_id> and rerun."
say "Android app: $APP_ID"

# --- Fingerprint of the build we actually ship ---------------------------------------------
normalize_sha() { printf '%s' "$1" | tr -d ':' | tr '[:upper:]' '[:lower:]'; }
format_sha() {
  local hex
  hex=$(normalize_sha "$1")
  [[ ${#hex} -eq 40 ]] || die "Not a SHA-1 fingerprint: $1"
  printf '%s' "$hex" | sed 's/../&:/g; s/:$//' | tr '[:lower:]' '[:upper:]'
}

if [[ -z "${SHA1:-}" ]]; then
  [[ -f "$APK" ]] || die "No APK at $APK. Build it first (assembleDebug) so the fingerprint matches the shipped build."
  APKSIGNER=$(find "$SDK/build-tools" -maxdepth 2 -name apksigner -type f 2>/dev/null | sort -V | tail -1)
  [[ -n "$APKSIGNER" ]] || die "apksigner not found under $SDK/build-tools."
  SHA1=$("$APKSIGNER" verify --print-certs "$APK" 2>/dev/null | awk -F': ' '/SHA-1 digest/ { print $2; exit }')
  [[ -n "$SHA1" ]] || die "Could not read the signing certificate from $APK."
fi
FINGERPRINT=$(format_sha "$SHA1")
say "Signing SHA-1: $FINGERPRINT"

# --- Register the fingerprint (idempotent) -------------------------------------------------
say "Checking registered Android fingerprints"
EXISTING=$(fa apps:android:sha:list "$APP_ID" --project "$PROJECT_ID" --json 2>/dev/null || true)
if printf '%s' "$EXISTING" | tr -d ':' | tr '[:upper:]' '[:lower:]' | grep -q "$(normalize_sha "$FINGERPRINT")"; then
  echo "Already registered, skipping."
else
  fa apps:android:sha:create "$APP_ID" "$FINGERPRINT" --project "$PROJECT_ID"
fi

# --- Refresh the Android config ------------------------------------------------------------
say "Refreshing $CONFIG"
TMP_CONFIG=$(mktemp)
trap 'rm -f "$TMP_CONFIG"' EXIT
fa apps:sdkconfig ANDROID "$APP_ID" --project "$PROJECT_ID" >"$TMP_CONFIG" ||
  die "apps:sdkconfig failed; $CONFIG was left unchanged."
node -e 'const c = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8")); if (!c.client) process.exit(1)' "$TMP_CONFIG" ||
  die "apps:sdkconfig did not return a valid config; $CONFIG was left unchanged."
mv "$TMP_CONFIG" "$CONFIG"
echo "Wrote $CONFIG for $APP_ID."

# --- Preflight -----------------------------------------------------------------------------
say "Checking that the '$DB_ID' database exists"
if ! DATABASES=$(fa firestore:databases:list --project "$PROJECT_ID" --json 2>/dev/null); then
  die "Could not list Firestore databases for $PROJECT_ID. Check the project id and that the Firestore API is available."
fi
printf '%s' "$DATABASES" | grep -q "databases/${DB_ID}" ||
  die "Database '$DB_ID' does not exist in $PROJECT_ID. Create it at https://console.firebase.google.com/project/$PROJECT_ID/firestore (a new database needs Blaze billing; an existing one does not), or point firebase.json and $APP_CONFIG at a database that exists."
grep -q '"googleSignIn"' firebase.json ||
  die "firebase.json has no auth.providers.googleSignIn block, so Google sign-in would not be enabled."

# --- Deploy --------------------------------------------------------------------------------
say "Deploying Firestore rules to '$DB_ID'"
fa deploy --only firestore:rules --project "$PROJECT_ID" --non-interactive

say "Enabling Google sign-in"
fa deploy --only auth --project "$PROJECT_ID" --non-interactive

# --- Read back what the backend now serves -------------------------------------------------
# firebase-tools keeps a short-lived access token in configstore; any authenticated call
# refreshes it, and we only ever read it in-process (never printed).
say "Refreshing session for readback"
fa projects:list >/dev/null 2>&1 || true

say "Reading back deployed rules and auth state"
PROJECT_ID="$PROJECT_ID" DB_ID="$DB_ID" node --input-type=module - <<'JS'
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const project = process.env.PROJECT_ID;
const db = process.env.DB_ID;
const token = JSON.parse(
  fs.readFileSync(path.join(os.homedir(), '.config', 'configstore', 'firebase-tools.json'), 'utf8')
).tokens?.access_token;
if (!token) {
  console.error('readback failed: no CLI access token; run the deploy again after signing in.');
  process.exit(1);
}

const api = async (url) => {
  const res = await fetch(url, { headers: { Authorization: `Bearer ${token}` } });
  return { status: res.status, body: await res.json().catch(() => null) };
};

const problems = [];

const releaseId = db === '(default)' ? 'cloud.firestore' : `cloud.firestore/${db}`;
const release = await api(`https://firebaserules.googleapis.com/v1/projects/${project}/releases/${releaseId}`);
if (release.status !== 200 || !release.body?.rulesetName) {
  problems.push(`no rules release served for ${db} (HTTP ${release.status})`);
} else {
  const ruleset = await api(`https://firebaserules.googleapis.com/v1/${release.body.rulesetName}`);
  const deployed = ruleset.body?.source?.files?.[0]?.content;
  const local = fs.readFileSync('firestore.rules', 'utf8');
  if (typeof deployed !== 'string') {
    problems.push(`could not read ruleset ${release.body.rulesetName} (HTTP ${ruleset.status})`);
  } else if (deployed.trim() !== local.trim()) {
    problems.push(`served ruleset ${release.body.rulesetName} does not match firestore.rules`);
  } else {
    console.log(`rules: ${db} serves ${release.body.rulesetName} and it matches firestore.rules`);
  }
}

const idp = await api(
  `https://identitytoolkit.googleapis.com/admin/v2/projects/${project}/defaultSupportedIdpConfigs/google.com`
);
if (idp.status !== 200 || idp.body?.enabled !== true) {
  problems.push(`Google sign-in is not enabled (HTTP ${idp.status})`);
} else {
  console.log('auth: google.com provider is enabled');
}

if (problems.length) {
  for (const problem of problems) console.error(`readback failed: ${problem}`);
  process.exit(1);
}
JS

say "Done"
printf 'Project: %s\nApp:     %s\nDatabase: %s\nSHA-1:   %s\n' "$PROJECT_ID" "$APP_ID" "$DB_ID" "$FINGERPRINT"
