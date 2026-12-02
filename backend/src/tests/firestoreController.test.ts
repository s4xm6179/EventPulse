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

describe('Firestore Controllers Integration Tests (against Firestore Emulator)', () => {
  let db: any;

  beforeAll(async () => {
    db = getDb();
  });

  beforeEach(async () => {
    const collections = ['events', 'registrations', 'users', 'organizerAffiliations'];
    for (const col of collections) {
      const snapshot = await db.collection(col).get();
      const batch = db.batch();
      snapshot.docs.forEach((doc: any) => batch.delete(doc.ref));
      await batch.commit();
    }
  });

  test('1. registerForEventFirestore: Successful registration increments count and generates ticketCode', async () => {
    await db.collection('events').doc('ev_test_01').set({
      title: 'LPU Summit',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 0,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });

    const req: any = {
      params: { eventId: 'ev_test_01' },
      body: { formResponses: [] },
      user: { userId: 'student_101', email: 'student101@lpu.in' }
    };
    const res = mockResponse();

    await registerForEventFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(201);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: true,
      message: 'Registration confirmed!'
    }));

    const regDoc = await db.collection('registrations').doc('ev_test_01_student_101').get();
    expect(regDoc.exists).toBe(true);
    expect(regDoc.data()?.ticketCode).toContain('EP-TICKET-');

    const evDoc = await db.collection('events').doc('ev_test_01').get();
    expect(evDoc.data()?.registrationCount).toBe(1);
  });

  test('2. registerForEventFirestore: Duplicate registration is REJECTED', async () => {
    await db.collection('events').doc('ev_test_02').set({
      title: 'LPU Hackathon',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 1,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });
    await db.collection('registrations').doc('ev_test_02_student_102').set({
      eventId: 'ev_test_02',
      userId: 'student_102',
      status: 'CONFIRMED'
    });

    const req: any = {
      params: { eventId: 'ev_test_02' },
      body: { formResponses: [] },
      user: { userId: 'student_102', email: 'student102@lpu.in' }
    };
    const res = mockResponse();

    await registerForEventFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'You are already registered for this event.'
    }));
  });

  test('3. registerForEventFirestore: Registration for FULL capacity event is REJECTED', async () => {
    await db.collection('events').doc('ev_test_full').set({
      title: 'Full Event',
      status: 'PUBLISHED',
      capacity: 2,
      registrationCount: 2,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });

    const req: any = {
      params: { eventId: 'ev_test_full' },
      body: { formResponses: [] },
      user: { userId: 'student_103', email: 'student103@lpu.in' }
    };
    const res = mockResponse();

    await registerForEventFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Event capacity is full.'
    }));
  });

  test('4. cancelRegistrationFirestore: Successful cancellation decrements count', async () => {
    await db.collection('events').doc('ev_test_cancel').set({
      title: 'LPU Workshop',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 1,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });
    await db.collection('registrations').doc('ev_test_cancel_student_201').set({
      eventId: 'ev_test_cancel',
      userId: 'student_201',
      status: 'CONFIRMED'
    });

    const req: any = {
      params: { eventId: 'ev_test_cancel' },
      user: { userId: 'student_201', email: 'student201@lpu.in' }
    };
    const res = mockResponse();

    await cancelRegistrationFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(200);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: true,
      message: 'Registration cancelled successfully.'
    }));

    const regDoc = await db.collection('registrations').doc('ev_test_cancel_student_201').get();
    expect(regDoc.data()?.status).toBe('CANCELLED');

    const evDoc = await db.collection('events').doc('ev_test_cancel').get();
    expect(evDoc.data()?.registrationCount).toBe(0);
  });

  test('5. cancelRegistrationFirestore: Repeated cancellation is REJECTED', async () => {
    await db.collection('events').doc('ev_test_dup_cancel').set({
      title: 'LPU Workshop',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 0,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });
    await db.collection('registrations').doc('ev_test_dup_cancel_student_202').set({
      eventId: 'ev_test_dup_cancel',
      userId: 'student_202',
      status: 'CANCELLED'
    });

    const req: any = {
      params: { eventId: 'ev_test_dup_cancel' },
      user: { userId: 'student_202', email: 'student202@lpu.in' }
    };
    const res = mockResponse();

    await cancelRegistrationFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Registration is already cancelled.'
    }));
  });

  test('6. checkInAttendeeFirestore: Successful check-in by authorized organizer', async () => {
    await db.collection('users').doc('org_checkin_301').set({
      uid: 'org_checkin_301',
      role: 'ORGANIZER',
      universityId: 'col_lpu'
    });
    await db.collection('organizerAffiliations').doc('org_checkin_301_col_lpu').set({
      id: 'org_checkin_301_col_lpu',
      organizerUid: 'org_checkin_301',
      collegeId: 'col_lpu',
      status: 'APPROVED'
    });
    await db.collection('events').doc('ev_checkin_01').set({
      title: 'LPU Expo',
      organizerId: 'org_checkin_301',
      universityId: 'col_lpu',
      status: 'PUBLISHED'
    });
    await db.collection('registrations').doc('ev_checkin_01_student_301').set({
      eventId: 'ev_checkin_01',
      userId: 'student_301',
      ticketCode: 'EP-TICKET-VALID1',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const req: any = {
      params: { eventId: 'ev_checkin_01' },
      body: { ticketCode: 'EP-TICKET-VALID1' },
      user: { userId: 'org_checkin_301', email: 'org301@lpu.in' }
    };
    const res = mockResponse();

    await checkInAttendeeFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(200);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: true,
      message: 'Check-in successful!'
    }));

    const regDoc = await db.collection('registrations').doc('ev_checkin_01_student_301').get();
    expect(regDoc.data()?.checkedIn).toBe(true);
  });

  test('7. checkInAttendeeFirestore: Repeated check-in for already checked-in ticket is REJECTED', async () => {
    await db.collection('users').doc('org_checkin_302').set({
      uid: 'org_checkin_302',
      role: 'ORGANIZER',
      universityId: 'col_lpu'
    });
    await db.collection('organizerAffiliations').doc('org_checkin_302_col_lpu').set({
      id: 'org_checkin_302_col_lpu',
      organizerUid: 'org_checkin_302',
      collegeId: 'col_lpu',
      status: 'APPROVED'
    });
    await db.collection('events').doc('ev_checkin_02').set({
      title: 'LPU Expo',
      organizerId: 'org_checkin_302',
      universityId: 'col_lpu',
      status: 'PUBLISHED'
    });
    await db.collection('registrations').doc('ev_checkin_02_student_302').set({
      eventId: 'ev_checkin_02',
      userId: 'student_302',
      ticketCode: 'EP-TICKET-ALREADY-USED',
      status: 'CONFIRMED',
      checkedIn: true
    });

    const req: any = {
      params: { eventId: 'ev_checkin_02' },
      body: { ticketCode: 'EP-TICKET-ALREADY-USED' },
      user: { userId: 'org_checkin_302', email: 'org302@lpu.in' }
    };
    const res = mockResponse();

    await checkInAttendeeFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Ticket is already checked in.'
    }));
  });

  test('8. checkInAttendeeFirestore: Check-in by STUDENT is REJECTED with Forbidden', async () => {
    await db.collection('users').doc('student_hacker').set({
      uid: 'student_hacker',
      role: 'STUDENT',
      universityId: 'col_lpu'
    });
    await db.collection('registrations').doc('ev_checkin_03_student_303').set({
      eventId: 'ev_checkin_03',
      userId: 'student_303',
      ticketCode: 'EP-TICKET-STUDENT-ATTEMPT',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const req: any = {
      params: { eventId: 'ev_checkin_03' },
      body: { ticketCode: 'EP-TICKET-STUDENT-ATTEMPT' },
      user: { userId: 'student_hacker', email: 'hacker@lpu.in' }
    };
    const res = mockResponse();

    await checkInAttendeeFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Forbidden. Organizer permissions required for ticket check-in.'
    }));
  });

  test('9. checkInAttendeeFirestore: Organizer WITHOUT approved affiliation is REJECTED', async () => {
    await db.collection('users').doc('org_unapproved_401').set({
      uid: 'org_unapproved_401',
      role: 'ORGANIZER',
      universityId: 'col_lpu'
    });
    await db.collection('events').doc('ev_checkin_04').set({
      title: 'LPU Expo',
      organizerId: 'org_unapproved_401',
      universityId: 'col_lpu',
      status: 'PUBLISHED'
    });
    await db.collection('registrations').doc('ev_checkin_04_student_401').set({
      eventId: 'ev_checkin_04',
      userId: 'student_401',
      ticketCode: 'EP-TICKET-UNAPPROVED-ORG',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const req: any = {
      params: { eventId: 'ev_checkin_04' },
      body: { ticketCode: 'EP-TICKET-UNAPPROVED-ORG' },
      user: { userId: 'org_unapproved_401', email: 'org401@lpu.in' }
    };
    const res = mockResponse();

    await checkInAttendeeFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Forbidden. You do not have an approved organizer affiliation for this college.'
    }));
  });

  test('10. Concurrent Transactions: Two simultaneous registrations competing for final seat - capacity is NEVER exceeded', async () => {
    await db.collection('events').doc('ev_last_seat').set({
      title: 'Last Seat Summit',
      status: 'PUBLISHED',
      capacity: 1,
      registrationCount: 0,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });

    const req1: any = { params: { eventId: 'ev_last_seat' }, body: { formResponses: [] }, user: { userId: 'student_compete_1', email: 'c1@lpu.in' } };
    const req2: any = { params: { eventId: 'ev_last_seat' }, body: { formResponses: [] }, user: { userId: 'student_compete_2', email: 'c2@lpu.in' } };

    const res1 = mockResponse();
    const res2 = mockResponse();

    await Promise.all([
      registerForEventFirestore(req1, res1),
      registerForEventFirestore(req2, res2)
    ]);

    const evDoc = await db.collection('events').doc('ev_last_seat').get();
    expect(evDoc.data()?.registrationCount).toBe(1);

    const statuses = [res1.status.mock.calls[0][0], res2.status.mock.calls[0][0]];
    expect(statuses).toContain(201);
    expect(statuses).toContain(400);
  });

  test('11. Concurrent Transactions: Two simultaneous cancellations for same registration - decrements EXACTLY ONCE', async () => {
    await db.collection('events').doc('ev_test_conc_cancel').set({
      title: 'LPU Summit',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 1,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });
    await db.collection('registrations').doc('ev_test_conc_cancel_student_500').set({
      eventId: 'ev_test_conc_cancel',
      userId: 'student_500',
      status: 'CONFIRMED'
    });

    const req1: any = { params: { eventId: 'ev_test_conc_cancel' }, user: { userId: 'student_500', email: 's500@lpu.in' } };
    const req2: any = { params: { eventId: 'ev_test_conc_cancel' }, user: { userId: 'student_500', email: 's500@lpu.in' } };

    const res1 = mockResponse();
    const res2 = mockResponse();

    await Promise.all([
      cancelRegistrationFirestore(req1, res1),
      cancelRegistrationFirestore(req2, res2)
    ]);

    const evDoc = await db.collection('events').doc('ev_test_conc_cancel').get();
    expect(evDoc.data()?.registrationCount).toBe(0);

    const statuses = [res1.status.mock.calls[0][0], res2.status.mock.calls[0][0]];
    expect(statuses).toContain(200);
    expect(statuses).toContain(400);
  });

  test('12. Concurrent Transactions: Two simultaneous check-in requests for same ticket - EXACTLY ONE succeeds', async () => {
    await db.collection('users').doc('org_checkin_conc').set({
      uid: 'org_checkin_conc',
      role: 'ORGANIZER',
      universityId: 'col_lpu'
    });
    await db.collection('organizerAffiliations').doc('org_checkin_conc_col_lpu').set({
      id: 'org_checkin_conc_col_lpu',
      organizerUid: 'org_checkin_conc',
      collegeId: 'col_lpu',
      status: 'APPROVED'
    });
    await db.collection('events').doc('ev_checkin_conc').set({
      title: 'LPU Expo Concurrent',
      organizerId: 'org_checkin_conc',
      universityId: 'col_lpu',
      status: 'PUBLISHED'
    });
    await db.collection('registrations').doc('ev_checkin_conc_student_501').set({
      eventId: 'ev_checkin_conc',
      userId: 'student_501',
      ticketCode: 'EP-TICKET-CONCURRENT-CHECKIN',
      status: 'CONFIRMED',
      checkedIn: false
    });

    const req1: any = { params: { eventId: 'ev_checkin_conc' }, body: { ticketCode: 'EP-TICKET-CONCURRENT-CHECKIN' }, user: { userId: 'org_checkin_conc', email: 'org_conc@lpu.in' } };
    const req2: any = { params: { eventId: 'ev_checkin_conc' }, body: { ticketCode: 'EP-TICKET-CONCURRENT-CHECKIN' }, user: { userId: 'org_checkin_conc', email: 'org_conc@lpu.in' } };

    const res1 = mockResponse();
    const res2 = mockResponse();

    await Promise.all([
      checkInAttendeeFirestore(req1, res1),
      checkInAttendeeFirestore(req2, res2)
    ]);

    const statuses = [res1.status.mock.calls[0][0], res2.status.mock.calls[0][0]];
    expect(statuses).toContain(200);
    expect(statuses).toContain(400);
  });

  test('13. registerForEventFirestore: Registration AFTER registrationDeadline is REJECTED', async () => {
    await db.collection('events').doc('ev_expired').set({
      title: 'Expired Deadline Event',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 0,
      registrationDeadline: Date.now() - 10000,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });

    const req: any = { params: { eventId: 'ev_expired' }, body: { formResponses: [] }, user: { userId: 'student_late', email: 'late@lpu.in' } };
    const res = mockResponse();

    await registerForEventFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Registration deadline has passed.'
    }));
  });

  test('14. registerForEventFirestore: Missing required custom form response is REJECTED', async () => {
    await db.collection('events').doc('ev_custom_req').set({
      title: 'Custom Form Event',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 0,
      customFormFields: [
        { id: 'field_req_01', title: 'T-Shirt Size', isRequired: true }
      ],
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });

    const req: any = { params: { eventId: 'ev_custom_req' }, body: { formResponses: [] }, user: { userId: 'student_incomplete', email: 'incomplete@lpu.in' } };
    const res = mockResponse();

    await registerForEventFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: "Required question missing: 'T-Shirt Size'"
    }));
  });

  test('15. cancelRegistrationFirestore: User attempting to cancel another user registration is REJECTED', async () => {
    await db.collection('events').doc('ev_other_cancel').set({
      title: 'Other Event',
      status: 'PUBLISHED',
      capacity: 100,
      registrationCount: 1,
      universityId: 'col_lpu',
      organizerId: 'org_01'
    });
    await db.collection('registrations').doc('ev_other_cancel_student_victim').set({
      eventId: 'ev_other_cancel',
      userId: 'student_victim',
      status: 'CONFIRMED'
    });

    const req: any = { params: { eventId: 'ev_other_cancel' }, user: { userId: 'student_attacker', email: 'attacker@lpu.in' } };
    const res = mockResponse();

    await cancelRegistrationFirestore(req, res);

    expect(res.status).toHaveBeenCalledWith(400);
    expect(res.json).toHaveBeenCalledWith(expect.objectContaining({
      success: false,
      message: 'Active registration not found.'
    }));
  });
});
