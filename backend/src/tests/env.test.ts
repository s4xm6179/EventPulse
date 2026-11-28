import { validateEnv } from '../config/env';

describe('Environment Variable Security & CORS Validation Tests', () => {

  const validBaseEnv = {
    DATABASE_URL: 'postgresql://user:pass@localhost:5432/db',
    JWT_ACCESS_SECRET: '12345678901234567890123456789012', // 32 chars
    JWT_REFRESH_SECRET: 'abcdefghijklmnopqrstuvwxyz123456', // 32 chars
    NODE_ENV: 'development',
    ALLOWED_ORIGINS: '*'
  };

  test('1. Rejects JWT_ACCESS_SECRET shorter than 32 characters', () => {
    const invalidEnv = {
      ...validBaseEnv,
      JWT_ACCESS_SECRET: 'short_secret_only_17_chars'
    };

    expect(() => validateEnv(invalidEnv)).toThrow('[FATAL ERROR] JWT_ACCESS_SECRET is insecure. Must contain at least 32 characters');
  });

  test('2. Rejects JWT_REFRESH_SECRET shorter than 32 characters', () => {
    const invalidEnv = {
      ...validBaseEnv,
      JWT_REFRESH_SECRET: 'short_refresh_secret'
    };

    expect(() => validateEnv(invalidEnv)).toThrow('[FATAL ERROR] JWT_REFRESH_SECRET is insecure. Must contain at least 32 characters');
  });

  test('3. Accepts JWT secrets that meet or exceed 32 characters', () => {
    const result = validateEnv(validBaseEnv);
    expect(result.JWT_ACCESS_SECRET.length).toBeGreaterThanOrEqual(32);
    expect(result.JWT_REFRESH_SECRET.length).toBeGreaterThanOrEqual(32);
  });

  test('4. Rejects wildcard CORS "*" in production mode', () => {
    const prodWildcardEnv = {
      ...validBaseEnv,
      NODE_ENV: 'production',
      ALLOWED_ORIGINS: '*'
    };

    expect(() => validateEnv(prodWildcardEnv)).toThrow('[FATAL ERROR] Insecure CORS configuration in production mode. ALLOWED_ORIGINS cannot be empty or wildcard "*"');
  });

  test('5. Accepts explicit trusted origin domain in production mode', () => {
    const prodValidEnv = {
      ...validBaseEnv,
      NODE_ENV: 'production',
      ALLOWED_ORIGINS: 'https://eventpulse.app,https://admin.eventpulse.app'
    };

    const result = validateEnv(prodValidEnv);
    expect(result.ALLOWED_ORIGINS).toBe('https://eventpulse.app,https://admin.eventpulse.app');
  });

  test('6. Accepts wildcard CORS "*" in development mode', () => {
    const devEnv = {
      ...validBaseEnv,
      NODE_ENV: 'development',
      ALLOWED_ORIGINS: '*'
    };

    const result = validateEnv(devEnv);
    expect(result.ALLOWED_ORIGINS).toBe('*');
  });
});
