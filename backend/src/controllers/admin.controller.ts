import { Response } from 'express';
import { prisma } from '../utils/prisma';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function getUniversityRequests(req: AuthenticatedRequest, res: Response) {
  try {
    const requests = await prisma.universityRequest.findMany({
      include: { user: { select: { fullName: true, email: true } } },
      orderBy: { createdAt: 'desc' }
    });
    return res.status(200).json({ success: true, data: requests });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching requests.' });
  }
}

export async function approveUniversityRequest(req: AuthenticatedRequest, res: Response) {
  try {
    const { id } = req.params;
    const reqRecord = await prisma.universityRequest.findUnique({ where: { id } });

    if (!reqRecord) {
      return res.status(404).json({ success: false, message: 'Request not found.' });
    }

    await prisma.universityRequest.update({
      where: { id },
      data: { status: 'APPROVED' }
    });

    const uni = await prisma.university.upsert({
      where: { name: reqRecord.universityName },
      update: { isVerified: true },
      create: {
        name: reqRecord.universityName,
        domain: reqRecord.domain,
        isVerified: true
      }
    });

    return res.status(200).json({ success: true, message: `University '${uni.name}' approved and verified!`, data: uni });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error approving request.' });
  }
}

export async function updateUserRole(req: AuthenticatedRequest, res: Response) {
  try {
    const { userId } = req.params;
    const { role } = req.body;

    const updated = await prisma.user.update({
      where: { id: userId },
      data: { role: role as any }
    });

    return res.status(200).json({ success: true, message: 'User role updated.', data: updated });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error updating user role.' });
  }
}
