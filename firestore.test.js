const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_paladin_123";
const BOB_UID = "bob_wizard_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCharacterPayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    name: "Ser Aldric",
    charClass: "Paladin",
    level: 5,
    armorClass: 18,
    maxHp: 44,
    currentHp: 44,
    tempHp: 0,
    deathSaveSuccesses: 0,
    deathSaveFailures: 0,
    heroicInspiration: false,
    heroicInspirationCount: 0,
    exhaustionLevel: 0,
    concentrationSpell: "",
    spellSlotsMax: [4, 2, 0, 0, 0, 0, 0, 0, 0],
    spellSlotsUsed: [0, 0, 0, 0, 0, 0, 0, 0, 0],
    pactSlotLevel: 0,
    pactSlotsMax: 0,
    pactSlotsUsed: 0,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validPowerPayload(
  uid,
  characterId,
  timestamp = new Date(Date.now() - 5000)
) {
  return {
    userId: uid,
    characterId,
    name: "Lay on Hands",
    description: "Restore hit points from a sacred healing pool.",
    maxUses: 25,
    currentUses: 25,
    rechargeType: "LONG_REST",
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validStatusPayload(
  uid,
  characterId,
  timestamp = new Date(Date.now() - 5000)
) {
  return {
    userId: uid,
    characterId,
    category: "SUMMON",
    name: "Find Familiar (Owl)",
    notes: "Flyby, keen hearing and sight, AC 11.",
    durationLabel: "Until dismissed",
    roundsRemaining: 10,
    maxHp: 1,
    currentHp: 1,
    createdAt: timestamp,
    updatedAt: timestamp,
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

test("Unauthenticated user cannot read or write characters or powers", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const charRef = unauthDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_1");

  await assertFails(charRef.get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("characters").get()
  );
  await assertFails(charRef.set(validCharacterPayload(ALICE_UID)));
  await assertFails(
    charRef.collection("powers").doc("pow_1").set(validPowerPayload(ALICE_UID, "char_1"))
  );
});

test("Authenticated owner can create, list, update vitals/inspiration/spells/rest/profile, and delete character", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const charsCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters");
  const charRef = charsCol.doc("char_1");

  // Empty collection list succeeds
  await assertSucceeds(charsCol.get());

  // Create
  await assertSucceeds(charRef.set(validCharacterPayload(ALICE_UID)));

  // Get & list
  await assertSucceeds(charRef.get());
  await assertSucceeds(charsCol.get());

  // Action 1: Vitals & Exhaustion update
  await assertSucceeds(
    charRef.update({
      currentHp: 32,
      tempHp: 8,
      deathSaveSuccesses: 0,
      deathSaveFailures: 0,
      exhaustionLevel: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Heroic Inspiration banking (0 -> 2 -> 1)
  await assertSucceeds(
    charRef.update({
      heroicInspiration: true,
      heroicInspirationCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    charRef.update({
      heroicInspiration: true,
      heroicInspirationCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 3: Spellcasting & concentration update
  await assertSucceeds(
    charRef.update({
      spellSlotsUsed: [2, 1, 0, 0, 0, 0, 0, 0, 0],
      pactSlotsUsed: 0,
      concentrationSpell: "Bless",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 4: Long Rest recovery
  await assertSucceeds(
    charRef.update({
      currentHp: 44,
      tempHp: 0,
      deathSaveSuccesses: 0,
      deathSaveFailures: 0,
      spellSlotsUsed: [0, 0, 0, 0, 0, 0, 0, 0, 0],
      pactSlotsUsed: 0,
      concentrationSpell: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 5: Edit profile & spell slot maximums
  await assertSucceeds(
    charRef.update({
      name: "Ser Aldric the Bold",
      charClass: "Paladin",
      level: 6,
      armorClass: 19,
      maxHp: 52,
      currentHp: 52,
      spellSlotsMax: [4, 2, 0, 0, 0, 0, 0, 0, 0],
      spellSlotsUsed: [0, 0, 0, 0, 0, 0, 0, 0, 0],
      pactSlotLevel: 0,
      pactSlotsMax: 0,
      pactSlotsUsed: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete
  await assertSucceeds(charRef.delete());
});

test("Atomic batch create of character and starter power succeeds, and power updates work", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const charRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_batch");
  const powRef = charRef.collection("powers").doc("pow_1");

  const batch = aliceDb.batch();
  batch.set(charRef, validCharacterPayload(ALICE_UID));
  batch.set(powRef, validPowerPayload(ALICE_UID, "char_batch"));
  await assertSucceeds(batch.commit());

  // List powers
  await assertSucceeds(charRef.collection("powers").get());

  // Spend charge
  await assertSucceeds(
    powRef.update({
      currentUses: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Edit power
  await assertSucceeds(
    powRef.update({
      name: "Divine Sense",
      description: "Detect celestials, fiends, and undead nearby.",
      maxUses: 4,
      currentUses: 4,
      rechargeType: "SHORT_REST",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(powRef.delete());
});

test("Cross-user access to characters and powers is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceCharRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_1");
  await assertSucceeds(aliceCharRef.set(validCharacterPayload(ALICE_UID)));
  await assertSucceeds(
    aliceCharRef
      .collection("powers")
      .doc("pow_1")
      .set(validPowerPayload(ALICE_UID, "char_1"))
  );

  const bobViewOfAliceChar = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_1");
  await assertFails(bobViewOfAliceChar.get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("characters").get()
  );
  await assertFails(
    bobViewOfAliceChar.update({
      heroicInspiration: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobViewOfAliceChar.delete());
  await assertFails(bobViewOfAliceChar.collection("powers").get());
  await assertFails(bobViewOfAliceChar.collection("powers").doc("pow_1").get());
});

test("Security bounds reject ghost fields, immutable edits, invalid ranges, future timestamps, and orphaned powers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const charsCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters");
  const charRef = charsCol.doc("char_1");
  await assertSucceeds(charRef.set(validCharacterPayload(ALICE_UID)));

  // Reject extra @DocumentId 'id' or ghost field on create
  await assertFails(
    charsCol.doc("char_ghost").set({
      ...validCharacterPayload(ALICE_UID),
      id: "char_ghost",
    })
  );
  await assertFails(
    charsCol.doc("char_admin").set({
      ...validCharacterPayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // Reject future timestamp
  await assertFails(
    charsCol
      .doc("char_future")
      .set(validCharacterPayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Reject heroicInspirationCount > 2 or < 0
  await assertFails(
    charRef.update({
      heroicInspiration: true,
      heroicInspirationCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    charRef.update({
      heroicInspiration: false,
      heroicInspirationCount: -1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject currentHp > maxHp
  await assertFails(
    charRef.update({
      currentHp: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject spellSlotsUsed > spellSlotsMax
  await assertFails(
    charRef.update({
      spellSlotsUsed: [5, 0, 0, 0, 0, 0, 0, 0, 0],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    charRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject orphaned power (non-existent character)
  await assertFails(
    charsCol
      .doc("nonexistent_char")
      .collection("powers")
      .doc("orphan_1")
      .set(validPowerPayload(ALICE_UID, "nonexistent_char"))
  );

  // Reject invalid rechargeType or currentUses > maxUses
  await assertFails(
    charRef.collection("powers").doc("bad_recharge").set({
      ...validPowerPayload(ALICE_UID, "char_1"),
      rechargeType: "EVERY_MINUTE",
    })
  );
  await assertFails(
    charRef.collection("powers").doc("bad_uses").set({
      ...validPowerPayload(ALICE_UID, "char_1"),
      maxUses: 3,
      currentUses: 5,
    })
  );

  // Reject exhaustionLevel > 6 or < 0
  await assertFails(
    charRef.update({
      exhaustionLevel: 7,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    charRef.update({
      exhaustionLevel: -1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Active statuses (debuffs, effects, summons): owner CRUD succeeds; cross-user, orphan, and invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_1");
  await assertSucceeds(charRef.set(validCharacterPayload(ALICE_UID)));

  const statusRef = charRef.collection("statuses").doc("stat_1");
  await assertSucceeds(charRef.collection("statuses").get());
  await assertSucceeds(statusRef.set(validStatusPayload(ALICE_UID, "char_1")));

  // Live tick: roundsRemaining & summon currentHp
  await assertSucceeds(
    statusRef.update({
      roundsRemaining: 9,
      currentHp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Edit status details
  await assertSucceeds(
    statusRef.update({
      category: "DEBUFF",
      name: "Poisoned",
      notes: "Disadvantage on attack rolls and ability checks.",
      durationLabel: "1 minute",
      roundsRemaining: 5,
      maxHp: 0,
      currentHp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access denied
  const bobStatusRef = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characters")
    .doc("char_1")
    .collection("statuses")
    .doc("stat_1");
  await assertFails(bobStatusRef.get());
  await assertFails(bobStatusRef.delete());

  // Invalid category, currentHp > maxHp, and orphaned status denied
  await assertFails(
    charRef.collection("statuses").doc("bad_cat").set({
      ...validStatusPayload(ALICE_UID, "char_1"),
      category: "CURSE",
    })
  );
  await assertFails(
    charRef.collection("statuses").doc("bad_hp").set({
      ...validStatusPayload(ALICE_UID, "char_1"),
      maxHp: 10,
      currentHp: 15,
    })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("characters")
      .doc("missing_char")
      .collection("statuses")
      .doc("orphan_stat")
      .set(validStatusPayload(ALICE_UID, "missing_char"))
  );

  await assertSucceeds(statusRef.delete());
});
