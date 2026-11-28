import dotenv from 'dotenv';
import path from 'path';

// Load environment variables from backend/.env
dotenv.config({ path: path.resolve(__dirname, '../../.env') });

export function validateEnv(customEnv: Record<string, string | undefined> = process.env) {
  const nodeEnv = customEnv.NODE_ENV || 'development';
  const isProd = nodeEnv === 'production';

  const dbUrl = customEnv.DATABASE_URL;
  if (!dbUrl || dbUrl.trim().length === 0) {
    throw new Error('[FATAL ERROR] Missing required environment variable: DATABASE_URL.');
  }

  const accessSecret = customEnv.JWT_ACCESS_SECRET;
  if (!accessSecret) {
    throw new Error('[FATAL ERROR] Missing required environment variable: JWT_ACCESS_SECRET.');
  }
  if (accessSecret.length < 32) {
    throw new Error(`[FATAL ERROR] JWT_ACCESS_SECRET is insecure. Must contain at least 32 characters (current length: ${accessSecret.length}).`);
  }

  const refreshSecret = customEnv.JWT_REFRESH_SECRET;
  if (!refreshSecret) {
    throw new Error('[FATAL ERROR] Missing required environment variable: JWT_REFRESH_SECRET.');
  }
  if (refreshSecret.length < 32) {
    throw new Error(`[FATAL ERROR] JWT_REFRESH_SECRET is insecure. Must contain at least 32 characters (current length: ${refreshSecret.length}).`);
  }

  const origins = customEnv.ALLOWED_ORIGINS ? customEnv.ALLOWED_ORIGINS.trim() : '';

  if (isProd) {
    if (!origins || origins === '*') {
      throw new Error('[FATAL ERROR] Insecure CORS configuration in production mode. ALLOWED_ORIGINS cannot be empty or wildcard "*". Must specify trusted origin domain(s).');
    }
  }

  return {
    PORT: parseInt(customEnv.PORT || '5000', 10),
    NODE_ENV: nodeEnv,
    DATABASE_URL: dbUrl,
    JWT_ACCESS_SECRET: accessSecret,
    JWT_REFRESH_SECRET: refreshSecret,
    JWT_ACCESS_EXPIRES_IN: customEnv.JWT_ACCESS_EXPIRES_IN || '15m',
    JWT_REFRESH_EXPIRES_IN: customEnv.JWT_REFRESH_EXPIRES_IN || '7d',
    ALLOWED_ORIGINS: origins || '*'
  };
}

export const env = validateEnv(process.env);
process.env.DATABASE_URL = env.DATABASE_URL;
