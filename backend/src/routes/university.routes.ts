import { Router } from 'express';
import { getUniversities, requestUniversityAddition } from '../controllers/university.controller';
import { authenticateToken } from '../middleware/auth.middleware';

const router = Router();

router.get('/', getUniversities);
router.post('/request', authenticateToken, requestUniversityAddition);

export default router;
