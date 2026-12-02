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

  test('5. Self-assigned ORGANIZER role on profile creation is REJECTED', async () => {
    const userA = testEnv.authenticatedContext('user_A_5', { email: 'a5@univ.edu', email_verified: false }).firestore();
    await assertFails(userA.collection('users').doc('user_A_5').set({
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

  test('9. Primary college WITHOUT approved affiliation CANNOT create event', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('users').doc('org_unapproved_9').set({
        uid: 'org_unapproved_9',
        role: 'ORGANIZER',
        universityId: 'col_lpu'
      });
    });

    const orgCtx = testEnv.authenticatedContext('org_unapproved_9', { email: 'org9@lpu.in' }).firestore();
    await assertFails(orgCtx.collection('events').doc('ev_unapproved_09').set({
      title: 'Unapproved LPU Event',
      organizerId: 'org_unapproved_9',
      universityId: 'col_lpu',
      registrationCount: 0,
      status: 'PUBLISHED'
    }));
  });

  test('10. Student self-approval of affiliation on update is REJECTED', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('organizerAffiliations').doc('student_self_10_col_lpu').set({
        id: 'student_self_10_col_lpu',
        organizerUid: 'student_self_10',
        collegeId: 'col_lpu',
        status: 'PENDING'
      });
    });

    const studentCtx = testEnv.authenticatedContext('student_self_10', { email: 'student10@lpu.in' }).firestore();
    await assertFails(studentCtx.collection('organizerAffiliations').doc('student_self_10_col_lpu').update({
      status: 'APPROVED'
    }));
  });

  test('11. Organizer WITHOUT approved affiliation CANNOT edit or delete event', async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      await context.firestore().collection('events').doc('ev_no_aff_11').set({
        title: 'Original Event',
        organizerId: 'org_no_aff_11',
        universityId: 'col_lpu',
        registrationCount: 0,
        status: 'PUBLISHED'
      });
    });

    const orgCtx = testEnv.authenticatedContext('org_no_aff_11', { email: 'org11@lpu.in' }).firestore();
    await assertFails(orgCtx.collection('events').doc('ev_no_aff_11').update({
      title: 'Edited Title'
    }));
    await assertFails(orgCtx.collection('events').doc('ev_no_aff_11').delete());
  });
});
