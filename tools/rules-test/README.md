# Firestore rules checks

Emulator tests for `firestore.rules`, written against the exact document maps the app writes
(first sign-in seeding, care, wardrobe, breeding, hatching, ownership).

```bash
cd tools/rules-test
npm install
npm test
```

`npm test` starts the Firestore emulator on a throwaway `demo-puffle-rush` project (no Firebase
login needed, Java required), runs `rules.test.mjs` against the emulator, and exits non-zero if any
expectation fails. Temp emulator logs are written to the repo root and can be deleted.

The JS SDK resolves writes on local commit, so the tests verify outcomes with
`getDocFromServer` / `getDocsFromServer` rather than trusting `setDoc` promises.
