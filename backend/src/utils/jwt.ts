import jwt, { Secret, SignOptions } from 'jsonwebtoken';
import crypto from 'crypto';
import { env } from '../config/env';

export interface TokenPayload {
  userId: string;
  email: string;
  role: string;
  universityId: string | null;
}

export function generateAccessToken(payload: TokenPayload): string {
  const secret: Secret = env.JWT_ACCESS_SECRET;
  const options: SignOptions = { expiresIn: '15m' };
  return jwt.sign({ ...payload, jti: crypto.randomUUID() }, secret, options);
}

export function generateRefreshToken(payload: TokenPayload): string {
  const secret: Secret = env.JWT_REFRESH_SECRET;
  const options: SignOptions = { expiresIn: '7d' };
  return jwt.sign({ ...payload, jti: crypto.randomUUID() }, secret, options);
}

export function verifyAccessToken(token: string): TokenPayload {
  return jwt.verify(token, env.JWT_ACCESS_SECRET as Secret) as TokenPayload;
}

export function verifyRefreshToken(token: string): TokenPayload {
  return jwt.verify(token, env.JWT_REFRESH_SECRET as Secret) as TokenPayload;
}
