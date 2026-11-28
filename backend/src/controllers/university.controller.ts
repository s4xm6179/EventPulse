import { Request, Response } from 'express';
import { prisma } from '../utils/prisma';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function getUniversities(req: Request, res: Response) {
  try {
    const query = req.query.q as string || '';
    const universities = await prisma.university.findMany({
      where: {
        isVerified: true,
        name: query ? { contains: query, mode: 'insensitive' } : undefined
      },
      orderBy: { name: 'asc' }
    });

    return res.status(200).json({
      success: true,
      data: universities
    });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error retrieving universities.' });
  }
}

export async function requestUniversityAddition(req: AuthenticatedRequest, res: Response) {
  try {
    const { universityName, domain } = req.body;
    const userId = req.user?.userId;

    if (!universityName || !userId) {
      return res.status(400).json({ success: false, message: 'University name is required.' });
    }

    const request = await prisma.universityRequest.create({
      data: {
        requestedBy: userId,
        universityName: universityName.trim(),
        domain: domain ? domain.trim() : null,
        status: 'PENDING'
      }
    });

    return res.status(201).json({
      success: true,
      message: 'University addition request submitted for admin review.',
      data: request
    });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error submitting request.' });
  }
}
