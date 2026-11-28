import nodemailer from 'nodemailer';

const transporter = nodemailer.createTransport({
  host: process.env.SMTP_HOST || 'smtp.example.com',
  port: parseInt(process.env.SMTP_PORT || '587', 10),
  secure: process.env.SMTP_SECURE === 'true',
  auth: process.env.SMTP_USER ? {
    user: process.env.SMTP_USER,
    pass: process.env.SMTP_PASS || ''
  } : undefined
});

export async function sendEmailVerification(email: string, token: string): Promise<boolean> {
  const verifyUrl = `${process.env.APP_URL || 'http://localhost:5000'}/api/v1/auth/verify-email?token=${token}`;
  const html = `
    <h2>Welcome to Event Pulse!</h2>
    <p>Please click the link below to verify your university student email account:</p>
    <a href="${verifyUrl}" style="padding:10px 20px; background:#6D4AFF; color:#ffffff; text-decoration:none; border-radius:8px;">Verify Email Account</a>
    <p>This token expires in 24 hours.</p>
  `;

  try {
    if (process.env.NODE_ENV === 'test' || !process.env.SMTP_HOST) {
      console.log(`[SMTP TEST MAIL] Email verification link for ${email}: ${verifyUrl}`);
      return true;
    }

    await transporter.sendMail({
      from: process.env.SMTP_FROM || '"Event Pulse" <no-reply@eventpulse.app>',
      to: email,
      subject: 'Verify Your Event Pulse Email Account',
      html
    });
    return true;
  } catch (error) {
    console.error('Failed to send verification email:', error);
    return false;
  }
}

export async function sendPasswordResetEmail(email: string, token: string): Promise<boolean> {
  const resetUrl = `${process.env.APP_URL || 'http://localhost:5000'}/api/v1/auth/reset-password?token=${token}`;
  const html = `
    <h2>Password Reset Request</h2>
    <p>You requested to reset your Event Pulse account password. Click below to reset:</p>
    <a href="${resetUrl}" style="padding:10px 20px; background:#6D4AFF; color:#ffffff; text-decoration:none; border-radius:8px;">Reset Password</a>
    <p>This single-use link expires in 15 minutes. If you did not request this, please ignore this email.</p>
  `;

  try {
    if (process.env.NODE_ENV === 'test' || !process.env.SMTP_HOST) {
      console.log(`[SMTP TEST MAIL] Password reset link for ${email}: ${resetUrl}`);
      return true;
    }

    await transporter.sendMail({
      from: process.env.SMTP_FROM || '"Event Pulse" <no-reply@eventpulse.app>',
      to: email,
      subject: 'Reset Your Event Pulse Password',
      html
    });
    return true;
  } catch (error) {
    console.error('Failed to send password reset email:', error);
    return false;
  }
}
