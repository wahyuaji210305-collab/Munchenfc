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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user denied on all user paths", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Guest",
      activeLevel: "N5",
      dailyTargetQuestions: 10,
      streakDays: 0,
      totalXp: 0,
      totalAnswered: 0,
      totalCorrect: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, partial update, cross-user isolation, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Tanaka",
      activeLevel: "N5",
      dailyTargetQuestions: 20,
      streakDays: 1,
      lastStudyDate: "2026-12-20",
      totalXp: 50,
      totalAnswered: 10,
      totalCorrect: 8,
      lastLessonTitle: "Hiragana Dasar",
      unlockedBadges: ["FIRST_STEP"],
      reminderEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update preserves immutable fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeLevel: "N4",
      dailyTargetQuestions: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      activeLevel: "N5",
      dailyTargetQuestions: 10,
      streakDays: 0,
      totalXp: 0,
      totalAnswered: 0,
      totalCorrect: 0,
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: past }));
  await assertFails(aliceDb.collection("users").get());
});

test("Subcollections: bookmarks, examResults, srsCards, notes, activity, weaknesses", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);

  // Bookmarks
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      itemType: "WORD",
      term: "勉強",
      reading: "べんきょう",
      meaningId: "Belajar",
      level: "N5",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  // Reject @DocumentId id leak
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_2").set({
      id: "bm_2",
      userId: ALICE_UID,
      itemType: "KANJI",
      term: "日",
      meaningId: "Hari / Matahari",
      level: "N5",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Exam results (immutable after creation)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examResults").doc("res_1").set({
      userId: ALICE_UID,
      title: "Latihan N5 Bab 1",
      level: "N5",
      mode: "CHAPTER",
      scorePercent: 80,
      correctCount: 8,
      totalCount: 10,
      durationSeconds: 180,
      wrongQuestionIds: ["n5_v_02", "n5_g_01"],
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("examResults").doc("res_1").update({
      scorePercent: 100,
      updatedAt: now,
    })
  );

  // SRS cards
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("srsCards").doc("card_1").set({
      userId: ALICE_UID,
      cardKey: "n5_vocab_taberu",
      term: "食べる",
      reading: "たべる",
      meaningId: "Makan",
      level: "N5",
      cardType: "VOCAB",
      repetitions: 1,
      intervalDays: 1,
      easeFactor: 2.5,
      lapses: 0,
      nextReviewAtMillis: Date.now() + 86400000,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("srsCards").doc("card_1").update({
      repetitions: 2,
      intervalDays: 6,
      easeFactor: 2.6,
      lapses: 0,
      nextReviewAtMillis: Date.now() + 518400000,
      updatedAt: now,
    })
  );

  // Notes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Partikel wa vs ga",
      body: "は menandai topik, が menandai subjek fokus.",
      level: "N5",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      body: "は = topik kalimat, が = subjek baru atau penekanan.",
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());

  // Activity
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activity").doc("2026-12-20").set({
      userId: ALICE_UID,
      dateKey: "2026-12-20",
      questionsAnswered: 15,
      correctCount: 12,
      xpEarned: 120,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Weaknesses
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weaknesses").doc("N5_GRAMMAR").set({
      userId: ALICE_UID,
      category: "GRAMMAR",
      level: "N5",
      attemptCount: 10,
      wrongCount: 4,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("weaknesses").get());
});

test("Leaderboard, plan self-escalation denial, searchHistory, and certificates", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  // Unauthenticated denied on leaderboard
  await assertFails(unauthDb.collection("leaderboard").get());

  // Owner writes own leaderboard summary, Bob can read but cannot overwrite Alice's row
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      activeLevel: "N5",
      totalXp: 240,
      streakDays: 3,
      accuracyPercent: 85,
      totalAnswered: 20,
      updatedAt: past,
    })
  );
  await assertSucceeds(bobDb.collection("leaderboard").get());
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacked",
      activeLevel: "N1",
      totalXp: 99999,
      streakDays: 99,
      accuracyPercent: 100,
      totalAnswered: 1,
      updatedAt: past,
    })
  );

  // Non-admin cannot self-escalate plan to PREMIUM on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      activeLevel: "N5",
      dailyTargetQuestions: 20,
      streakDays: 0,
      totalXp: 0,
      totalAnswered: 0,
      totalCorrect: 0,
      plan: "PREMIUM",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Search history owner isolation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("searchHistory").doc("sh_1").set({
      userId: ALICE_UID,
      query: "東京",
      createdAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("searchHistory").get());

  // Internal certificate create & immutability
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_1").set({
      userId: ALICE_UID,
      displayName: "Alice",
      level: "N5",
      totalXp: 240,
      accuracyPercent: 85,
      examsCompleted: 2,
      note: "Internal certificate",
      issuedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_1").update({
      level: "N1",
    })
  );
});

test("Admin-managed collections enforce verified admin email check", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "user@example.com", email_verified: true }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("fake_admin", { email: "oyhdhfgk@gmail.com", email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("real_admin", { email: "oyhdhfgk@gmail.com", email_verified: true }).firestore();

  // Unauth cannot read questions/announcements/appConfig
  await assertFails(unauthDb.collection("questions").get());
  await assertFails(unauthDb.collection("announcements").get());
  await assertFails(unauthDb.collection("appConfig").doc("plans").get());

  // Normal signed-in user & unverified admin cannot write
  await assertFails(userDb.collection("questions").doc("q_1").set({ prompt: "Test" }));
  await assertFails(unverifiedAdminDb.collection("questions").doc("q_1").set({ prompt: "Test" }));
  await assertFails(userDb.collection("announcements").doc("a_1").set({ title: "Hi" }));
  await assertFails(userDb.collection("appConfig").doc("plans").set({ freeDailyQuizLimit: 100 }));

  // Verified admin can write, signed-in user can read
  await assertSucceeds(adminDb.collection("questions").doc("q_1").set({ prompt: "Test question" }));
  await assertSucceeds(userDb.collection("questions").get());
  await assertSucceeds(adminDb.collection("announcements").doc("a_1").set({ title: "Selamat Datang" }));
  await assertSucceeds(userDb.collection("announcements").get());
  await assertSucceeds(adminDb.collection("appConfig").doc("plans").set({ freeDailyQuizLimit: 5 }));
  await assertSucceeds(userDb.collection("appConfig").doc("plans").get());
});

