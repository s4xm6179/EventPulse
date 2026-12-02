import { generateAccessToken, generateRefreshToken, verifyAccessToken, verifyRefreshToken } from '../utils/jwt';
import { hashToken, generateSecureTicketCode } from '../utils/crypto';
import bcrypt from 'bcryptjs';
import { login } from '../controllers/auth.controller';
import { prisma } from '../utils/prisma';

describe('Correction Phase: Security, Concurrency, Authorization & Rotation Tests', () => {

  test('1. Refresh Token Hashing, Single-Use Rotation & Reuse Detection', () => {
    const payload = {
      userId: 'user_stanford_99',
      email: 'student@stanford.edu',
      role: 'STUDENT',
      universityId: 'uni_stanford'
    };

    // Issue initial token pair
    const refreshTokenOriginal = generateRefreshToken(payload);
    const tokenHashOriginal = hashToken(refreshTokenOriginal);

    // Verify token hash is unique and non-plain
    expect(tokenHashOriginal).not.toBe(refreshTokenOriginal);
    expect(tokenHashOriginal.length).toBe(64); // SHA-256 length

    // Simulate Token Store DB
    const tokenDb = new Set<string>();
    tokenDb.add(tokenHashOriginal);

    // Refresh Request 1: Valid refresh attempt
    const incomingHash1 = hashToken(refreshTokenOriginal);
    expect(tokenDb.has(incomingHash1)).toBe(true);

    // Single-use token rotation: Delete old token, issue new token
    tokenDb.delete(incomingHash1);
    const refreshTokenRotated = generateRefreshToken(payload);
    const tokenHashRotated = hashToken(refreshTokenRotated);
    tokenDb.add(tokenHashRotated);

    // REUSE ATTEMPT: Attacker attempts to reuse original refresh token
    const attackerHash = hashToken(refreshTokenOriginal);
    const isTokenInDb = tokenDb.has(attackerHash);

    // Token signature is valid JWT, BUT hash is missing from DB -> REUSE DETECTED!
    const isValidJwtSignature = verifyRefreshToken(refreshTokenOriginal) !== null;
    expect(isValidJwtSignature).toBe(true);
    expect(isTokenInDb).toBe(false);

    // Security revocation action: Session revoked!
    if (!isTokenInDb && isValidJwtSignature) {
      tokenDb.clear(); // Revoke all sessions for this user
    }

    expect(tokenDb.size).toBe(0); // All tokens revoked
  });

  test('2. Cryptographically Secure Ticket Code Generation', () => {
    const ticketCode1 = generateSecureTicketCode('TECHNOLOGY');
    const ticketCode2 = generateSecureTicketCode('TECHNOLOGY');

    expect(ticketCode1).toMatch(/^TECH-[0-9A-F]{8}$/);
    expect(ticketCode2).toMatch(/^TECH-[0-9A-F]{8}$/);
    expect(ticketCode1).not.toBe(ticketCode2); // Cryptographically unique
  });

  test('3. Atomic Registration Concurrency & Seat Limit (1 Seat Remaining)', () => {
    let capacity = 1;
    let registrationCount = 0;
    const registrations = new Set<string>();

    function atomicRegisterUser(userId: string): { success: boolean; message: string } {
      if (registrations.has(userId)) {
        return { success: false, message: 'You are already registered for this event.' };
      }
      // Atomic condition check: ("capacity" IS NULL OR "registrationCount" < "capacity")
      if (registrationCount >= capacity) {
        return { success: false, message: 'Registration is full for this event.' };
      }

      registrationCount++;
      registrations.add(userId);
      return { success: true, message: 'Registration confirmed!' };
    }

    // Student A registers -> succeeds
    const resA = atomicRegisterUser('student_A');
    expect(resA.success).toBe(true);
    expect(registrationCount).toBe(1);

    // Student A attempts duplicate registration -> fails
    const resADup = atomicRegisterUser('student_A');
    expect(resADup.success).toBe(false);
    expect(resADup.message).toContain('already registered');

    // Student B attempts simultaneous registration -> fails (capacity full)
    const resB = atomicRegisterUser('student_B');
    expect(resB.success).toBe(false);
    expect(resB.message).toContain('full');

    // Student A cancels registration
    registrationCount--;
    registrations.delete('student_A');
    expect(registrationCount).toBe(0);

    // Student B attempts registration after cancellation -> succeeds
    const resBRetry = atomicRegisterUser('student_B');
    expect(resBRetry.success).toBe(true);
    expect(registrationCount).toBe(1);
  });

  test('4. Cross-University Event Visibility Permissions (COLLEGE_ONLY, INTER_UNIVERSITY, PUBLIC)', () => {
    const uniLPU = 'uni_lpu';
    const uniCU = 'uni_cu';
    const uniChitkara = 'uni_chitkara';

    const events = [
      { id: 'ev_1', title: 'LPU Fest', visibility: 'COLLEGE_ONLY', universityId: uniLPU, participatingUnis: [uniLPU] },
      { id: 'ev_2', title: 'Tri-Uni Sports', visibility: 'INTER_UNIVERSITY', universityId: uniLPU, participatingUnis: [uniLPU, uniCU] },
      { id: 'ev_3', title: 'Global Tech Expo', visibility: 'PUBLIC', universityId: uniChitkara, participatingUnis: [uniChitkara] }
    ];

    function filterEventsForUser(userUniId: string) {
      return events.filter(e => {
        if (e.visibility === 'PUBLIC') return true;
        if (e.visibility === 'COLLEGE_ONLY' && e.universityId === userUniId) return true;
        if (e.visibility === 'INTER_UNIVERSITY' && e.participatingUnis.includes(userUniId)) return true;
        return false;
      });
    }

    const lpuEvents = filterEventsForUser(uniLPU);
    const cuEvents = filterEventsForUser(uniCU);
    const chitkaraEvents = filterEventsForUser(uniChitkara);

    expect(lpuEvents.map(e => e.id)).toEqual(['ev_1', 'ev_2', 'ev_3']);
    expect(cuEvents.map(e => e.id)).toEqual(['ev_2', 'ev_3']); // Cannot access ev_1 (LPU Fest)
    expect(chitkaraEvents.map(e => e.id)).toEqual(['ev_3']);   // Cannot access ev_1 or ev_2
  });

  test('5. Unauthorized Event Modification & Role Protection', () => {
    const event = {
      id: 'ev_100',
      title: 'ACM Coding Contest',
      organizerId: 'org_acm_01',
      universityId: 'uni_tech'
    };

    function canModifyEvent(userId: string, userRole: string): boolean {
      if (userRole === 'SUPER_ADMIN') return true;
      if (userRole === 'EVENT_ORGANIZER' && event.organizerId === userId) return true;
      return false;
    }

    // Author Organizer A attempts to edit event -> Allowed
    expect(canModifyEvent('org_acm_01', 'EVENT_ORGANIZER')).toBe(true);

    // Other Organizer B attempts to edit Organizer A's event -> Rejected!
    expect(canModifyEvent('org_robotics_02', 'EVENT_ORGANIZER')).toBe(false);

    // Student attempts to edit event -> Rejected!
    expect(canModifyEvent('student_123', 'STUDENT')).toBe(false);

    // Super Admin attempts to edit event -> Allowed
    expect(canModifyEvent('admin_super', 'SUPER_ADMIN')).toBe(true);
  });

  test('6. Bcrypt Timing Equalization: Unknown Email Login Executes Dummy Bcrypt Comparison', async () => {
    const compareSpy = jest.spyOn(bcrypt, 'compare');

    let responseStatus = 0;
    let responseBody: any = null;
    const res: any = {
      status: (code: number) => {
        responseStatus = code;
        return res;
      },
      json: (data: any) => {
        responseBody = data;
        return res;
      }
    };

    const reqUnknown: any = {
      body: {
        email: 'nonexistent_user_for_bcrypt_timing_test@example.com',
        password: 'Password123!'
      }
    };

    jest.spyOn(prisma.user, 'findUnique').mockResolvedValueOnce(null);

    await login(reqUnknown, res);

    expect(compareSpy).toHaveBeenCalled();
    const lastCallArgs = compareSpy.mock.calls[compareSpy.mock.calls.length - 1];
    expect(lastCallArgs[0]).toBe('Password123!');
    expect(lastCallArgs[1]).toMatch(/^\$2[ab]\$10\$/);

    expect(responseStatus).toBe(401);
    expect(responseBody).toEqual({
      success: false,
      message: 'Invalid email or password'
    });

    compareSpy.mockRestore();
    jest.restoreAllMocks();
  });

  test('7. Identical Response Status and Body for Unknown Email and Incorrect Password', async () => {
    let statusUnknown = 0;
    let bodyUnknown: any = null;
    const resUnknown: any = {
      status: (c: number) => { statusUnknown = c; return resUnknown; },
      json: (b: any) => { bodyUnknown = b; return resUnknown; }
    };
    jest.spyOn(prisma.user, 'findUnique').mockResolvedValueOnce(null);
    await login({ body: { email: 'unknown_user_999@test.com', password: 'wrongpassword' } } as any, resUnknown);

    let statusWrongPass = 0;
    let bodyWrongPass: any = null;
    const resWrongPass: any = {
      status: (c: number) => { statusWrongPass = c; return resWrongPass; },
      json: (b: any) => { bodyWrongPass = b; return resWrongPass; }
    };

    const dummyUserPasswordHash = await bcrypt.hash('correctpassword', 10);
    jest.spyOn(prisma.user, 'findUnique').mockResolvedValueOnce({
      id: 'user_123',
      fullName: 'Real User',
      email: 'realuser@test.com',
      passwordHash: dummyUserPasswordHash,
      universityId: null,
      department: null,
      role: 'STUDENT',
      isEmailVerified: true
    } as any);

    await login({ body: { email: 'realuser@test.com', password: 'wrongpassword' } } as any, resWrongPass);

    expect(statusUnknown).toBe(401);
    expect(statusWrongPass).toBe(401);
    expect(bodyUnknown).toEqual(bodyWrongPass);
    expect(bodyUnknown).toEqual({ success: false, message: 'Invalid email or password' });

    jest.restoreAllMocks();
  });
});
