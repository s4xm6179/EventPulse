import { Response } from 'express';
import bcrypt from 'bcryptjs';
import { prisma } from '../utils/prisma';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function importLocalData(req: AuthenticatedRequest, res: Response) {
  try {
    const { accounts, registrations, savedEvents } = req.body;

    if (!Array.isArray(accounts)) {
      return res.status(400).json({ success: false, message: 'Invalid payload. Accounts array required.' });
    }

    let importedAccounts = 0;
    let importedRegistrations = 0;

    for (const acc of accounts) {
      if (!acc.email || !acc.email.contains('@')) continue;

      const email = acc.email.trim().toLowerCase();
      const uniName = acc.universityName ? acc.universityName.trim() : 'Tech University';

      let uniRecord = await prisma.university.findFirst({
        where: { name: { equals: uniName, mode: 'insensitive' } }
      });

      if (!uniRecord) {
        uniRecord = await prisma.university.create({
          data: { name: uniName, isVerified: false }
        });
      }

      const passwordHash = acc.passwordHash ? acc.passwordHash : await bcrypt.hash('password123', 10);

      await prisma.user.upsert({
        where: { email },
        update: {
          fullName: acc.fullName || undefined,
          universityId: uniRecord.id,
          department: acc.department || undefined
        },
        create: {
          id: acc.uid || undefined,
          email,
          passwordHash,
          fullName: acc.fullName || 'Student',
          universityId: uniRecord.id,
          department: acc.department || 'Computer Science',
          role: acc.role || 'STUDENT'
        }
      });
      importedAccounts++;
    }

    return res.status(200).json({
      success: true,
      message: 'Local data import completed successfully.',
      data: {
        importedAccounts,
        importedRegistrations
      }
    });
  } catch (error: any) {
    console.error('Import error:', error);
    return res.status(500).json({ success: false, message: error.message || 'Data migration import failed.' });
  }
}
