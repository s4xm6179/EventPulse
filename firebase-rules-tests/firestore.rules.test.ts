import {
  initializeTestEnvironment,
  RulesTestEnvironment,
  assertFails,
  assertSucceeds
} from '@firebase/rules-unit-testing';
import * as fs from 'fs';
import * as path from 'path';

let testEnv: RulesTestEnvironment;

beforeAll(async () => {
  const rulesPath = path.resolve(__dirname, '../firestore.rules');
  const rulesContent = fs.readFileSync(rulesPath, 'utf8');

  testEnv = await initializeTestEnvironment({
    projectId: 'eventpulse-rules-test',
    firestore: {
      rules: rulesContent,
      host: '127.0.0.1',
      port: 8080
    }
  });
});

afterAll(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

describe('EventPulse Firestore Security Rules Suite', () => {

  test('1. Unauthenticated profile read is DENIED', async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore();
    await assertFails(unauthDb.collection('users').doc('user_A').get());
  });

  test('2. User A cannot read User B profile', async () => {
    const userA = testEnv.authenticatedContext('user_A_2', { email: 'a2@univ.edu' }).firestore();
    await assertFails(userA.collection('users').doc('user_B_2').get());
  });

  test('3. User A can read their own profile', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('users').doc('user_A_3').set({
        uid: 'user_A_3',
        fullName: 'User A',
        email: 'a3@univ.edu',
        role: 'STUDENT',
        accountStatus: 'ACTIVE',
        emailVerified: false
      });
    });

    const userA = testEnv.authenticatedContext('user_A_3', { email: 'a3@univ.edu' }).firestore();
    await assertSucceeds(userA.collection('users').doc('user_A_3').get());
  });

  test('4. Self-assigned ADMIN role on profile creation is REJECTED', async () => {
    const userA = testEnv.authenticatedContext('user_A_4', { email: 'a4@univ.edu', email_verified: false }).firestore();
    await assertFails(userA.collection('users').doc('user_A_4').set({
      uid: 'user_A_4',
      fullName: 'User A',
      email: 'a4@univ.edu',
      photoUrl: null,
      universityId: '',
      universityName: 'Tech University',
      department: 'Computer Science',
      role: 'ADMIN',
      accountStatus: 'ACTIVE',
      emailVerified: false,
      createdAt: new Date(),
      updatedAt: new Date()
    }));
  });

  test('5. Self-service ORGANIZER role selection on profile creation is ALLOWED', async () => {
    const userA = testEnv.authenticatedContext('user_A_5', { email: 'a5@univ.edu', email_verified: false }).firestore();
    await assertSucceeds(userA.collection('users').doc('user_A_5').set({
      uid: 'user_A_5',
      fullName: 'User A',
      email: 'a5@univ.edu',
      photoUrl: null,
      universityId: '',
      universityName: 'Tech University',
      department: 'Computer Science',
      role: 'ORGANIZER',
      accountStatus: 'ACTIVE',
      emailVerified: false,
      createdAt: new Date(),
      updatedAt: new Date()
    }));
  });

  test('6. Direct client registration creation is DENIED', async () => {
    const studentCtx = testEnv.authenticatedContext('student_direct_6', { email: 'student6@univ.edu' }).firestore();
    await assertFails(studentCtx.collection('registrations').doc('ev_01_student_direct_6').set({
      eventId: 'ev_01',
      userId: 'student_direct_6',
      ticketCode: 'EP-HACKED-CODE',
      status: 'CONFIRMED',
      checkedIn: false
    }));
  });

  test('7. Direct client registration cancellation is DENIED', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('registrations').doc('ev_01_student_cancel_7').set({
        eventId: 'ev_01',
        userId: 'student_cancel_7',
        ticketCode: 'EP-TICKET-1234',
        status: 'CONFIRMED',
        checkedIn: false
      });
    });

    const studentCtx = testEnv.authenticatedContext('student_cancel_7', { email: 'student7@univ.edu' }).firestore();
    await assertFails(studentCtx.collection('registrations').doc('ev_01_student_cancel_7').update({
      status: 'CANCELLED'
    }));
  });

  test('8. Direct client check-in update on registration is DENIED', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('registrations').doc('ev_01_student_checkin_8').set({
        eventId: 'ev_01',
        userId: 'student_checkin_8',
        ticketCode: 'EP-TICKET-1234',
        status: 'CONFIRMED',
        checkedIn: false
      });
    });

    const orgCtx = testEnv.authenticatedContext('org_checkin_8', { email: 'org8@univ.edu' }).firestore();
    await assertFails(orgCtx.collection('registrations').doc('ev_01_student_checkin_8').update({
      checkedIn: true
    }));
  });

  test('9. Student user CANNOT create event', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('users').doc('student_user_9').set({
        uid: 'student_user_9',
        role: 'STUDENT',
        universityId: 'col_lpu'
      });
    });

    const studentCtx = testEnv.authenticatedContext('student_user_9', { email: 'student9@lpu.in' }).firestore();
    await assertFails(studentCtx.collection('events').doc('ev_illegal_09').set({
      title: 'Illegal Student Event',
      organizerId: 'student_user_9',
      universityId: 'col_lpu',
      registrationCount: 0,
      status: 'PUBLISHED'
    }));
  });

  test('10. Organizer user CAN create event for their college', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('users').doc('org_user_10').set({
        uid: 'org_user_10',
        role: 'ORGANIZER',
        universityId: 'col_lpu'
      });
    });

    const orgCtx = testEnv.authenticatedContext('org_user_10', { email: 'org10@lpu.in' }).firestore();
    await assertSucceeds(orgCtx.collection('events').doc('ev_valid_10').set({
      title: 'Valid LPU Event',
      organizerId: 'org_user_10',
      universityId: 'col_lpu',
      registrationCount: 0,
      status: 'PUBLISHED'
    }));
  });

  test('11. Non-owner organizer CANNOT edit or delete another organizer event', async () => {
    const attackerCtx = testEnv.authenticatedContext('org_attacker_11', { email: 'attacker11@lpu.in' }).firestore();
    await assertFails(attackerCtx.collection('events').doc('ev_victim_11').update({
      title: 'Hacked Title'
    }));
    await assertFails(attackerCtx.collection('events').doc('ev_victim_11').delete());
  });
});
