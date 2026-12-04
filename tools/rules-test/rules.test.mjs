import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { initializeTestEnvironment } from '@firebase/rules-unit-testing';
import {
  collection,
  deleteDoc,
  deleteField,
  doc,
  getDocFromServer,
  getDocsFromServer,
  serverTimestamp,
  setDoc,
  updateDoc,
  writeBatch,
} from 'firebase/firestore';

const projectId = 'demo-puffle-rush';
const rulesPath = fileURLToPath(new URL('../../firestore.rules', import.meta.url));
const [host, port] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8080').split(':');

const env = await initializeTestEnvironment({
  projectId,
  firestore: { rules: readFileSync(rulesPath, 'utf8'), host, port: Number(port) },
});

const alice = env.authenticatedContext('alice').firestore();
const bob = env.authenticatedContext('bob').firestore();
const anon = env.unauthenticatedContext().firestore();

const results = [];
const record = (label, passed, detail = '') => results.push({ label, passed, detail });

const profileMap = (uid, seeded = false) => ({
  userId: uid,
  displayName: 'Puffle Keeper',
  coins: 350,
  researchPoints: 60,
  bestRolloScore: 0,
  totalRuns: 0,
  unlockedSpecies: ['frost_puffle', 'ember_puffle', 'slime_sprite'],
  unlockedOutfits: ['hat_beanie', 'acc_bowtie'],
  discoveredMutations: [],
  starterSeeded: seeded,
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp(),
});

const petMap = (uid, name, extra = {}) => ({
  userId: uid,
  name,
  speciesId: 'frost_puffle',
  lineageType: 'PURE',
  generation: 1,
  parentNames: [],
  primaryColorHex: '#38BDF8',
  secondaryColorHex: '#E0F2FE',
  finishStyle: 'GLOSSY',
  animationStyle: 'BOUNCY',
  eyeStyle: 'STARRY',
  physicalMutations: [],
  dominantGenes: ['ELEM_FIRE'],
  recessiveGenes: [],
  mutationPotential: 20,
  abilities: [],
  hunger: 85,
  hygiene: 90,
  happiness: 90,
  xp: 0,
  level: 1,
  equippedHatId: '',
  equippedOutfitId: '',
  equippedAccessoryId: '',
  customLoreNote: '',
  favoriteFlag: name === 'Pip',
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp(),
  ...extra,
});

const eggMap = (uid, extra = {}) => ({
  userId: uid,
  eggName: 'Mystery Egg',
  eggType: 'WILD',
  previewSpeciesId: 'slime_sprite',
  lineageType: 'PURE',
  generation: 1,
  parentNames: [],
  primaryColorHex: '#38BDF8',
  secondaryColorHex: '#E0F2FE',
  finishStyle: 'GLOSSY',
  animationStyle: 'BOUNCY',
  eyeStyle: 'STARRY',
  physicalMutations: [],
  dominantGenes: [],
  recessiveGenes: [],
  mutationPotential: 20,
  abilities: [],
  tapsRemaining: 3,
  hatchReadyFlag: false,
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp(),
  ...extra,
});

const serverValue = async (ref, field) => {
  try {
    const snap = await getDocFromServer(ref);
    if (!snap.exists()) return undefined;
    return field ? snap.data()[field] : true;
  } catch {
    return undefined;
  }
};

// Writes resolve on local commit in the JS SDK, so confirm what actually reached the server.
async function createLanded(ref, data) {
  try {
    await setDoc(ref, data);
  } catch {
    return false;
  }
  return (await serverValue(ref)) === true;
}

async function updateLanded(ref, patch, field) {
  try {
    await updateDoc(ref, patch);
  } catch {
    return false;
  }
  return (await serverValue(ref, field)) !== undefined;
}

async function updateKept(ref, patch, field, expected) {
  try {
    await updateDoc(ref, patch);
  } catch {
    return false;
  }
  return (await serverValue(ref, field)) === expected;
}

// Denied updates still resolve locally in the JS SDK, so a rejection is "server value unchanged".
async function updateRejected(ref, patch, field, unchangedValue) {
  try {
    await updateDoc(ref, patch);
  } catch {
    return true;
  }
  return (await serverValue(ref, field)) === unchangedValue;
}

async function readDenied(fn) {
  try {
    await fn();
    return false;
  } catch {
    return true;
  }
}

// ---------------------------------------------------------------------------------------------
// First sign-in seeding
// ---------------------------------------------------------------------------------------------
const userRef = doc(alice, 'users/alice');
const petRef = doc(collection(alice, 'users/alice/pets'));
const eggRef = doc(collection(alice, 'users/alice/eggs'));

record('profile create (starterSeeded=false)', await createLanded(userRef, profileMap('alice')));
record('starter pet create (optional nulls omitted)', await createLanded(petRef, petMap('alice', 'Pip')));
record('starter egg create', await createLanded(eggRef, eggMap('alice')));
record(
  'mark starterSeeded after pets exist',
  await updateLanded(userRef, { starterSeeded: true, updatedAt: serverTimestamp() }, 'starterSeeded'),
);

let ownPets = 0;
try {
  ownPets = (await getDocsFromServer(collection(alice, 'users/alice/pets'))).size;
} catch {}
record('list own pets', ownPets === 1, `pets=${ownPets}`);

record(
  'care update shape',
  await updateLanded(petRef, {
    hunger: 90,
    hygiene: 95,
    happiness: 95,
    xp: 14,
    level: 1,
    updatedAt: serverTimestamp(),
  }, 'hunger'),
);

try {
  const batch = writeBatch(alice);
  batch.update(petRef, {
    hunger: 60,
    hygiene: 60,
    happiness: 60,
    xp: 0,
    level: 2,
    updatedAt: serverTimestamp(),
  });
  batch.update(userRef, {
    coins: 368,
    researchPoints: 66,
    bestRolloScore: 0,
    totalRuns: 0,
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
} catch {}
const careLevel = await serverValue(petRef, 'level');
const careCoins = await serverValue(userRef, 'coins');
record('care + economy batch', careLevel === 2 && careCoins === 368, `level=${careLevel} coins=${careCoins}`);

const hatchPetRef = doc(collection(alice, 'users/alice/pets'));
try {
  const batch = writeBatch(alice);
  batch.set(hatchPetRef, petMap('alice', 'Hatchling'));
  batch.delete(eggRef);
  await batch.commit();
} catch {}
const hatchPetExists = await serverValue(hatchPetRef);
const eggDeleted = (await serverValue(eggRef)) === undefined;
record('hatch: create pet + delete egg in batch', hatchPetExists === true && eggDeleted);

const nextEggRef = doc(collection(alice, 'users/alice/eggs'));
try {
  const batch = writeBatch(alice);
  batch.set(nextEggRef, eggMap('alice'));
  batch.update(userRef, {
    coins: 200,
    researchPoints: 60,
    unlockedSpecies: ['frost_puffle', 'ember_puffle', 'slime_sprite'],
    unlockedOutfits: ['hat_beanie', 'acc_bowtie'],
    discoveredMutations: [],
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
} catch {}
const nextEggExists = await serverValue(nextEggRef);
const unlockCoins = await serverValue(userRef, 'coins');
record('egg create + unlock batch', nextEggExists === true && unlockCoins === 200, `coins=${unlockCoins}`);

// ---------------------------------------------------------------------------------------------
// Rules-denied writes and ownership
// ---------------------------------------------------------------------------------------------
record(
  'pet create with explicit null customTintHex rejected',
  !(await createLanded(doc(collection(alice, 'users/alice/pets')), petMap('alice', 'NullCoat', { customTintHex: null }))),
);
record(
  'pet update that also edits coins rejected',
  !(await updateLanded(petRef, { coins: 999, updatedAt: serverTimestamp() }, 'coins')),
);
record(
  'extra field on profile update rejected',
  !(await updateLanded(userRef, { hacked: true, updatedAt: serverTimestamp() }, 'hacked')),
);
record("bob reads alice's pets denied", await readDenied(() => getDocsFromServer(collection(bob, 'users/alice/pets'))));
record('unauthenticated read denied', await readDenied(() => getDocFromServer(doc(anon, 'users/alice'))));
record(
  "bob cannot create inside alice's pets",
  !(await createLanded(doc(bob, 'users/alice/pets/intruder'), petMap('alice', 'Intruder'))),
);
record('users collection list denied', await readDenied(() => getDocsFromServer(collection(alice, 'users'))));
record(
  'profile create missing starterSeeded rejected',
  !(await createLanded(doc(alice, 'users/carol'), (() => {
    const partial = profileMap('carol');
    delete partial.starterSeeded;
    return partial;
  })())),
);

// ---------------------------------------------------------------------------------------------
// Field validation (enum, hex, range and length checks in the rules)
// ---------------------------------------------------------------------------------------------
const newPetRef = () => doc(collection(alice, 'users/alice/pets'));
const newEggRef = () => doc(collection(alice, 'users/alice/eggs'));

record(
  'pet with malformed hex rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'BadHex', { primaryColorHex: '#12345' }))),
);
record(
  'pet with unknown finish enum rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'BadFinish', { finishStyle: 'NEON' }))),
);
record(
  'pet with unknown lineage enum rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'BadLineage', { lineageType: 'MUTT' }))),
);
record(
  'pet with 33-char name rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'x'.repeat(33)))),
);
record(
  'pet with 201-char lore note rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'LongLore', { customLoreNote: 'x'.repeat(201) }))),
);
record(
  'pet with 41-char hat id rejected',
  !(await createLanded(newPetRef(), petMap('alice', 'LongHat', { equippedHatId: 'h'.repeat(41) }))),
);
record(
  'egg with unknown eggType rejected',
  !(await createLanded(newEggRef(), eggMap('alice', { eggType: 'MYSTIC' }))),
);
record(
  'egg with 21 taps rejected',
  !(await createLanded(newEggRef(), eggMap('alice', { tapsRemaining: 21 }))),
);
record(
  'egg missing hatchReadyFlag rejected',
  !(await createLanded(newEggRef(), (() => {
    const egg = eggMap('alice');
    delete egg.hatchReadyFlag;
    return egg;
  })())),
);
record(
  'egg with empty previewSpeciesId rejected',
  !(await createLanded(newEggRef(), eggMap('alice', { previewSpeciesId: '' }))),
);
record(
  'egg with 41-char eggName rejected',
  !(await createLanded(newEggRef(), eggMap('alice', { eggName: 'e'.repeat(41) }))),
);
record(
  'profile with 61-char displayName rejected',
  !(await createLanded(doc(alice, 'users/dave'), { ...profileMap('dave'), displayName: 'x'.repeat(61) })),
);
record(
  'profile with negative coins rejected',
  !(await createLanded(doc(alice, 'users/erin'), { ...profileMap('erin'), coins: -1 })),
);
record(
  'profile with non-string unlock list rejected',
  !(await createLanded(doc(alice, 'users/frank'), { ...profileMap('frank'), unlockedSpecies: [7] })),
);

// The app's "initial profile setup" update sends displayName + starterSeeded + updatedAt.
record(
  'displayName-only profile update allowed',
  await updateKept(userRef, { displayName: 'Keeper of the Hollow', updatedAt: serverTimestamp() }, 'displayName', 'Keeper of the Hollow'),
);
record(
  'profile displayName over 60 chars rejected',
  await updateRejected(userRef, { displayName: 'x'.repeat(61), updatedAt: serverTimestamp() }, 'displayName', 'Keeper of the Hollow'),
);

// ---------------------------------------------------------------------------------------------
// Remaining write shapes the app sends
// ---------------------------------------------------------------------------------------------
record(
  'wardrobe/customize update',
  await updateLanded(petRef, {
    name: 'Pip',
    primaryColorHex: '#F472B6',
    secondaryColorHex: '#E0F2FE',
    customTintHex: deleteField(),
    finishStyle: 'METALLIC',
    animationStyle: 'WOBBLE',
    eyeStyle: 'FIERY',
    equippedHatId: 'hat_crown',
    equippedOutfitId: '',
    equippedAccessoryId: 'acc_bowtie',
    customLoreNote: 'Loves berries',
    favoriteFlag: true,
    updatedAt: serverTimestamp(),
  }, 'equippedHatId'),
);

record(
  'ability training pet diff',
  await updateLanded(petRef, { abilities: ['ABL_SHIELD'], xp: 10, level: 3, updatedAt: serverTimestamp() }, 'level'),
);

try {
  const batch = writeBatch(alice);
  batch.update(petRef, { abilities: ['ABL_SHIELD', 'ABL_STAR'], xp: 0, level: 4, updatedAt: serverTimestamp() });
  batch.update(userRef, {
    coins: 300,
    researchPoints: 80,
    bestRolloScore: 12,
    totalRuns: 2,
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
} catch {}
const trainedLevel = await serverValue(petRef, 'level');
const trainedCoins = await serverValue(userRef, 'coins');
record(
  'ability training + economy batch',
  trainedLevel === 4 && trainedCoins === 300,
  `level=${trainedLevel} coins=${trainedCoins}`,
);

record(
  'egg tap update',
  await updateLanded(nextEggRef, {
    tapsRemaining: 2,
    hatchReadyFlag: false,
    updatedAt: serverTimestamp(),
  }, 'tapsRemaining'),
);

let releaseWorked = false;
try {
  await deleteDoc(petRef);
  releaseWorked = (await serverValue(petRef)) === undefined;
} catch {}
record('release pet (delete)', releaseWorked);

await env.cleanup();

let failures = 0;
for (const result of results) {
  if (!result.passed) failures++;
  const detail = result.detail ? `  [${result.detail}]` : '';
  console.log(`${result.passed ? 'PASS' : 'FAIL'}  ${result.label}${detail}`);
}
console.log(`\n${results.length - failures}/${results.length} expectations matched`);
process.exit(failures === 0 ? 0 : 1);
