import { Router } from 'express';
import { getEvents, getEventById, createEvent, updateEvent, deleteEvent, approveEvent } from '../controllers/event.controller';
import { authenticateToken, requireRole } from '../middleware/auth.middleware';

const router = Router();

router.get('/', authenticateToken, getEvents);
router.get('/:id', authenticateToken, getEventById);
router.post('/', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), createEvent);
router.put('/:id', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), updateEvent);
router.delete('/:id', authenticateToken, requireRole('EVENT_ORGANIZER', 'UNIVERSITY_ADMIN', 'SUPER_ADMIN'), deleteEvent);
router.post('/:id/approve', authenticateToken, requireRole('UNIVERSITY_ADMIN', 'SUPER_ADMIN'), approveEvent);

export default router;
