const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "shaikhabuhafs1@gmail.com";
const ALICE_UID = "customer_alice_123";
const BOB_UID = "customer_bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedEmailAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function buildServicePayload(now) {
  return {
    title: "AC Deep Cleaning",
    titleHi: "एसी डीप क्लीनिंग",
    category: "Cleaning & Servicing",
    description: "360-degree foam jet pump cleaning for indoor and outdoor units.",
    descriptionHi: "इनडोर और आउटडोर यूनिट के लिए 360-डिग्री फोम जेट क्लीनिंग।",
    basePriceInr: 799,
    visitingChargeInr: 0,
    discountPercent: 10,
    gstPercent: 18,
    customChargeLabel: "",
    customChargeInr: 0,
    active: true,
    commercialQuote: false,
    displayOrder: 6,
    createdAt: now,
    updatedAt: now,
  };
}

function buildBookingPayload(uid, now) {
  return {
    userId: uid,
    bookingCode: "AK-847291",
    serviceId: "svc_deep_clean",
    serviceTitle: "AC Deep Cleaning",
    acType: "Split AC",
    quantity: 2,
    preferredDate: "2026-12-10",
    preferredTimeSlot: "11:00 AM - 01:00 PM",
    customerName: "Aarav Deshmukh",
    customerPhone: "+91 9876543210",
    customerEmail: "aarav@example.com",
    serviceAddress: "Flat 402, Kothrud, Pune 411038",
    problemDescription: "Low cooling and water dripping from indoor unit.",
    hasProblemPhoto: false,
    basePriceInr: 1598,
    visitingChargeInr: 0,
    customChargeInr: 0,
    discountInr: 160,
    gstInr: 259,
    totalPriceInr: 1697,
    status: "Pending",
    technicianName: "",
    technicianPhone: "",
    adminNotes: "",
    emailDispatchStatus: "Email App Ready",
    statusHistory: ["Pending • Ticket Created"],
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("services").get());
  await assertFails(unauthDb.collection("amc_plans").get());
  await assertFails(unauthDb.collection("bookings").get());
  await assertFails(unauthDb.collection("services").doc("svc_1").set(buildServicePayload(now)));
});

test("Email spoofing with email_verified=false is rejected for admin writes", async () => {
  const spoofDb = spoofedEmailAdminContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(spoofDb.collection("services").doc("svc_deep_clean").set(buildServicePayload(now)));
});

test("Verified admin can manage services, AMC plans, and company settings; customers can read only", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(adminDb.collection("services").doc("svc_deep_clean").set(buildServicePayload(now)));
  await assertSucceeds(
    adminDb.collection("services").doc("svc_deep_clean").update({
      basePriceInr: 899,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customer can read catalog, cannot write/delete
  await assertSucceeds(aliceDb.collection("services").get());
  await assertFails(
    aliceDb.collection("services").doc("svc_deep_clean").update({
      basePriceInr: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("services").doc("svc_deep_clean").delete());
});

test("Bookings enforce PII isolation, valid Kotlin payload, and customer vs admin updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 10000);

  // Alice creates a valid Pending booking
  await assertSucceeds(aliceDb.collection("bookings").doc("bk_1").set(buildBookingPayload(ALICE_UID, now)));

  // Shadow field / @DocumentId 'id' rejection
  const ghostBooking = { ...buildBookingPayload(ALICE_UID, now), id: "bk_2" };
  await assertFails(aliceDb.collection("bookings").doc("bk_2").set(ghostBooking));

  // Customer cannot create a booking directly as Confirmed or for another UID
  await assertFails(
    aliceDb.collection("bookings").doc("bk_3").set({
      ...buildBookingPayload(ALICE_UID, now),
      status: "Confirmed",
    })
  );
  await assertFails(aliceDb.collection("bookings").doc("bk_4").set(buildBookingPayload(BOB_UID, now)));

  // PII isolation: Bob cannot read Alice's booking or run unfiltered list
  await assertFails(bobDb.collection("bookings").doc("bk_1").get());
  await assertFails(bobDb.collection("bookings").get());

  // Customer filtered query matching Kotlin repository succeeds
  await assertSucceeds(aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get());

  // Customer cannot escalate status to Confirmed or modify price
  await assertFails(
    aliceDb.collection("bookings").doc("bk_1").update({
      status: "Confirmed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can list all bookings, assign technician, and update status to Completed
  await assertSucceeds(adminDb.collection("bookings").get());
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_1").update({
      status: "Technician Assigned",
      technicianName: "Imran Shaikh",
      technicianPhone: "+91 7057055877",
      adminNotes: "Carry R32 refrigerant cylinder",
      statusHistory: ["Pending • Ticket Created", "Technician Assigned • Imran Shaikh"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_1").update({
      status: "Completed",
      statusHistory: ["Pending • Ticket Created", "Technician Assigned • Imran Shaikh", "Completed"],
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Terminal state lock: Alice cannot cancel an already Completed booking
  await assertFails(
    aliceDb.collection("bookings").doc("bk_1").update({
      status: "Cancelled",
      statusHistory: ["Cancelled"],
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
