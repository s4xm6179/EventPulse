import { Router } from 'express';
import {
  getUniversityRequests,
  approveUniversityRequest,
  updateUserRole
} from '../controllers/admin.controller';
import { authenticateToken, requireRole } from '../middleware/auth.middleware';

const router = Router();

router.get('/university-requests', authenticateToken, requireRole('SUPER_ADMIN', 'UNIVERSITY_ADMIN'), getUniversityRequests);
router.post('/university-requests/:id/approve', authenticateToken, requireRole('SUPER_ADMIN', 'UNIVERSITY_ADMIN'), approveUniversityRequest);
router.put('/users/:userId/role', authenticateToken, requireRole('SUPER_ADMIN'), updateUserRole);

export default router;
