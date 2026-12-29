const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function validProfilePayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: "VexDev",
    bio: "Creador de APKs con diseño oscuro y neón.",
    badges: ["CREATOR_APK", "BETA_TESTER"],
    publicProfile: true,
    publishedCount: 0,
    downloadsCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validAppPayload(authorId, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    authorId,
    authorName: "VexDev",
    authorBadges: ["CREATOR_APK", "VERIFICADO"],
    title: "HyperDock OS",
    version: "2.4.1",
    category: "Personalización",
    description: "Dock flotante minimalista con gestos rápidos y tema oscuro neón.",
    apkUrl: "https://example.com/hyperdock-2.4.1.apk",
    apkFileName: "hyperdock-2.4.1.apk",
    apkSizeLabel: "18.4 MB",
    presetBannerKey: "hyperlauncher",
    downloadCount: 0,
    ratingAvg: 0,
    reviewCount: 0,
    featured: false,
    status: "active",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").where("publicProfile", "==", true).get());
  await assertFails(unauthDb.collection("apps").where("status", "==", "active").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("apps").doc("app_1").set(validAppPayload(ALICE_UID)));
});

test("User profile: owner can create, update allowed fields, and FOUNDER_CEO is strictly admin-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "user@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", { email: "bazukadev21@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("users").where("publicProfile", "==", true).get());

  // Unfiltered query rejected
  await assertFails(bobDb.collection("users").get());

  // Owner partial update with valid cosmetics, nameplateKey, avatarFrameKey & public badges (including APK_INNOVATOR) succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "VexMaster",
      bio: "Bio actualizada",
      bannerKey: "aurora",
      avatarEffectKey: "neon_ring",
      avatarFrameKey: "snowman",
      nameplateKey: "galaxy",
      badges: ["VERIFICADO", "TOP_CREADOR", "APK_INNOVATOR", "AFILIADO", "CREATOR_APK", "BETA_TESTER"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid nameplateKey and avatarFrameKey rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nameplateKey: "invalid_plate",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      avatarFrameKey: "hacked_frame",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-admin CANNOT claim FOUNDER_CEO badge
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      badges: ["FOUNDER_CEO", "VERIFICADO"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid cosmetic key rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bannerKey: "hacked_banner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin CAN create & hold FOUNDER_CEO + all 6 public badges (7 total)
  await assertSucceeds(
    adminDb.collection("users").doc("admin_uid").set(
      validProfilePayload("admin_uid", {
        badges: ["FOUNDER_CEO", "VERIFICADO", "AFILIADO", "CREATOR_APK", "BETA_TESTER", "TOP_CREADOR", "APK_INNOVATOR"],
        bannerKey: "gold_throne",
        avatarEffectKey: "founder_crown",
      })
    )
  );

  // Cross-user update rejected
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid badge rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      badges: ["SUPER_ADMIN"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Installs subcollection: strictly private to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("installs").doc("app_1").set({
      userId: ALICE_UID,
      appId: "app_1",
      appTitle: "HyperDock OS",
      version: "2.4.1",
      installedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("installs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("installs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("installs").doc("app_1").get());
});

test("Apps collection: publish, aligned query, community download & review aggregate, owner delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("apps").doc("app_1").set(validAppPayload(ALICE_UID)));

  // Extra @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("apps").doc("app_2").set(validAppPayload(ALICE_UID, { id: "app_2" }))
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("apps").doc("app_3").set(validAppPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Aligned list query succeeds; unfiltered fails
  await assertSucceeds(bobDb.collection("apps").where("status", "==", "active").get());
  await assertFails(bobDb.collection("apps").get());

  // Bob can increment downloadCount by 1 only
  await assertSucceeds(
    bobDb.collection("apps").doc("app_1").update({
      downloadCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("apps").doc("app_1").update({
      downloadCount: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("apps").doc("app_1").update({
      title: "Tampered Title",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob creates a review on Alice's app
  const reviewTs = new Date(Date.now() - 1000);
  await assertSucceeds(
    bobDb.collection("apps").doc("app_1").collection("reviews").doc("rev_1").set({
      appId: "app_1",
      authorId: BOB_UID,
      authorName: "BobTester",
      authorBadges: ["BETA_TESTER"],
      rating: 5,
      comment: "Excelente rendimiento y estética increíble.",
      createdAt: reviewTs,
      updatedAt: reviewTs,
    })
  );

  // Bob updates aggregate ratingAvg + reviewCount by 1
  await assertSucceeds(
    bobDb.collection("apps").doc("app_1").update({
      ratingAvg: 5,
      reviewCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Query reviews with appId filter succeeds; unfiltered fails
  await assertSucceeds(
    bobDb.collection("apps").doc("app_1").collection("reviews").where("appId", "==", "app_1").get()
  );
  await assertFails(bobDb.collection("apps").doc("app_1").collection("reviews").get());

  // Only owner can delete app
  await assertFails(bobDb.collection("apps").doc("app_1").delete());
  await assertSucceeds(aliceDb.collection("apps").doc("app_1").delete());
});

test("app_meta/release is read-only for signed-in users", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(unauthDb.collection("app_meta").doc("release").get());
  await assertSucceeds(aliceDb.collection("app_meta").doc("release").get());
  await assertFails(aliceDb.collection("app_meta").get());
  await assertFails(
    aliceDb.collection("app_meta").doc("release").set({ versionCode: 99, versionName: "9.9" })
  );
});
