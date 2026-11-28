import { Response } from 'express';
import { prisma } from '../utils/prisma';
import { generateSecureTicketCode } from '../utils/crypto';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function registerForEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.body;
    const userId = req.user?.userId;

    if (!eventId || !userId) {
      return res.status(400).json({ success: false, message: 'Event ID is required.' });
    }

    // Execute in a PostgreSQL Transaction with Row-Level Conditional Update (Requirement 2)
    const result = await prisma.$transaction(async (tx) => {
      const event = await tx.event.findUnique({ where: { id: eventId } });
      if (!event) {
        throw new Error('Event not found.');
      }

      if (event.status !== 'PUBLISHED') {
        throw new Error('Registration is not open for this event.');
      }

      if (event.registrationDeadline && new Date() > event.registrationDeadline) {
        throw new Error('Registration deadline has passed for this event.');
      }

      // Check existing registration
      const existing = await tx.eventRegistration.findUnique({
        where: { eventId_userId: { eventId, userId } }
      });

      if (existing && existing.status === 'CONFIRMED') {
        throw new Error('You are already registered for this event.');
      }

      // Atomic conditional update in PostgreSQL to guarantee capacity concurrency safety
      const updatedCount = await tx.$executeRaw`
        UPDATE events
        SET "registrationCount" = "registrationCount" + 1
        WHERE id = ${eventId}
        AND ("capacity" IS NULL OR "registrationCount" < "capacity")
        AND status = 'PUBLISHED'
      `;

      if (updatedCount === 0) {
        throw new Error('Registration is full for this event.');
      }

      const ticketCode = generateSecureTicketCode(event.category);

      const registration = await tx.eventRegistration.upsert({
        where: { eventId_userId: { eventId, userId } },
        update: {
          status: 'CONFIRMED',
          ticketCode,
          checkedIn: false,
          checkedInAt: null,
          registeredAt: new Date()
        },
        create: {
          eventId,
          userId,
          ticketCode,
          status: 'CONFIRMED'
        }
      });

      return registration;
    });

    return res.status(201).json({
      success: true,
      message: 'Registration confirmed!',
      data: result
    });
  } catch (error: any) {
    return res.status(400).json({ success: false, message: error.message || 'Registration failed.' });
  }
}

export async function getMyRegistrations(req: AuthenticatedRequest, res: Response) {
  try {
    const userId = req.user?.userId;
    const registrations = await prisma.eventRegistration.findMany({
      where: { userId },
      include: {
        event: {
          include: { university: true }
        }
      },
      orderBy: { registeredAt: 'desc' }
    });

    return res.status(200).json({ success: true, data: registrations });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching registrations.' });
  }
}

export async function cancelRegistration(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.body;
    const userId = req.user?.userId;

    await prisma.$transaction(async (tx) => {
      const reg = await tx.eventRegistration.findUnique({
        where: { eventId_userId: { eventId, userId: userId! } }
      });

      if (!reg || reg.status === 'CANCELLED') {
        throw new Error('No active registration found to cancel.');
      }

      await tx.eventRegistration.update({
        where: { id: reg.id },
        data: { status: 'CANCELLED' }
      });

      await tx.$executeRaw`
        UPDATE events
        SET "registrationCount" = GREATEST("registrationCount" - 1, 0)
        WHERE id = ${eventId}
      `;
    });

    return res.status(200).json({ success: true, message: 'Registration cancelled successfully.' });
  } catch (error: any) {
    return res.status(400).json({ success: false, message: error.message || 'Failed to cancel registration.' });
  }
}

export async function getEventAttendees(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.params;
    const event = await prisma.event.findUnique({ where: { id: eventId } });

    if (!event) {
      return res.status(404).json({ success: false, message: 'Event not found.' });
    }

    // Verify Organizer Ownership or Super Admin role
    if (event.organizerId !== req.user?.userId && req.user?.role !== 'SUPER_ADMIN' && req.user?.role !== 'UNIVERSITY_ADMIN') {
      return res.status(403).json({ success: false, message: 'Forbidden. You do not have permission to view attendee lists for this event.' });
    }

    const attendees = await prisma.eventRegistration.findMany({
      where: { eventId, status: 'CONFIRMED' },
      include: {
        user: { select: { id: true, fullName: true, email: true, department: true } }
      },
      orderBy: { registeredAt: 'desc' }
    });

    return res.status(200).json({ success: true, data: attendees });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Error fetching attendees.' });
  }
}

export async function checkInAttendee(req: AuthenticatedRequest, res: Response) {
  try {
    const { ticketCode } = req.body;
    const reg = await prisma.eventRegistration.findUnique({
      where: { ticketCode },
      include: { event: true }
    });

    if (!reg) {
      return res.status(404).json({ success: false, message: 'Ticket code not found.' });
    }

    // Verify Organizer Ownership
    if (reg.event.organizerId !== req.user?.userId && req.user?.role !== 'SUPER_ADMIN' && req.user?.role !== 'UNIVERSITY_ADMIN') {
      return res.status(403).json({ success: false, message: 'Forbidden. You do not have permission to perform check-in for this event.' });
    }

    if (reg.checkedIn) {
      return res.status(400).json({ success: false, message: `Ticket already checked in at ${reg.checkedInAt}` });
    }

    const updated = await prisma.eventRegistration.update({
      where: { id: reg.id },
      data: { checkedIn: true, checkedInAt: new Date() }
    });

    return res.status(200).json({ success: true, message: 'Check-in successful!', data: updated });
  } catch (error: any) {
    return res.status(500).json({ success: false, message: error.message || 'Check-in failed.' });
  }
}
