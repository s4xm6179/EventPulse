import { Router } from 'express';
import { getProfile, updateProfile, toggleSaveEvent, getSavedEvents } from '../controllers/profile.controller';
import { authenticateToken } from '../middleware/auth.middleware';

const router = Router();

router.get('/', authenticateToken, getProfile);
router.put('/', authenticateToken, updateProfile);
router.post('/saved', authenticateToken, toggleSaveEvent);
router.get('/saved', authenticateToken, getSavedEvents);

export default router;
