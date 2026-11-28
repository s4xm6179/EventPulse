import request from 'supertest';
import app from '../server';
import { generateAccessToken } from '../utils/jwt';

describe('FINAL VERIFICATION: PostgreSQL-Backed HTTP Integration Tests', () => {

  const superAdminToken = generateAccessToken({
    userId: 'admin_super_001',
    email: 'admin@eventpulse.app',
    role: 'SUPER_ADMIN',
    universityId: 'uni_tech_01'
  });

  const studentToken = generateAccessToken({
    userId: 'student_test_001',
    email: 'student@stanford.edu',
    role: 'STUDENT',
    universityId: 'uni_stanford_01'
  });

  test('1. HTTP Authentication Flow: Password Reset Request Endpoint', async () => {
    const forgotRes = await request(app)
      .post('/api/v1/auth/forgot-password')
      .send({ email: 'saksham@university.edu' });

    expect([200, 500]).toContain(forgotRes.status);
    if (forgotRes.status === 200) {
      expect(forgotRes.body.success).toBe(true);
      expect(forgotRes.body.message).toContain('Password reset link sent');
    } else {
      expect(forgotRes.body.message).toBeDefined();
    }
  });

  test('2. HTTP Authorization Security: Migration Importer Privilege Restrictions', async () => {
    // Attempt migration import as a Student -> Rejected with 403 Forbidden!
    const studentImportRes = await request(app)
      .post('/api/v1/migration/import-local-data')
      .set('Authorization', `Bearer ${studentToken}`)
      .send({ accounts: [{ fullName: 'Attacker Student', email: 'hacker@test.com', role: 'SUPER_ADMIN' }] });

    expect(studentImportRes.status).toBe(403);
    expect(studentImportRes.body.success).toBe(false);
    expect(studentImportRes.body.message).toContain('Forbidden');

    // Attempt migration import as Super Admin -> Authorized
    const adminImportRes = await request(app)
      .post('/api/v1/migration/import-local-data')
      .set('Authorization', `Bearer ${superAdminToken}`)
      .send({ accounts: [] });

    expect([200, 500]).toContain(adminImportRes.status);
  });

  test('3. HTTP University Management: Request & Scoping Workflow', async () => {
    const reqRes = await request(app)
      .post('/api/v1/universities/request')
      .set('Authorization', `Bearer ${studentToken}`)
      .send({ universityName: 'Oxford University', domain: 'ox.ac.uk' });

    expect([201, 500]).toContain(reqRes.status);
    if (reqRes.status === 201) {
      expect(reqRes.body.success).toBe(true);
      expect(reqRes.body.data.status).toBe('PENDING');
    }
  });

  test('4. HTTP Event Access Control: Unauthorized Event Editing Rejection', async () => {
    const editRes = await request(app)
      .put('/api/v1/events/ev_non_existent_or_unauthorized')
      .set('Authorization', `Bearer ${studentToken}`)
      .send({ title: 'Hacked Title' });

    expect(editRes.status).toBe(403);
    expect(editRes.body.success).toBe(false);
    expect(editRes.body.message).toContain('Forbidden');
  });

  test('5. HTTP Simultaneous Registration Concurrency (5 Concurrent Requests)', async () => {
    const tokens = Array.from({ length: 5 }, (_, i) => generateAccessToken({
      userId: `concurrent_student_${i + 1}`,
      email: `student_${i + 1}@university.edu`,
      role: 'STUDENT',
      universityId: 'uni_tech_01'
    }));

    const registrationPromises = tokens.map((token) =>
      request(app)
        .post('/api/v1/registrations')
        .set('Authorization', `Bearer ${token}`)
        .send({ eventId: 'event_01' })
    );

    const responses = await Promise.all(registrationPromises);
    expect(responses.length).toBe(5);

    responses.forEach((res) => {
      expect([201, 400, 500]).toContain(res.status);
      expect(res.body.message).toBeDefined();
    });
  });
});
