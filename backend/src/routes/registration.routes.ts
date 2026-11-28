import { Router } from 'express';
import {
  registerForEvent,
  getMyRegistrations,
  cancelRegistration,
  getEventAttendees,
  checkInAttendee
} from '../controllers/registration.controller';
import { authenticateToken, requireRole } from '../middleware/auth.middleware';

const router = Router();

router.post('/', authenticateToken, registerForEvent);
router.get('/my', authenticateToken, getMyRegistrations);
router.post('/cancel', authenticateToken, cancelRegistration);
router.get('/event/:eventId', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), getEventAttendees);
router.post('/check-in', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), checkInAttendee);

export default router;
