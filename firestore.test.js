const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_dev_123";
const BOB_UID = "bob_dev_456";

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

test("Unauthenticated user: cannot read or write projects, clients, or gateways", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("clients").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("gateways").get());

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      title: "Landing Web",
      clientName: "Acme",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner: valid Kotlin create, partial update, list, and delete succeed for projects", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const projectsRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  await assertSucceeds(
    projectsRef.doc("proj_1").set({
      userId: ALICE_UID,
      title: "Tienda Online Dinámica",
      clientName: "Café Norte",
      planTier: "ESTANDAR",
      billingCycle: "TRIMESTRAL",
      status: "EN_PROGRESO",
      notes: "Panel editable de catálogo y precios",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(projectsRef.get());

  await assertSucceeds(
    projectsRef.doc("proj_1").update({
      status: "COMPLETADO",
      notes: "Desplegado en producción",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(projectsRef.doc("proj_1").delete());
});

test("Authenticated owner: valid Kotlin create and partial update succeed for clients and gateways", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const clientsRef = aliceDb.collection("users").doc(ALICE_UID).collection("clients");
  await assertSucceeds(
    clientsRef.doc("cli_1").set({
      userId: ALICE_UID,
      name: "María López",
      contactPhone: "+584126012186",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      membershipStatus: "ACTIVA",
      gatewayName: "Stripe",
      amountUsd: 19.99,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(clientsRef.get());
  await assertSucceeds(
    clientsRef.doc("cli_1").update({
      membershipStatus: "PAUSADA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const gatewaysRef = aliceDb.collection("users").doc(ALICE_UID).collection("gateways");
  await assertSucceeds(
    gatewaysRef.doc("gw_stripe").set({
      userId: ALICE_UID,
      name: "Stripe",
      providerType: "CARD",
      enabled: true,
      accountLabel: "acct_live_devstudio",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(gatewaysRef.get());
  await assertSucceeds(
    gatewaysRef.doc("gw_stripe").update({
      enabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: Bob cannot access or modify Alice's projects, clients, or gateways", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("projects").doc("alice_proj").set({
      userId: ALICE_UID,
      title: "Portal Privado",
      clientName: "Cliente VIP",
      planTier: "AVANZADO",
      billingCycle: "ANUAL",
      status: "EN_PROGRESO",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("clients").doc("alice_cli").set({
      userId: ALICE_UID,
      name: "Cliente VIP",
      contactPhone: "04120000000",
      planTier: "AVANZADO",
      billingCycle: "ANUAL",
      membershipStatus: "ACTIVA",
      gatewayName: "PayPal",
      amountUsd: 349.99,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").doc("alice_proj").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("projects").doc("alice_proj").update({
      status: "COMPLETADO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("alice_cli").delete());
});

test("Security bounds: reject @DocumentId field, ghost fields, immutable mutation, invalid enum, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const projectsRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  // Reject extra @DocumentId 'id' key
  await assertFails(
    projectsRef.doc("proj_bad_id").set({
      id: "proj_bad_id",
      userId: ALICE_UID,
      title: "Bad ID",
      clientName: "Test",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost field
  await assertFails(
    projectsRef.doc("proj_ghost").set({
      userId: ALICE_UID,
      title: "Ghost",
      clientName: "Test",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid enum
  await assertFails(
    projectsRef.doc("proj_enum").set({
      userId: ALICE_UID,
      title: "Bad Enum",
      clientName: "Test",
      planTier: "ENTERPRISE",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    projectsRef.doc("proj_future").set({
      userId: ALICE_UID,
      title: "Future TS",
      clientName: "Test",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  // Valid create, then reject createdAt mutation
  await assertSucceeds(
    projectsRef.doc("proj_imm").set({
      userId: ALICE_UID,
      title: "Immutable Check",
      clientName: "Test",
      planTier: "BASICO",
      billingCycle: "TRIMESTRAL",
      status: "PENDIENTE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    projectsRef.doc("proj_imm").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
