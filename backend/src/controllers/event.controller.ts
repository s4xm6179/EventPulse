import { Response } from 'express';
import { prisma } from '../utils/prisma';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function getEvents(req: AuthenticatedRequest, res: Response) {
  try {
    const { category, query, isFeatured, universityName } = req.query;
    const userUniId = req.user?.universityId;

    let uniFilterId = userUniId;
    if (universityName) {
      const uniRecord = await prisma.university.findFirst({
        where: { name: { equals: (universityName as string).trim(), mode: 'insensitive' } }
      });
      if (uniRecord) uniFilterId = uniRecord.id;
    }

    const whereCondition: any = {
      status: 'PUBLISHED',
      AND: []
    };

    if (uniFilterId) {
      whereCondition.AND.push({
        OR: [
          { visibility: 'PUBLIC' },
          { visibility: 'COLLEGE_ONLY', universityId: uniFilterId },
          {
            visibility: 'INTER_UNIVERSITY',
            participatingUnis: { some: { universityId: uniFilterId } }
          }
        ]
      });
    } else {
      whereCondition.AND.push({ visibility: 'PUBLIC' });
    }

    if (category && category !== 'ALL') {
      whereCondition.AND.push({ category: category as any });
    }

    if (isFeatured === 'true') {
      whereCondition.AND.push({ isFeatured: true });
    }

    if (query) {
      const q = (query as string).trim();
      whereCondition.AND.push({
        OR: [
          { title: { contains: q, mode: 'insensitive' } },
          { venue: { contains: q, mode: 'insensitive' } },
          { description: { contains: q, mode: 'insensitive' } }
        ]
      });
    }

    const events = await prisma.event.findMany({
      where: whereCondition,
      include: {
        organizer: { select: { id: true, fullName: true, avatarUrl: true } },
        university: { select: { id: true, name: true } }
      },
      orderBy: { startTime: 'asc' }
    });

    return res.status(200).json({
      success: true,
      data: events
    });
  } catch (error: any) {
    console.error('getEvents error:', error);
    return res.status(500).json({ success: false, message: error.message || 'Error fetching events.' });
  }
}

export async function getEventById(req: AuthenticatedRequest, res: Response) {
  try {
    const { id } = req.params;
    const userUniId = req.user?.universityId;

    const event = await prisma.event.findUnique({
      where: { id },
      include: {
        organizer: { select: { id: true, fullName: true, avatarUrl: true } },
        university: { select: { id: true, name: true } },
        participatingUnis: { select: { universityId: true } }
      }
    });

    if (!event) {
      return res.status(404).json({ success: false, message: 'Event not found.' });
    }

    // Server-Side Event Access Control Check
    if (event.visibility === 'COLLEGE_ONLY' && event.universityId !== userUniId && req.user?.role !== 'SUPER_ADMIN') {
      return res.status(403).json({ success: false, message: 'Forbidden. This event is restricted to students of its host university.' });
    }

    if (event.visibility === 'INTER_UNIVERSITY') {
      const isParticipating = event.participatingUnis.some((p) => p.universityId === userUniId);
      if (!isParticipating && event.universityId !== userUniId && req.user?.role !== 'SUPER_ADMIN') {
        return res.status(403).json({ success: false, message: 'Forbidden. Your university is not participating in this inter-university event.' });
      }
    }

    return res.status(200).json({ success: true, data: event });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching event details.' });
  }
}

export async function createEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const {
      title,
      description,
      posterUrl,
      category,
      venue,
      startTime,
      endTime,
      capacity,
      price,
      visibility,
      requirements,
      rules
    } = req.body;

    const organizerId = req.user?.userId;
    let universityId = req.user?.universityId;

    if (!organizerId) {
      return res.status(401).json({ success: false, message: 'Unauthorized.' });
    }

    if (!universityId) {
      const defaultUni = await prisma.university.findFirst();
      universityId = defaultUni?.id || null;
    }

    if (!title || !venue || !startTime || !endTime) {
      return res.status(400).json({ success: false, message: 'Title, venue, startTime, and endTime are required.' });
    }

    const initialStatus = (req.user?.role === 'SUPER_ADMIN' || req.user?.role === 'UNIVERSITY_ADMIN')
      ? 'PUBLISHED'
      : 'PENDING_APPROVAL';

    const event = await prisma.event.create({
      data: {
        title: title.trim(),
        description: description ? description.trim() : '',
        posterUrl: posterUrl || 'https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000',
        category: category || 'OTHER',
        organizerId,
        universityId: universityId!,
        venue: venue.trim(),
        startTime: new Date(startTime),
        endTime: new Date(endTime),
        capacity: capacity ? parseInt(capacity, 10) : null,
        price: price ? parseFloat(price) : 0.0,
        visibility: visibility || 'COLLEGE_ONLY',
        status: initialStatus as any,
        isFeatured: true,
        requirements: requirements || [],
        rules: rules || ''
      },
      include: {
        organizer: { select: { id: true, fullName: true } },
        university: { select: { id: true, name: true } }
      }
    });

    return res.status(201).json({
      success: true,
      message: 'Event submitted successfully.',
      data: event
    });
  } catch (error: any) {
    console.error('createEvent error:', error);
    return res.status(500).json({ success: false, message: error.message || 'Error creating event.' });
  }
}

export async function updateEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const { id } = req.params;
    const event = await prisma.event.findUnique({ where: { id } });

    if (!event) {
      return res.status(404).json({ success: false, message: 'Event not found.' });
    }

    const isSuperAdmin = req.user?.role === 'SUPER_ADMIN';
    const isUniAdminForSameUni = req.user?.role === 'UNIVERSITY_ADMIN' && req.user?.universityId === event.universityId;
    const isOrganizerOwner = req.user?.role === 'EVENT_ORGANIZER' && event.organizerId === req.user?.userId;

    if (!isSuperAdmin && !isUniAdminForSameUni && !isOrganizerOwner) {
      return res.status(403).json({ success: false, message: 'Forbidden. You do not have permission to edit this event.' });
    }

    const updated = await prisma.event.update({
      where: { id },
      data: {
        ...req.body,
        updatedAt: new Date()
      }
    });

    return res.status(200).json({ success: true, message: 'Event updated successfully.', data: updated });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error updating event.' });
  }
}

export async function deleteEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const { id } = req.params;
    const event = await prisma.event.findUnique({ where: { id } });

    if (!event) {
      return res.status(404).json({ success: false, message: 'Event not found.' });
    }

    const isSuperAdmin = req.user?.role === 'SUPER_ADMIN';
    const isUniAdminForSameUni = req.user?.role === 'UNIVERSITY_ADMIN' && req.user?.universityId === event.universityId;
    const isOrganizerOwner = req.user?.role === 'EVENT_ORGANIZER' && event.organizerId === req.user?.userId;

    if (!isSuperAdmin && !isUniAdminForSameUni && !isOrganizerOwner) {
      return res.status(403).json({ success: false, message: 'Forbidden. You do not have permission to delete this event.' });
    }

    await prisma.event.delete({ where: { id } });
    return res.status(200).json({ success: true, message: 'Event deleted successfully.' });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error deleting event.' });
  }
}

export async function approveEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const { id } = req.params;
    const event = await prisma.event.findUnique({ where: { id } });

    if (!event) {
      return res.status(404).json({ success: false, message: 'Event not found.' });
    }

    const isSuperAdmin = req.user?.role === 'SUPER_ADMIN';
    const isUniAdminForSameUni = req.user?.role === 'UNIVERSITY_ADMIN' && req.user?.universityId === event.universityId;

    if (!isSuperAdmin && !isUniAdminForSameUni) {
      return res.status(403).json({ success: false, message: 'Forbidden. You can only approve events for your assigned university.' });
    }

    const updated = await prisma.event.update({
      where: { id },
      data: { status: 'PUBLISHED' }
    });

    return res.status(200).json({ success: true, message: 'Event approved and published.', data: updated });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error approving event.' });
  }
}
