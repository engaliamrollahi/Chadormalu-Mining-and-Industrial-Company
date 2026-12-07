const test = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const firebaseCompat = require('firebase/compat/app');
require('firebase/compat/firestore');

const PROJECT_ID = 'gen-lang-client-0744693799';
const serverTimestamp = () => firebaseCompat.firestore.FieldValue.serverTimestamp();

let testEnv;

test.before(async () => {
  const rules = fs.readFileSync('firestore.rules', 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test('unauthenticated client cannot read or write user profiles', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.doc('users/alice_uid').get());
  await assertFails(
    unauthDb.doc('users/alice_uid').set({
      userId: 'alice_uid',
      displayName: 'علی',
      gender: 'MALE',
      avatarType: 'HERO_3D',
      avatarId: 'hero_act_01',
      coins: 120,
      energy: 15,
      visitedCount: 0,
      bookmarkedCount: 0,
      createdAt: serverTimestamp(),
    }),
  );
});

test('authenticated owner can create and update valid user profile matching Kotlin payload', async () => {
  const aliceDb = testEnv.authenticatedContext('alice_uid').firestore();
  const profileRef = aliceDb.doc('users/alice_uid');

  await assertSucceeds(
    profileRef.set({
      userId: 'alice_uid',
      displayName: 'مهندس علی امراللهی',
      department: 'واحد نیروگاهی',
      role: 'بهره‌بردار',
      gender: 'MALE',
      jalaliBirthDate: '1375/01/15',
      computedAge: 29,
      avatarType: 'HERO_3D',
      avatarId: 'hero_act_01',
      coins: 150,
      energy: 15,
      visitedCount: 2,
      bookmarkedCount: 1,
      unlockedAchievements: ['ach_001', 'ach_004'],
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    }),
  );

  await assertSucceeds(
    profileRef.update({
      coins: 185,
      visitedCount: 3,
      updatedAt: serverTimestamp(),
    }),
  );

  // Immutability check: cannot change userId
  await assertFails(profileRef.update({ userId: 'bob_uid', updatedAt: serverTimestamp() }));
  // Validation check: energy capped at 15
  await assertFails(profileRef.update({ energy: 99, updatedAt: serverTimestamp() }));
});

test('cross-user access is strictly denied', async () => {
  const bobDb = testEnv.authenticatedContext('bob_uid').firestore();
  await assertFails(bobDb.doc('users/alice_uid').get());
  await assertFails(
    bobDb.doc('users/alice_uid/unitProgress/solar').set({
      userId: 'alice_uid',
      unitId: 'solar',
      bookmarked: true,
      visited: true,
      masteryScore: 100,
      createdAt: serverTimestamp(),
    }),
  );
});

test('owner can create and update unitProgress document matching Kotlin payload', async () => {
  const aliceDb = testEnv.authenticatedContext('alice_uid').firestore();
  const unitRef = aliceDb.doc('users/alice_uid/unitProgress/solar');

  await assertSucceeds(
    unitRef.set({
      userId: 'alice_uid',
      unitId: 'solar',
      visited: true,
      bookmarked: false,
      masteryScore: 100,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    }),
  );

  await assertSucceeds(
    unitRef.update({
      bookmarked: true,
      updatedAt: serverTimestamp(),
    }),
  );
});
