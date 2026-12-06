import { Response } from 'express';
import { prisma } from '../utils/prisma';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function getProfile(req: AuthenticatedRequest, res: Response) {
  try {
    const userId = req.user?.userId;
    const user = await prisma.user.findUnique({
      where: { id: userId },
      include: { university: true }
    });

    if (!user) {
      return res.status(404).json({ success: false, message: 'User profile not found.' });
    }

    return res.status(200).json({
      success: true,
      data: {
        id: user.id,
        fullName: user.fullName,
        email: user.email,
        universityId: user.universityId,
        universityName: user.university?.name || '',
        department: user.department || '',
        role: user.role,
        avatarUrl: user.avatarUrl
      }
    });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching profile.' });
  }
}

export async function updateProfile(req: AuthenticatedRequest, res: Response) {
  try {
    const userId = req.user?.userId;
    const { fullName, universityName, department } = req.body;

    let uniId: string | undefined = undefined;
    if (universityName) {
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

    const updated = await prisma.user.update({
      where: { id: userId },
      data: {
        fullName: fullName ? fullName.trim() : undefined,
        universityId: uniId,
        department: department ? department.trim() : undefined
      },
      include: { university: true }
    });

    return res.status(200).json({
      success: true,
      message: 'Profile updated successfully.',
      data: {
        id: updated.id,
        fullName: updated.fullName,
        email: updated.email,
        universityId: updated.universityId,
        universityName: updated.university?.name || '',
        department: updated.department || '',
        role: updated.role
      }
    });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error updating profile.' });
  }
}

export async function toggleSaveEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const userId = req.user?.userId!;
    const { eventId } = req.body;

    const existing = await prisma.savedEvent.findUnique({
      where: { userId_eventId: { userId, eventId } }
    });

    if (existing) {
      await prisma.savedEvent.delete({
        where: { userId_eventId: { userId, eventId } }
      });
      return res.status(200).json({ success: true, data: { isSaved: false }, message: 'Event removed from saved list.' });
    } else {
      await prisma.savedEvent.create({
        data: { userId, eventId }
      });
      return res.status(200).json({ success: true, data: { isSaved: true }, message: 'Event saved!' });
    }
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error toggling saved event.' });
  }
}

export async function getSavedEvents(req: AuthenticatedRequest, res: Response) {
  try {
    const userId = req.user?.userId;
    const saved = await prisma.savedEvent.findMany({
      where: { userId },
      select: { eventId: true }
    });

    const eventIds = saved.map((s) => s.eventId);
    return res.status(200).json({ success: true, data: eventIds });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching saved events.' });
  }
}
