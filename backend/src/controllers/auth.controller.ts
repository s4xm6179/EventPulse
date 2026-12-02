import { Request, Response } from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { prisma } from '../utils/prisma';
import { generateAccessToken, generateRefreshToken, verifyRefreshToken } from '../utils/jwt';
import { hashToken } from '../utils/crypto';
import { sendEmailVerification, sendPasswordResetEmail } from '../utils/mailer';
import { AuthenticatedRequest } from '../middleware/auth.middleware';
import { env } from '../config/env';

// Fixed valid cost 10 bcrypt dummy hash string generated using bcrypt with cost factor 10 to equalize response timing when user is not found
const DUMMY_BCRYPT_HASH = bcrypt.hashSync('dummy_password_for_timing_equalization', 10);

export async function register(req: Request, res: Response) {
  try {
    const { fullName, email, password, universityName, department, role } = req.body;

    if (!email || !password || !fullName) {
      return res.status(400).json({ success: false, message: 'Full name, email, and password are required.' });
    }

    if (password.length < 6) {
      return res.status(400).json({ success: false, message: 'Password must be at least 6 characters.' });
    }

    const cleanEmail = email.trim().toLowerCase();
    const existing = await prisma.user.findUnique({ where: { email: cleanEmail } });
    if (existing) {
      return res.status(409).json({ success: false, message: 'An account with this email already exists. Please sign in.' });
    }

    // Resolve or create university (default isVerified = false for new unverified colleges)
    let uniId: string | null = null;
    if (universityName && universityName.trim().length > 0) {
      const uni = await prisma.university.findFirst({
        where: { name: { equals: universityName.trim(), mode: 'insensitive' } }
      });
      if (uni) {
        uniId = uni.id;
      } else {
        const newUni = await prisma.university.create({
          data: { name: universityName.trim(), isVerified: false }
        });
        uniId = newUni.id;
      }
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const user = await prisma.user.create({
      data: {
        fullName: fullName.trim(),
        email: cleanEmail,
        passwordHash,
        universityId: uniId,
        department: department ? department.trim() : null,
        role: role === 'EVENT_ORGANIZER' ? 'EVENT_ORGANIZER' : 'STUDENT'
      },
      include: { university: true }
    });

    const tokenPayload = {
      userId: user.id,
      email: user.email,
      role: user.role,
      universityId: user.universityId
    };

    const accessToken = generateAccessToken(tokenPayload);
    const refreshToken = generateRefreshToken(tokenPayload);
    const refreshTokenHash = hashToken(refreshToken);

    await prisma.refreshToken.create({
      data: {
        tokenHash: refreshTokenHash,
        userId: user.id,
        expiresAt: new Date(Date.now() + 7 * 86400000)
      }
    });

    // Send email verification
    const verificationToken = jwt.sign({ userId: user.id, type: 'VERIFY_EMAIL' }, env.JWT_ACCESS_SECRET, { expiresIn: '24h' });
    await sendEmailVerification(user.email, verificationToken);

    return res.status(201).json({
      success: true,
      message: 'Account created successfully. Verification email dispatched.',
      data: {
        user: {
          id: user.id,
          fullName: user.fullName,
          email: user.email,
          universityName: user.university?.name || '',
          department: user.department || '',
          role: user.role,
          isEmailVerified: user.isEmailVerified
        },
        accessToken,
        refreshToken
      }
    });
  } catch (error: any) {
    console.error('Register error:', error);
    return res.status(500).json({ success: false, message: error.message || 'Server error during registration.' });
  }
}

export async function login(req: Request, res: Response) {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({ success: false, message: 'Email and password are required.' });
    }

    const cleanEmail = email.trim().toLowerCase();
    const user = await prisma.user.findUnique({
      where: { email: cleanEmail },
      include: { university: true }
    });

    if (!user) {
      // Execute dummy bcrypt comparison to equalize response timing and eliminate side-channel enumeration
      await bcrypt.compare(password, DUMMY_BCRYPT_HASH);
      return res.status(401).json({ success: false, message: 'Invalid email or password' });
    }

    const isMatch = await bcrypt.compare(password, user.passwordHash);
    if (!isMatch) {
      return res.status(401).json({ success: false, message: 'Invalid email or password' });
    }

    const tokenPayload = {
      userId: user.id,
      email: user.email,
      role: user.role,
      universityId: user.universityId
    };

    const accessToken = generateAccessToken(tokenPayload);
    const refreshToken = generateRefreshToken(tokenPayload);
    const refreshTokenHash = hashToken(refreshToken);

    await prisma.refreshToken.create({
      data: {
        tokenHash: refreshTokenHash,
        userId: user.id,
        expiresAt: new Date(Date.now() + 7 * 86400000)
      }
    });

    return res.status(200).json({
      success: true,
      message: 'Login successful.',
      data: {
        user: {
          id: user.id,
          fullName: user.fullName,
          email: user.email,
          universityName: user.university?.name || '',
          department: user.department || '',
          role: user.role,
          isEmailVerified: user.isEmailVerified
        },
        accessToken,
        refreshToken
      }
    });
  } catch (error: any) {
    console.error('Login error:', error);
    return res.status(500).json({ success: false, message: error.message || 'Server error during login.' });
  }
}

export async function refreshToken(req: Request, res: Response) {
  try {
    const { refreshToken: token } = req.body;
    if (!token) {
      return res.status(400).json({ success: false, message: 'Refresh token required.' });
    }

    let payload;
    try {
      payload = verifyRefreshToken(token);
    } catch (err) {
      return res.status(401).json({ success: false, message: 'Invalid or expired refresh token.' });
    }

    const incomingHash = hashToken(token);
    const storedToken = await prisma.refreshToken.findUnique({ where: { tokenHash: incomingHash } });

    // REUSE DETECTION: Token is valid JWT signature, but NOT found in DB -> Old/Revoked token reuse attempt!
    if (!storedToken) {
      console.warn(`⚠️ REUSE DETECTED! Revoking all sessions for user ${payload.userId}`);
      await prisma.refreshToken.deleteMany({ where: { userId: payload.userId } });
      return res.status(401).json({
        success: false,
        message: 'Security Alert: Refresh token reuse detected. All sessions revoked for security. Please sign in again.'
      });
    }

    if (storedToken.expiresAt < new Date()) {
      await prisma.refreshToken.delete({ where: { id: storedToken.id } });
      return res.status(401).json({ success: false, message: 'Expired refresh token. Please sign in again.' });
    }

    // Single-use token rotation: Delete old token from DB
    await prisma.refreshToken.delete({ where: { id: storedToken.id } });

    // Issue new pair
    const tokenPayload = {
      userId: payload.userId,
      email: payload.email,
      role: payload.role,
      universityId: payload.universityId
    };

    const newAccessToken = generateAccessToken(tokenPayload);
    const newRefreshToken = generateRefreshToken(tokenPayload);
    const newRefreshTokenHash = hashToken(newRefreshToken);

    await prisma.refreshToken.create({
      data: {
        tokenHash: newRefreshTokenHash,
        userId: payload.userId,
        expiresAt: new Date(Date.now() + 7 * 86400000)
      }
    });

    return res.status(200).json({
      success: true,
      data: {
        accessToken: newAccessToken,
        refreshToken: newRefreshToken
      }
    });
  } catch (error) {
    return res.status(401).json({ success: false, message: 'Invalid refresh token.' });
  }
}

export async function forgotPassword(req: Request, res: Response) {
  try {
    const { email } = req.body;
    if (!email) {
      return res.status(400).json({ success: false, message: 'Email is required.' });
    }

    const cleanEmail = email.trim().toLowerCase();
    const user = await prisma.user.findUnique({ where: { email: cleanEmail } });
    if (!user) {
      // Do not leak whether user exists
      return res.status(200).json({ success: true, message: 'If an account exists, a password reset link has been sent.' });
    }

    const resetToken = jwt.sign(
      { userId: user.id, email: user.email, type: 'PASSWORD_RESET' },
      env.JWT_ACCESS_SECRET,
      { expiresIn: '15m' }
    );

    await sendPasswordResetEmail(user.email, resetToken);
    return res.status(200).json({ success: true, message: 'Password reset link sent to your email.' });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error processing request.' });
  }
}

export async function resetPassword(req: Request, res: Response) {
  try {
    const { token, newPassword } = req.body;
    if (!token || !newPassword) {
      return res.status(400).json({ success: false, message: 'Reset token and new password are required.' });
    }

    if (newPassword.length < 6) {
      return res.status(400).json({ success: false, message: 'New password must be at least 6 characters.' });
    }

    let payload: any;
    try {
      payload = jwt.verify(token, env.JWT_ACCESS_SECRET);
      if (payload.type !== 'PASSWORD_RESET') {
        return res.status(400).json({ success: false, message: 'Invalid password reset token.' });
      }
    } catch (err) {
      return res.status(400).json({ success: false, message: 'Expired or invalid password reset token.' });
    }

    const newPasswordHash = await bcrypt.hash(newPassword, 10);
    await prisma.user.update({
      where: { id: payload.userId },
      data: { passwordHash: newPasswordHash }
    });

    // Invalidate all active refresh sessions for security
    await prisma.refreshToken.deleteMany({ where: { userId: payload.userId } });

    return res.status(200).json({ success: true, message: 'Password reset successful. All active sessions invalidated. Please sign in with your new password.' });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error resetting password.' });
  }
}

export async function verifyEmail(req: Request, res: Response) {
  try {
    const token = req.query.token as string || req.body.token;
    if (!token) {
      return res.status(400).json({ success: false, message: 'Verification token required.' });
    }

    let payload: any;
    try {
      payload = jwt.verify(token, env.JWT_ACCESS_SECRET);
      if (payload.type !== 'VERIFY_EMAIL') {
        return res.status(400).json({ success: false, message: 'Invalid verification token.' });
      }
    } catch (err) {
      return res.status(400).json({ success: false, message: 'Expired or invalid verification token.' });
    }

    await prisma.user.update({
      where: { id: payload.userId },
      data: { isEmailVerified: true }
    });

    return res.status(200).json({ success: true, message: 'Email address verified successfully!' });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Email verification failed.' });
  }
}

export async function logout(req: AuthenticatedRequest, res: Response) {
  try {
    const { refreshToken: token } = req.body;
    if (token) {
      const incomingHash = hashToken(token);
      await prisma.refreshToken.deleteMany({ where: { tokenHash: incomingHash } });
    }
    return res.status(200).json({ success: true, message: 'Logged out successfully.' });
  } catch (error) {
    return res.status(200).json({ success: true, message: 'Logged out.' });
  }
}
