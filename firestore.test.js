const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_puffle_123";
const BOB_UID = "bob_puffle_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "PuffleKeeper",
    coins: 250,
    researchPoints: 40,
    bestRolloScore: 1200,
    totalRuns: 3,
    unlockedSpecies: ["frost_puffle", "ember_puffle"],
    unlockedOutfits: ["hat_propeller"],
    discoveredMutations: [],
    starterSeeded: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPet(uid, ts) {
  return {
    userId: uid,
    name: "Bloop",
    speciesId: "frost_puffle",
    lineageType: "PURE",
    generation: 1,
    parentNames: [],
    primaryColorHex: "#38BDF8",
    secondaryColorHex: "#E0F2FE",
    finishStyle: "IRIDESCENT",
    animationStyle: "BOUNCY",
    eyeStyle: "STARRY",
    physicalMutations: ["CLOUD_EARS"],
    dominantGenes: ["COL_CYAN", "FIN_IRID"],
    recessiveGenes: ["MUT_WINGS", "ABL_MAGNET"],
    mutationPotential: 25,
    abilities: ["COIN_MAGNET", "FROST_TRAIL"],
    hunger: 85,
    hygiene: 90,
    happiness: 95,
    xp: 20,
    level: 1,
    equippedHatId: "",
    equippedOutfitId: "",
    equippedAccessoryId: "",
    customLoreNote: "",
    favoriteFlag: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validEgg(uid, ts) {
  return {
    userId: uid,
    eggName: "Aurora Hybrid Egg",
    eggType: "HYBRID_BREED",
    previewSpeciesId: "aurora_hybrid",
    lineageType: "HYBRID",
    generation: 2,
    parentNames: ["Bloop", "Spark"],
    primaryColorHex: "#7C3AED",
    secondaryColorHex: "#F472B6",
    finishStyle: "HOLOGRAPHIC",
    animationStyle: "FLOATING",
    eyeStyle: "ANIME_SPARKLE",
    physicalMutations: ["CRYSTAL_WINGS"],
    rareMutationId: "AURORA_SERAPH",
    dominantGenes: ["COL_VIOLET", "FIN_HOLO"],
    recessiveGenes: ["MUT_HALO"],
    mutationPotential: 75,
    abilities: ["PRISM_MULTIPLIER", "TURBO_ROLL"],
    tapsRemaining: 5,
    hatchReadyFlag: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write profiles, pets, or eggs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("pets").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("eggs").get()
  );
});

test("Authenticated owner can create and update profile with valid action fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Valid economy update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 400,
      researchPoints: 55,
      bestRolloScore: 2500,
      totalRuns: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & immutable createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access to profiles, pets, and eggs is strictly denied", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, created));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("pets")
      .doc("bob_pet_1")
      .set(validPet(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("pets").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("pets")
      .doc("bob_pet_1")
      .update({ hunger: 10, updatedAt: new Date(Date.now() - 1000) })
  );
});

test("Pet lifecycle: create without id field, care update, customize update, ability update, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const petRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("pets")
    .doc("pet_alpha");

  await assertSucceeds(petRef.set(validPet(ALICE_UID, created)));

  // Reject @DocumentId "id" key inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("pets")
      .doc("pet_bad")
      .set({
        ...validPet(ALICE_UID, created),
        id: "pet_bad",
      })
  );

  // Care update
  await assertSucceeds(
    petRef.update({
      hunger: 100,
      hygiene: 95,
      happiness: 100,
      xp: 45,
      level: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customize wardrobe + tint + finish
  await assertSucceeds(
    petRef.update({
      customTintHex: "#FF4D8D",
      finishStyle: "HOLOGRAPHIC",
      equippedHatId: "hat_crown",
      equippedOutfitId: "outfit_hoodie",
      equippedAccessoryId: "acc_shades",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ability update
  await assertSucceeds(
    petRef.update({
      abilities: ["COIN_MAGNET", "FROST_TRAIL", "TURBO_ROLL"],
      xp: 60,
      level: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List query matching Kotlin observePets()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pets").get()
  );

  await assertSucceeds(petRef.delete());
});

test("Egg lifecycle: create with optional rareMutationId, incubate tap, list, and delete on hatch", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const eggRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("eggs")
    .doc("egg_1");

  await assertSucceeds(eggRef.set(validEgg(ALICE_UID, created)));

  await assertSucceeds(
    eggRef.update({
      tapsRemaining: 0,
      hatchReadyFlag: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject modifying genetics during tap
  await assertFails(
    eggRef.update({
      rareMutationId: "VOID_NOVA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("eggs").get()
  );
  await assertSucceeds(eggRef.delete());
});
