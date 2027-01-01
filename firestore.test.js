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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alice Learner",
    email: "alice@example.com",
    preferredTutorId: "sarah",
    selectedAccent: "INDIAN",
    speechSpeed: "NORMAL",
    hindiSupportLevel: "HIGH",
    themeMode: "DARK",
    englishLevel: "BEGINNER",
    dailyGoalMinutes: 20,
    streakDays: 1,
    totalMinutesPracticed: 15,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write user data", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("dailyTasks").get());
});

test("Owner can create and partially update profile; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedAccent: "BRITISH",
      speechSpeed: "SLOW",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      selectedAccent: "AMERICAN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject listing root users collection
  await assertFails(aliceDb.collection("users").get());
});

test("Owner can manage lessonProgress, practiceHistory, conversations, assessments, and dailyTasks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(userRef.set(validProfile(ALICE_UID, ts)));

  // Lesson progress
  await assertSucceeds(
    userRef.collection("lessonProgress").doc("eng_beg_1").set({
      userId: ALICE_UID,
      lessonId: "eng_beg_1",
      academy: "ENGLISH",
      level: "BEGINNER",
      title: "Alphabet & Letter Sounds",
      completed: true,
      score: 88,
      attempts: 1,
      lastFeedback: "Great clarity on vowel sounds.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    userRef.collection("lessonProgress").doc("eng_beg_1").update({
      score: 94,
      attempts: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(userRef.collection("lessonProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get());

  // Practice history
  await assertSucceeds(
    userRef.collection("practiceHistory").doc("prac_1").set({
      userId: ALICE_UID,
      category: "ACCENT",
      title: "Accent Comparison Drill",
      accentUsed: "INDIAN",
      tutorId: "sarah",
      summary: "Practiced word stress in five accents.",
      score: 82,
      durationSeconds: 180,
      createdAt: ts,
    })
  );
  await assertFails(
    userRef.collection("practiceHistory").doc("prac_1").update({ score: 100 })
  );

  // Conversation summary
  await assertSucceeds(
    userRef.collection("conversations").doc("conv_1").set({
      userId: ALICE_UID,
      tutorId: "alexia",
      scenario: "Introducing yourself",
      messageCount: 6,
      correctionsCount: 2,
      summary: "Practiced polite greetings and active listening questions.",
      languageMode: "HIGH",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Skill assessment
  await assertSucceeds(
    userRef.collection("assessments").doc("assess_1").set({
      userId: ALICE_UID,
      overallLevel: "BEGINNER",
      grammarScore: 70,
      vocabularyScore: 65,
      readingScore: 75,
      writingScore: 60,
      listeningScore: 68,
      pronunciationScore: 72,
      speakingScore: 66,
      conversationScore: 64,
      communicationScore: 70,
      presentationScore: 55,
      notes: "Calculated from initial assessment quiz.",
      createdAt: ts,
    })
  );

  // Daily task
  await assertSucceeds(
    userRef.collection("dailyTasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Complete 1 Beginner Grammar lesson",
      academy: "ENGLISH",
      targetMinutes: 15,
      completed: false,
      scheduledDate: "2026-12-30",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    userRef.collection("dailyTasks").doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject invalid date format
  await assertFails(
    userRef.collection("dailyTasks").doc("task_2").set({
      userId: ALICE_UID,
      title: "Bad date",
      academy: "ENGLISH",
      targetMinutes: 10,
      completed: false,
      scheduledDate: "12-30-2026",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("LoveGuru tutor and RELATIONSHIPS academy records follow per-user rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(userRef.set({ ...validProfile(ALICE_UID, ts), preferredTutorId: "loveguru" }));
  await assertSucceeds(
    userRef.collection("lessonProgress").doc("rel_01_start").set({
      userId: ALICE_UID,
      lessonId: "rel_01_start",
      academy: "RELATIONSHIPS",
      level: "BEGINNER",
      title: "1. Starting a Conversation with Someone New",
      completed: true,
      score: 92,
      attempts: 1,
      lastFeedback: "Clear respectful opener.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    userRef.collection("conversations").doc("conv_lg").set({
      userId: ALICE_UID,
      tutorId: "loveguru",
      scenario: "Simulator: Introducing yourself",
      messageCount: 6,
      correctionsCount: 0,
      summary: "Practiced natural introduction and active listening.",
      languageMode: "HIGH",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_lg").get());
});
