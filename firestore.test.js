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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write any user profile or subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx1")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 25.0,
        category: "Food",
        note: "Coffee",
        dateMillis: Date.now() - 1000,
        recurring: "NONE",
        roundUpAdded: 0.0,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can create and update UserProfile; ghost fields and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Sara",
      currency: "USD",
      monthlySavingTarget: 600.0,
      roundUpMultiple: 10,
      roundUpGoalId: "goal_japan",
      onboardingCompleted: true,
      demoSeeded: true,
      darkTheme: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "Sara M",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      name: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can CRUD goals, contributions, transactions, budgets, reminders, challenges, wishlist, circles", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Goal
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("goal_1")
      .set({
        userId: ALICE_UID,
        name: "Trip to Japan",
        targetAmount: 5000.0,
        savedAmount: 3200.0,
        deadlineMillis: Date.now() + 86400000,
        category: "Travel",
        iconName: "flight",
        photoPreset: "japan",
        completed: false,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Partial update on goal
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("goal_1")
      .update({
        savedAmount: 3300.0,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject extra `id` field (DocumentId parity)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("goals")
      .doc("goal_2")
      .set({
        id: "goal_2",
        userId: ALICE_UID,
        name: "Bad Goal",
        targetAmount: 100.0,
        savedAmount: 0.0,
        deadlineMillis: Date.now() + 86400000,
        category: "Other",
        iconName: "star",
        completed: false,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Contribution
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("contributions")
      .doc("c_1")
      .set({
        userId: ALICE_UID,
        goalId: "goal_1",
        amount: 100.0,
        note: "Monthly deposit",
        source: "manual",
        dateMillis: Date.now() - 1000,
        createdAt: past,
      })
  );

  // Transaction
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 42.5,
        category: "Food",
        note: "Dinner",
        dateMillis: Date.now() - 1000,
        recurring: "NONE",
        roundUpAdded: 7.5,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Budget
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("budgets")
      .doc("b_1")
      .set({
        userId: ALICE_UID,
        category: "Food",
        monthlyLimit: 500.0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Reminder
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reminders")
      .doc("r_1")
      .set({
        userId: ALICE_UID,
        title: "Payday Transfer",
        type: "SAVING_DAY",
        amount: 250.0,
        dayOfMonth: 15,
        enabled: true,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Challenge
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("challenges")
      .doc("ch_1")
      .set({
        userId: ALICE_UID,
        title: "52-Week Saver",
        kind: "FIFTY_TWO_WEEK",
        targetDays: 52,
        dailyAmount: 25.0,
        completedDates: ["2026-11-29"],
        streakCount: 1,
        totalSaved: 25.0,
        active: true,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Impulse Wishlist
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("wishlist")
      .doc("w_1")
      .set({
        userId: ALICE_UID,
        title: "Mechanical Keyboard",
        price: 149.0,
        coolingHours: 48,
        targetGoalId: "goal_1",
        unlockAtMillis: Date.now() + 48 * 3600 * 1000,
        status: "COOLING",
        createdAt: past,
        updatedAt: past,
      })
  );

  // Circle
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("circles")
      .doc("cir_1")
      .set({
        userId: ALICE_UID,
        name: "Kyoto Squad",
        targetAmount: 6000.0,
        savedAmount: 2450.0,
        members: [
          { name: "You", contributed: 1100.0, avatarColor: "#E8EFA6" },
          { name: "Maya", contributed: 800.0, avatarColor: "#F5D0DC" },
        ],
        nudges: ["Maya cheered your deposit!"],
        demoMode: true,
        createdAt: past,
        updatedAt: past,
      })
  );

  // List queries succeed for owner, fail for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("goals").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
});
