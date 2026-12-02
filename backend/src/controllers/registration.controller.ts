import { Response } from 'express';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';
import * as crypto from 'crypto';
import { prisma } from '../utils/prisma';
import { generateSecureTicketCode } from '../utils/crypto';
import { AuthenticatedRequest } from '../middleware/auth.middleware';

export async function registerForEventFirestore(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.params;
    const { formResponses } = req.body;
    const userId = req.user?.userId;

    if (!eventId || !userId) {
      return res.status(400).json({ success: false, message: 'Event ID and authenticated user required.' });
    }

    const db = getFirestore();
    const registrationDocId = `${eventId}_${userId}`;

    const result = await db.runTransaction(async (transaction: any) => {
      const eventRef = db.collection('events').doc(eventId);
      const regRef = db.collection('registrations').doc(registrationDocId);

      const eventDoc = await transaction.get(eventRef);
      if (!eventDoc.exists) {
        throw new Error('Event not found.');
      }

      const eventData = eventDoc.data()!;
      if (eventData.status !== 'PUBLISHED') {
        throw new Error('Event is not open for registration.');
      }

      if (eventData.registrationDeadline && Date.now() > eventData.registrationDeadline) {
        throw new Error('Registration deadline has passed.');
      }

      // Check capacity
      const capacity = eventData.capacity;
      const regCount = eventData.registrationCount || 0;
      if (capacity != null && regCount >= capacity) {
        throw new Error('Event capacity is full.');
      }

      // Check duplicate registration
      const existingRegDoc = await transaction.get(regRef);
      if (existingRegDoc.exists && existingRegDoc.data()?.status === 'CONFIRMED') {
        throw new Error('You are already registered for this event.');
      }

      // Validate required custom form fields
      if (Array.isArray(eventData.customFormFields)) {
        for (const field of eventData.customFormFields) {
          if (field.isRequired) {
            const resp = (formResponses || []).find((r: any) => r.fieldId === field.id);
            if (!resp || !resp.value || String(resp.value).trim().length === 0) {
              throw new Error(`Required question missing: '${field.title}'`);
            }
          }
        }
      }

      // Cryptographically secure random ticket code (128 bits of entropy)
      const ticketCode = `EP-TICKET-${crypto.randomBytes(16).toString('hex').toUpperCase()}`;

      const newRegistration = {
        registrationId: registrationDocId,
        eventId,
        userId,
        studentName: req.user?.email ? req.user.email.split('@')[0] : 'Student',
        studentEmail: req.user?.email || '',
        ticketCode,
        status: 'CONFIRMED',
        checkedIn: false,
        checkedInAt: null,
        formResponses: formResponses || [],
        registeredAt: FieldValue.serverTimestamp()
      };

      transaction.set(regRef, newRegistration);
      transaction.update(eventRef, {
        registrationCount: FieldValue.increment(1)
      });

      return {
        ...newRegistration,
        registeredAt: Date.now()
      };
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

export async function cancelRegistrationFirestore(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.params;
    const userId = req.user?.userId;

    if (!eventId || !userId) {
      return res.status(400).json({ success: false, message: 'Event ID and authenticated user required.' });
    }

    const db = getFirestore();
    const registrationDocId = `${eventId}_${userId}`;

    await db.runTransaction(async (transaction: any) => {
      const regRef = db.collection('registrations').doc(registrationDocId);
      const eventRef = db.collection('events').doc(eventId);

      const regDoc = await transaction.get(regRef);
      const eventDoc = await transaction.get(eventRef);

      if (!regDoc.exists || regDoc.data()?.userId !== userId) {
        throw new Error('Active registration not found.');
      }

      if (!eventDoc.exists) {
        throw new Error('Event not found.');
      }

      const regData = regDoc.data()!;
      if (regData.status === 'CANCELLED') {
        throw new Error('Registration is already cancelled.');
      }

      const eventData = eventDoc.data()!;
      const currentRegCount = eventData.registrationCount || 0;
      if (currentRegCount <= 0) {
        throw new Error('Registration count is already zero.');
      }

      transaction.update(regRef, {
        status: 'CANCELLED',
        updatedAt: FieldValue.serverTimestamp()
      });

      transaction.update(eventRef, {
        registrationCount: FieldValue.increment(-1)
      });
    });

    return res.status(200).json({
      success: true,
      message: 'Registration cancelled successfully.'
    });
  } catch (error: any) {
    return res.status(400).json({ success: false, message: error.message || 'Failed to cancel registration.' });
  }
}

export async function checkInAttendeeFirestore(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.params;
    const { ticketCode } = req.body;
    const organizerUid = req.user?.userId;

    if (!ticketCode || !eventId) {
      return res.status(400).json({ success: false, message: 'Event ID and ticket code are required.' });
    }

    const db = getFirestore();

    // Query ticket document reference
    const regQuery = await db.collection('registrations').where('ticketCode', '==', ticketCode).get();
    const regDocInitial = regQuery.docs[0];

    if (!regDocInitial || !regDocInitial.exists) {
      return res.status(404).json({ success: false, message: 'Ticket code not found.' });
    }

    const result = await db.runTransaction(async (transaction: any) => {
      // 1. Verify Organizer Role
      const userDoc = await transaction.get(db.collection('users').doc(organizerUid!));
      const userRole = userDoc.exists ? userDoc.data()?.role : 'STUDENT';

      if (userRole !== 'ORGANIZER' && userRole !== 'ADMIN') {
        throw new Error('Forbidden. Organizer permissions required for ticket check-in.');
      }

      // 2. Transactional Read of Registration Document for Concurrency Safety
      const regDoc = await transaction.get(regDocInitial.ref);
      if (!regDoc.exists) {
        throw new Error('Ticket code not found.');
      }

      const regData = regDoc.data()!;
      if (regData.eventId !== eventId) {
        throw new Error('Ticket belongs to a different event.');
      }

      if (regData.status === 'CANCELLED') {
        throw new Error('Ticket registration was cancelled.');
      }

      if (regData.checkedIn) {
        throw new Error('Ticket is already checked in.');
      }

      // 3. Transactional Read of Event Document to verify ownership
      const eventDoc = await transaction.get(db.collection('events').doc(eventId));
      if (!eventDoc.exists) {
        throw new Error('Event not found.');
      }

      const eventData = eventDoc.data()!;
      if (eventData.organizerId !== organizerUid && userRole !== 'ADMIN') {
        throw new Error('Forbidden. You are not authorized to check in tickets for this event.');
      }

      // 4. Verify Trusted Organizer Affiliation for Event College
      if (userRole !== 'ADMIN') {
        const affDoc = await transaction.get(db.collection('organizerAffiliations').doc(`${organizerUid}_${eventData.universityId}`));
        if (!affDoc.exists || affDoc.data()?.status !== 'APPROVED') {
          throw new Error('Forbidden. You do not have an approved organizer affiliation for this college.');
        }
      }

      // 5. Update check-in status atomically inside transaction
      transaction.update(regDoc.ref, {
        checkedIn: true,
        checkedInAt: FieldValue.serverTimestamp()
      });

      return {
        ...regData,
        checkedIn: true,
        checkedInAt: Date.now()
      };
    });

    return res.status(200).json({
      success: true,
      message: 'Check-in successful!',
      data: result
    });
  } catch (error: any) {
    return res.status(400).json({ success: false, message: error.message || 'Check-in failed.' });
  }
}

export async function registerForEvent(req: AuthenticatedRequest, res: Response) {
  try {
    const { eventId } = req.body;
    const userId = req.user?.userId;

    if (!eventId || !userId) {
      return res.status(400).json({ success: false, message: 'Event ID is required.' });
    }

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

      const existing = await tx.eventRegistration.findUnique({
        where: { eventId_userId: { eventId, userId } }
      });

      if (existing && existing.status === 'CONFIRMED') {
        throw new Error('You are already registered for this event.');
      }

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
