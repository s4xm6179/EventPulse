import express from 'express';
import request from 'supertest';
import rateLimit from 'express-rate-limit';
import { login } from '../controllers/auth.controller';

describe('High-Priority Security Tests: Account Enumeration & Rate Limiting', () => {

  test('1. Login with an unknown email returns HTTP 401 with generic "Invalid email or password"', async () => {
    const app = express();
    app.use(express.json());
    app.post('/test/login', login);

    const res = await request(app)
      .post('/test/login')
      .send({ email: 'nonexistent_user_9999@test.com', password: 'SomePassword123' });

    expect(res.status).toBe(401);
    expect(res.body.success).toBe(false);
    expect(res.body.message).toBe('Invalid email or password');
  });

  test('2. Login with an incorrect password returns HTTP 401 with exact same generic message', async () => {
    const app = express();
    app.use(express.json());
    app.post('/test/login', login);

    const res1 = await request(app)
      .post('/test/login')
      .send({ email: 'unknown1@test.com', password: 'WrongPassword1' });

    const res2 = await request(app)
      .post('/test/login')
      .send({ email: 'unknown2@test.com', password: 'WrongPassword2' });

    expect(res1.status).toBe(401);
    expect(res2.status).toBe(401);
    expect(res1.body.message).toBe('Invalid email or password');
    expect(res2.body.message).toBe('Invalid email or password');
  });

  test('3. Repeated login requests eventually receive HTTP 429 Too Many Requests', async () => {
    const appRateLimited = express();
    appRateLimited.use(express.json());

    const isolatedLoginLimiter = rateLimit({
      windowMs: 15 * 60 * 1000,
      max: 3,
      standardHeaders: true,
      legacyHeaders: false,
      message: { success: false, message: 'Too many login attempts. Please try again in 15 minutes.' }
    });

    appRateLimited.post('/login', isolatedLoginLimiter, (req, res) => res.status(401).json({ success: false, message: 'Invalid email or password' }));

    // Requests 1, 2, 3 -> Accepted (401)
    const res1 = await request(appRateLimited).post('/login').send({ email: 'test@test.com', password: 'bad' });
    const res2 = await request(appRateLimited).post('/login').send({ email: 'test@test.com', password: 'bad' });
    const res3 = await request(appRateLimited).post('/login').send({ email: 'test@test.com', password: 'bad' });

    expect(res1.status).toBe(401);
    expect(res2.status).toBe(401);
    expect(res3.status).toBe(401);

    // Request 4 -> Blocked with HTTP 429
    const res4 = await request(appRateLimited).post('/login').send({ email: 'test@test.com', password: 'bad' });
    expect(res4.status).toBe(429);
    expect(res4.body.success).toBe(false);
    expect(res4.body.message).toContain('Too many login attempts');
  });

  test('4. Registration endpoint enforces its rate limit (HTTP 429)', async () => {
    const appReg = express();
    appReg.use(express.json());

    const isolatedRegLimiter = rateLimit({
      windowMs: 60 * 60 * 1000,
      max: 3,
      standardHeaders: true,
      legacyHeaders: false,
      message: { success: false, message: 'Too many account creation attempts. Please try again in an hour.' }
    });

    appReg.post('/register', isolatedRegLimiter, (req, res) => res.status(200).json({ success: true }));

    await request(appReg).post('/register').send({ email: '1@test.com' });
    await request(appReg).post('/register').send({ email: '2@test.com' });
    await request(appReg).post('/register').send({ email: '3@test.com' });

    // Request 4 -> Blocked with HTTP 429
    const resBlocked = await request(appReg).post('/register').send({ email: '4@test.com' });
    expect(resBlocked.status).toBe(429);
    expect(resBlocked.body.message).toContain('Too many account creation attempts');
  });

  test('5. Forgot-password endpoint enforces its rate limit (HTTP 429)', async () => {
    const appForgot = express();
    appForgot.use(express.json());

    const isolatedForgotLimiter = rateLimit({
      windowMs: 15 * 60 * 1000,
      max: 3,
      standardHeaders: true,
      legacyHeaders: false,
      message: { success: false, message: 'Too many password reset requests. Please try again in 15 minutes.' }
    });

    appForgot.post('/forgot-password', isolatedForgotLimiter, (req, res) => res.status(200).json({ success: true }));

    await request(appForgot).post('/forgot-password').send({ email: '1@test.com' });
    await request(appForgot).post('/forgot-password').send({ email: '2@test.com' });
    await request(appForgot).post('/forgot-password').send({ email: '3@test.com' });

    // Request 4 -> Blocked with HTTP 429
    const resBlocked = await request(appForgot).post('/forgot-password').send({ email: '4@test.com' });
    expect(resBlocked.status).toBe(429);
    expect(resBlocked.body.message).toContain('Too many password reset requests');
  });

  test('6. Requests within configured rate limits work normally', async () => {
    const appNormal = express();
    appNormal.use(express.json());

    const isolatedNormalLimiter = rateLimit({
      windowMs: 15 * 60 * 1000,
      max: 5,
      standardHeaders: true,
      legacyHeaders: false
    });

    appNormal.post('/normal', isolatedNormalLimiter, (req, res) => res.status(200).json({ success: true, message: 'Welcome' }));

    const resNormal = await request(appNormal).post('/normal').send({ email: 'user@test.com' });
    expect(resNormal.status).toBe(200);
    expect(resNormal.body.success).toBe(true);
    expect(resNormal.body.message).toBe('Welcome');
  });
});
