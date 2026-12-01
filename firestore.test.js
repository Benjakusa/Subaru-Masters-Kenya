const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_uid_1";
const OWNER_TOKEN = { email: "twinsistersgraphics@gmail.com", email_verified: true };
const SPOOF_TOKEN = { email: "twinsistersgraphics@gmail.com", email_verified: false };
const CUSTOMER_UID = "cust_uid_1";
const OTHER_UID = "other_uid_2";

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

test("Unauthenticated public user can read published catalog, fails unfiltered/draft reads, and cannot write or access bookings/admins", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const t = new Date(Date.now() - 5000);
    await db.collection("products").doc("prod_pub").set({
      name: "Forester SF Timing Kit",
      categoryId: "cat_engine",
      price: 28500,
      stock: true,
      models: ["Forester (SF, SG, SH)"],
      images: ["slot://hero_parts"],
      featured: true,
      published: true,
      created: 1,
      createdBy: OWNER_UID,
      createdAt: t,
      updatedAt: t,
    });
    await db.collection("products").doc("prod_draft").set({
      name: "Draft Hidden Part",
      categoryId: "cat_engine",
      stock: true,
      models: ["Forester (SF, SG, SH)"],
      images: ["slot://hero_parts"],
      featured: false,
      published: false,
      created: 2,
      createdBy: OWNER_UID,
      createdAt: t,
      updatedAt: t,
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("products").where("published", "==", true).get());
  await assertSucceeds(unauthDb.collection("services").where("published", "==", true).get());
  await assertSucceeds(unauthDb.collection("products").doc("prod_pub").get());

  // Must deny unfiltered queries, unpublished drafts, writes, and private collections
  await assertFails(unauthDb.collection("products").get());
  await assertFails(unauthDb.collection("products").doc("prod_draft").get());
  await assertFails(unauthDb.collection("products").doc("prod_pub").update({ price: 1 }));
  await assertFails(unauthDb.collection("products").doc("prod_new").set({ name: "Hack" }));
  await assertFails(unauthDb.collection("admins").doc(OWNER_UID).get());
  await assertFails(unauthDb.collection("users").doc(CUSTOMER_UID).collection("bookings").get());
});

test("Verified owner admin can create, partial-update, and delete products; spoofed unverified email fails", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, OWNER_TOKEN).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", SPOOF_TOKEN).firestore();
  const now = new Date(Date.now() - 2000);

  const validProduct = {
    name: "Impreza GH2 Full Service Kit",
    categoryId: "cat_filters",
    price: 9800,
    stock: true,
    models: ["Impreza (GC8, GG2, GH2, 22B)"],
    partNumber: "SMK-GH2-KIT",
    summary: "Oil, air, cabin filters and synthetic oil",
    description: "Genuine service kit for Impreza GH2.",
    images: ["slot://hero_parts"],
    featured: true,
    published: true,
    created: 1700000000,
    createdBy: OWNER_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(spoofDb.collection("products").doc("prod_spoof").set({
    ...validProduct,
    createdBy: "spoof_uid",
  }));

  await assertSucceeds(ownerDb.collection("products").doc("prod_gh2").set(validProduct));

  // Partial update preserving createdBy & createdAt
  await assertSucceeds(
    ownerDb.collection("products").doc("prod_gh2").update({
      price: 10200,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation and ghost fields
  await assertFails(
    ownerDb.collection("products").doc("prod_gh2").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    ownerDb.collection("products").doc("prod_ghost").set({
      ...validProduct,
      ghostField: "hack",
    })
  );
});

test("Non-admin signed-in customer can list published products with filter, fails unfiltered list, and cannot write products", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const t = new Date(Date.now() - 5000);
    await db.collection("products").doc("prod_pub").set({
      name: "Forester SF Timing Kit",
      categoryId: "cat_engine",
      price: 28500,
      stock: true,
      models: ["Forester (SF, SG, SH)"],
      images: ["slot://hero_parts"],
      featured: true,
      published: true,
      created: 1,
      createdBy: OWNER_UID,
      createdAt: t,
      updatedAt: t,
    });
    await db.collection("products").doc("prod_draft").set({
      name: "Draft Hidden Part",
      categoryId: "cat_engine",
      stock: true,
      models: ["Forester (SF, SG, SH)"],
      images: ["slot://hero_parts"],
      featured: false,
      published: false,
      created: 2,
      createdBy: OWNER_UID,
      createdAt: t,
      updatedAt: t,
    });
  });

  const custDb = testEnv.authenticatedContext(CUSTOMER_UID, { email: "cust@example.com", email_verified: true }).firestore();

  // Filtered query matching allow list
  await assertSucceeds(custDb.collection("products").where("published", "==", true).get());
  // Unfiltered query must fail
  await assertFails(custDb.collection("products").get());
  // Direct get of unpublished draft must fail
  await assertFails(custDb.collection("products").doc("prod_draft").get());
  // Customer write to products must fail
  await assertFails(custDb.collection("products").doc("prod_pub").update({ price: 1, updatedAt: new Date(Date.now() - 500) }));
});

test("Bookings are strictly isolated per user", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID, { email: "cust@example.com", email_verified: true }).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID, { email: "other@example.com", email_verified: true }).firestore();
  const t = new Date(Date.now() - 1000);

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("bookings").doc("bk_1").set({
      userId: CUSTOMER_UID,
      fullName: "James Mwangi",
      phone: "254743216316",
      carModel: "Impreza (GC8, GG2, GH2, 22B)",
      carYear: "2012",
      plate: "KBR 123A",
      service: "General Periodic Servicing & GH2 Kits",
      preferredDate: "Mon, 07 Dec 2026",
      timeSlot: "Morning",
      notes: "Check radiator top hose",
      createdAt: t,
      updatedAt: t,
    })
  );

  await assertSucceeds(custDb.collection("users").doc(CUSTOMER_UID).collection("bookings").get());
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).collection("bookings").get());
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).collection("bookings").doc("bk_1").get());
});
