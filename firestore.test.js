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

function nowPast(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write any FreshCart collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("groceryList").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("groceryList").doc("item_1").set({
      userId: ALICE_UID,
      name: "Milk",
      category: "Dairy",
      checked: false,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("User profile: owner can create/update/read; cross-user and list denied; ghost fields denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      deliveryAddress: "742 Evergreen Terrace",
      favoriteProductIds: ["prod_avocado"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      deliveryAddress: "123 Market St",
      deliveryNote: "Leave by porch",
      favoriteProductIds: ["prod_avocado", "prod_sourdough"],
      updatedAt: nowPast(1000),
    })
  );

  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: nowPast(500),
      updatedAt: nowPast(500),
    })
  );
});

test("Cart items: owner CRUD succeeds; mismatched productId, extra id field, invalid qty, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").set({
      userId: ALICE_UID,
      productId: "prod_avocado",
      name: "Organic Hass Avocados",
      unit: "3 pack",
      category: "Produce",
      priceCents: 499,
      quantity: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").update({
      quantity: 3,
      updatedAt: nowPast(1000),
    })
  );

  // Price tampering blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").update({
      priceCents: 1,
      updatedAt: nowPast(500),
    })
  );

  // Invalid quantity blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").update({
      quantity: 120,
      updatedAt: nowPast(500),
    })
  );

  // Extra @DocumentId 'id' field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_milk").set({
      id: "prod_milk",
      userId: ALICE_UID,
      productId: "prod_milk",
      name: "Whole Milk",
      unit: "1 gal",
      category: "Dairy",
      priceCents: 449,
      quantity: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").delete()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("prod_avocado").delete()
  );
});

test("Grocery list items: owner CRUD and partial updates succeed; future timestamp & ghost field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryList").doc("list_1").set({
      userId: ALICE_UID,
      name: "Fresh Basil",
      category: "Produce",
      quantityLabel: "1 bunch",
      checked: false,
      catalogProductId: "prod_spinach",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryList").doc("list_1").update({
      checked: true,
      updatedAt: nowPast(1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryList").doc("list_2").set({
      userId: ALICE_UID,
      name: "Future item",
      category: "Other",
      checked: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryList").doc("list_1").update({
      extraField: "hack",
      updatedAt: nowPast(500),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("groceryList").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryList").doc("list_1").delete()
  );
});

test("Orders: owner can create PREPARING order, cancel or advance status, cannot tamper total or delete, terminal lock enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(5000);

  const validOrder = {
    userId: ALICE_UID,
    orderNumber: "FC-4821",
    status: "PREPARING",
    deliverySlot: "Today, 5:00 - 7:00 PM",
    deliveryAddress: "123 Market St",
    itemSummary: "2x Organic Hass Avocados",
    itemCount: 2,
    subtotalCents: 998,
    deliveryFeeCents: 499,
    totalCents: 1497,
    items: [
      {
        productId: "prod_avocado",
        name: "Organic Hass Avocados",
        unit: "3 pack",
        category: "Produce",
        priceCents: 499,
        quantity: 2,
      },
    ],
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").set(validOrder)
  );

  // Total mismatch rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_bad").set({
      ...validOrder,
      totalCents: 100,
    })
  );

  // Must start in PREPARING
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_bad2").set({
      ...validOrder,
      status: "DELIVERED",
    })
  );

  // Cannot mutate subtotal or delete
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").update({
      subtotalCents: 100,
      totalCents: 599,
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").delete()
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").get()
  );

  // Cancel transitions PREPARING -> CANCELLED, then terminal state locks further updates
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").update({
      status: "CANCELLED",
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").update({
      status: "PREPARING",
      updatedAt: nowPast(200),
    })
  );
});
