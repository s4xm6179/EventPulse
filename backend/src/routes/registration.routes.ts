import { Router } from 'express';
import {
  registerForEvent,
  getMyRegistrations,
  cancelRegistration,
  getEventAttendees,
  checkInAttendee,
  registerForEventFirestore,
  checkInAttendeeFirestore,
  cancelRegistrationFirestore
} from '../controllers/registration.controller';
import { authenticateToken, requireRole, verifyFirebaseIdToken } from '../middleware/auth.middleware';

const router = Router();

// Firebase ID Token Protected Endpoints
router.post('/events/:eventId/register', verifyFirebaseIdToken, registerForEventFirestore);
router.post('/events/:eventId/check-in', verifyFirebaseIdToken, checkInAttendeeFirestore);
router.post('/events/:eventId/cancel', verifyFirebaseIdToken, cancelRegistrationFirestore);

// Existing JWT Token Endpoints
router.post('/', authenticateToken, registerForEvent);
router.get('/my', authenticateToken, getMyRegistrations);
router.post('/cancel', authenticateToken, cancelRegistration);
router.get('/event/:eventId', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), getEventAttendees);
router.post('/check-in', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), checkInAttendee);

export default router;
