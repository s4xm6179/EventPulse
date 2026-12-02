import {
  registerForEventFirestore,
  cancelRegistrationFirestore,
  checkInAttendeeFirestore
} from '../controllers/registration.controller';

process.env.FIRESTORE_EMULATOR_HOST = '127.0.0.1:8080';
process.env.FIREBASE_PROJECT_ID = 'eventpulse-b980d';

function getDb() {
  const adminApp = require('firebase-admin/app');
  const adminFirestore = require('firebase-admin/firestore');

  if (adminApp.getApps().length === 0) {
    adminApp.initializeApp({ projectId: 'eventpulse-b980d' });
  }
  return adminFirestore.getFirestore();
}

function mockResponse() {
  const res: any = {};
  res.status = jest.fn().mockReturnValue(res);
  res.json = jest.fn().mockReturnValue(res);
  return res;
}

describe('EventPulse Complete End-to-End Functional Test Suite', () => {
  let db: any;

  beforeAll(async () => {
    db = getDb();
  });

  beforeEach(async () => {
    const collections = ['events', 'registrations', 'users', 'organizerAffiliations', 'colleges'];
    for (const col of collections) {
      const snapshot = await db.collection(col).get();
      const batch = db.batch();
      snapshot.docs.forEach((doc: any) => batch.delete(doc.ref));
      await batch.commit();
    }
  });

  test('E2E Workflow 1: Student Account Profile, Primary College Selection & Persistence', async () => {
    const studentUid = 'student_e2e_001';
    await db.collection('users').doc(studentUid).set({
      uid: studentUid,
      fullName: 'Student E2E Tester',
      email: 'student.e2e@lpu.in',
      photoUrl: null,
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      department: 'Computer Science',
      role: 'STUDENT',
      accountStatus: 'ACTIVE',
      emailVerified: true
    });

    const userDoc = await db.collection('users').doc(studentUid).get();
    expect(userDoc.exists).toBe(true);
    expect(userDoc.data()?.universityId).toBe('col_lpu');
    expect(userDoc.data()?.role).toBe('STUDENT');
  });

  test('E2E Workflow 2: College Feed Scoping & Event Search', async () => {
    await db.collection('events').doc('ev_lpu_01').set({
      title: 'LPU Hackathon 2026',
      universityId: 'col_lpu',
      status: 'PUBLISHED',
      category: 'TECHNOLOGY'
    });
    await db.collection('events').doc('ev_stanford_01').set({
      title: 'Stanford AI Conference',
      universityId: 'col_stanford',
      status: 'PUBLISHED',
      category: 'TECHNOLOGY'
    });

    const lpuEventsSnapshot = await db.collection('events')
      .where('universityId', '==', 'col_lpu')
      .where('status', '==', 'PUBLISHED')
      .get();

    const eventIds = lpuEventsSnapshot.docs.map((doc: any) => doc.id);
    expect(eventIds).toContain('ev_lpu_01');
    expect(eventIds).not.toContain('ev_stanford_01');
  });

  test('E2E Workflow 3: Full Registration Cycle - Form Responses, Ticket Generation & Capacity Enforcement', async () => {
    await db.collection('events').doc('ev_e2e_capacity').set({
      title: 'LPU AI Summit',
      status: 'PUBLISHED',
      capacity: 2,
      registrationCount: 0,
      universityId: 'col_lpu',
      organizerId: 'org_e2e_owner',
      customFormFields: [
        { id: 'f_tshirt', title: 'T-Shirt Size', isRequired: true }
      ]
    });

    const reqMissingForm: any = {
      params: { eventId: 'ev_e2e_capacity' },
      body: { formResponses: [] },
      user: { userId: 'student_e2e_01', email: 's01@lpu.in' }
    };
    const resMissingForm = mockResponse();
    await registerForEventFirestore(reqMissingForm, resMissingForm);
    expect(resMissingForm.status).toHaveBeenCalledWith(400);
    expect(resMissingForm.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: "Required question missing: 'T-Shirt Size'"
    }));

    const reqValid1: any = {
      params: { eventId: 'ev_e2e_capacity' },
      body: { formResponses: [{ fieldId: 'f_tshirt', fieldTitle: 'T-Shirt Size', value: 'Large' }] },
      user: { userId: 'student_e2e_01', email: 's01@lpu.in' }
    };
    const resValid1 = mockResponse();
    await registerForEventFirestore(reqValid1, resValid1);
    expect(resValid1.status).toHaveBeenCalledWith(201);

    const resDup = mockResponse();
    await registerForEventFirestore(reqValid1, resDup);
    expect(resDup.status).toHaveBeenCalledWith(400);
    expect(resDup.json).toHaveBeenCalledWith(expect.objectContaining({
      message: 'You are already registered for this event.'
    }));

    const reqValid2: any = {
      params: { eventId: 'ev_e2e_capacity' },
      body: { formResponses: [{ fieldId: 'f_tshirt', fieldTitle: 'T-Shirt Size', value: 'Medium' }] },
      user: { userId: 'student_e2e_02', email: 's02@lpu.in' }
    };
    const resValid2 = mockResponse();
    await registerForEventFirestore(reqValid2, resValid2);
    expect(resValid2.status).toHaveBeenCalledWith(201);

    const reqValid3: any = {
      params: { eventId: 'ev_e2e_capacity' },
      body: { formResponses: [{ fieldId: 'f_tshirt', fieldTitle: 'T-Shirt Size', value: 'Small' }] },
      user: { userId: 'student_e2e_03', email: 's03@lpu.in' }
    };
    const resValid3 = mockResponse();
    await registerForEventFirestore(reqValid3, resValid3);
    expect(resValid3.status).toHaveBeenCalledWith(400);
    expect(resValid3.json).toHaveBeenCalledWith(expect.objectContaining({
      message: 'Event capacity is full.'
    }));
  });

  test('E2E Workflow 4: Cancellation Cycle & Ticket Invalidation', async () => {
    await db.collection('events').doc('ev_cancel_cycle').set({
      title: 'LPU Music Fest',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 1,
      universityId: 'col_lpu',
      organizerId: 'org_e2e_owner'
    });
    await db.collection('registrations').doc('ev_cancel_cycle_student_cancel_01').set({
      eventId: 'ev_cancel_cycle',
      userId: 'student_cancel_01',
      ticketCode: 'EP-TICKET-CANCELTEST',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const reqCancel: any = {
      params: { eventId: 'ev_cancel_cycle' },
      user: { userId: 'student_cancel_01', email: 'scancel@lpu.in' }
    };
    const resCancel = mockResponse();
    await cancelRegistrationFirestore(reqCancel, resCancel);
    expect(resCancel.status).toHaveBeenCalledWith(200);

    const evDoc = await db.collection('events').doc('ev_cancel_cycle').get();
    expect(evDoc.data()?.registrationCount).toBe(0);

    await db.collection('users').doc('org_e2e_owner').set({ uid: 'org_e2e_owner', role: 'ORGANIZER' });
    await db.collection('organizerAffiliations').doc('org_e2e_owner_col_lpu').set({ organizerUid: 'org_e2e_owner', collegeId: 'col_lpu', status: 'APPROVED' });

    const reqCheckIn: any = {
      params: { eventId: 'ev_cancel_cycle' },
      body: { ticketCode: 'EP-TICKET-CANCELTEST' },
      user: { userId: 'org_e2e_owner', email: 'orgowner@lpu.in' }
    };
    const resCheckIn = mockResponse();
    await checkInAttendeeFirestore(reqCheckIn, resCheckIn);
    expect(resCheckIn.status).toHaveBeenCalledWith(400);
    expect(resCheckIn.json).toHaveBeenCalledWith(expect.objectContaining({
      message: 'Ticket registration was cancelled.'
    }));
  });

  test('E2E Workflow 5: Organizer Verification, Check-In Execution & Duplicate Check-In Protection', async () => {
    await db.collection('users').doc('org_approved_e2e').set({
      uid: 'org_approved_e2e',
      role: 'ORGANIZER',
      universityId: 'col_lpu'
    });
    await db.collection('organizerAffiliations').doc('org_approved_e2e_col_lpu').set({
      id: 'org_approved_e2e_col_lpu',
      organizerUid: 'org_approved_e2e',
      collegeId: 'col_lpu',
      status: 'APPROVED'
    });
    await db.collection('events').doc('ev_checkin_e2e').set({
      title: 'LPU Robotics Expo',
      organizerId: 'org_approved_e2e',
      universityId: 'col_lpu',
      status: 'PUBLISHED'
    });
    await db.collection('registrations').doc('ev_checkin_e2e_student_e2e').set({
      eventId: 'ev_checkin_e2e',
      userId: 'student_e2e',
      ticketCode: 'EP-TICKET-E2E-CHECKIN-1234',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const reqCheckIn1: any = {
      params: { eventId: 'ev_checkin_e2e' },
      body: { ticketCode: 'EP-TICKET-E2E-CHECKIN-1234' },
      user: { userId: 'org_approved_e2e', email: 'org@lpu.in' }
    };
    const resCheckIn1 = mockResponse();
    await checkInAttendeeFirestore(reqCheckIn1, resCheckIn1);
    expect(resCheckIn1.status).toHaveBeenCalledWith(200);

    const regDoc = await db.collection('registrations').doc('ev_checkin_e2e_student_e2e').get();
    expect(regDoc.data()?.checkedIn).toBe(true);

    const resCheckIn2 = mockResponse();
    await checkInAttendeeFirestore(reqCheckIn1, resCheckIn2);
    expect(resCheckIn2.status).toHaveBeenCalledWith(400);
    expect(resCheckIn2.json).toHaveBeenCalledWith(expect.objectContaining({
      message: 'Ticket is already checked in.'
    }));
  });
});
