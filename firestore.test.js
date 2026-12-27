const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write any DEEPFIND collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/meetings`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/research`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/exams`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/memories`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/auditLogs`).get());
  await assertFails(
    unauth.doc(`users/${ALICE_UID}/memories/mem_1`).set({
      userId: ALICE_UID,
      title: "Hack",
      content: "Unauthorized write",
      category: "PREFERENCE",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation blocks Bob from Alice's subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/memories/mem_1`).set({
      userId: ALICE_UID,
      title: "Research Goal",
      content: "Focus on analytic number theory.",
      category: "RESEARCH",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertFails(bobDb.doc(`users/${ALICE_UID}/memories/mem_1`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/memories`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/memories/mem_1`).update({
      title: "Tampered",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/memories/mem_1`).delete());
});

test("AgentTask create, list, partial update, immutable guards, and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Empty list query succeeds without referencing existing()
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/tasks`).get());

  // Valid create matching Kotlin TaskRepository payload (NO `id` field)
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).set({
      userId: ALICE_UID,
      title: "Analyze Collatz stopping times",
      prompt: "Investigate Collatz behavior for odd integers modulo 16.",
      department: "Mathematics & Unsolved Problems",
      status: "RUNNING",
      selectedAgentIds: ["agent_01", "agent_03", "agent_02"],
      planSummary: "Plan drafted by CEO Agent.",
      agentContributions: "",
      synthesis: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      status: "COMPLETED",
      agentContributions: "Math Agent: Checked modulo 16 residues.",
      synthesis: "No counterexample found; experimental observation only.",
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_2`).set({
      userId: ALICE_UID,
      title: "Future spoof",
      prompt: "Invalid timestamp test",
      department: "Leadership & Meetings",
      status: "PENDING",
      selectedAgentIds: ["agent_01"],
      planSummary: "",
      agentContributions: "",
      synthesis: "",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject shadow/ghost field (`id` or `isAdmin`)
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_3`).set({
      id: "task_3",
      userId: ALICE_UID,
      title: "Ghost ID",
      prompt: "Should fail",
      department: "Leadership & Meetings",
      status: "PENDING",
      selectedAgentIds: ["agent_01"],
      planSummary: "",
      agentContributions: "",
      synthesis: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid status enum
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      status: "solved_forever",
      updatedAt: pastDate(500),
    })
  );
});

test("MeetingRecord, ResearchProject, ExamReport, and append-only AuditLog validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(8000);

  // MeetingRecord
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/meetings/meet_1`).set({
      userId: ALICE_UID,
      title: "Goldbach Review Board",
      meetingType: "Mathematics Meeting",
      agenda: "Review small even integer experiments.",
      participantIds: ["agent_01", "agent_03", "agent_02", "agent_06"],
      chairpersonId: "agent_01",
      status: "COMPLETED",
      rounds: 2,
      transcriptText: "Chair: Opening review.",
      summary: "Experimental only.",
      decisions: ["Keep status as OPEN_CONJECTURE."],
      actionItems: ["Run Goldbach check up to 10,000."],
      createdAt: created,
      updatedAt: created,
    })
  );

  // ResearchProject
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/research/res_1`).set({
      userId: ALICE_UID,
      title: "Collatz Conjecture",
      area: "Number Theory",
      problemStatement: "Does every positive integer reach 1 under 3n+1 / n/2?",
      epistemicStatus: "OPEN_CONJECTURE",
      findings: "Initial literature review logged.",
      failedApproaches: "Naive modulo 4 induction stalls.",
      lastExperimentSummary: "Tested n=27: 111 steps, peak 9232.",
      checkpointNote: "Checkpoint 1 saved.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // ExamReport
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/exams/exam_1`).set({
      userId: ALICE_UID,
      title: "CBSE Class 12 Calculus Mock",
      board: "CBSE",
      classLevel: "Class 12",
      subject: "Mathematics",
      mode: "ANSWER_GENERATOR",
      answerStyle: "Exam-ready",
      sourceQuestionText: "Evaluate integral of sin(x) dx.",
      outputText: "-cos(x) + C",
      disclaimer: "AI-generated estimate, not an official marking scheme.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // AuditLog create & delete allowed; update forbidden (immutable append-only)
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/auditLogs/log_1`).set({
      userId: ALICE_UID,
      eventType: "MEETING_COMPLETED",
      summary: "Goldbach Review Board completed with 3 agents.",
      actor: "CEO Agent",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/auditLogs/log_1`).update({
      summary: "Erased evidence",
    })
  );
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/auditLogs/log_1`).delete());
});
