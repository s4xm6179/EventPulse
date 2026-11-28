import { Router } from 'express';
import { importLocalData } from '../controllers/migration.controller';
import { authenticateToken, requireRole } from '../middleware/auth.middleware';

const router = Router();

router.post('/import-local-data', authenticateToken, requireRole('SUPER_ADMIN', 'UNIVERSITY_ADMIN'), importLocalData);

export default router;
