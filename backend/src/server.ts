import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import morgan from 'morgan';
import swaggerUi from 'swagger-ui-express';
import { env } from './config/env';

import authRoutes from './routes/auth.routes';
import universityRoutes from './routes/university.routes';
import eventRoutes from './routes/event.routes';
import registrationRoutes from './routes/registration.routes';
import profileRoutes from './routes/profile.routes';
import adminRoutes from './routes/admin.routes';
import migrationRoutes from './routes/migration.routes';
import notificationRoutes from './routes/notification.routes';

const app = express();

// Configure proxy trust based on validated environment configuration (TRUST_PROXY_HOPS)
app.set('trust proxy', env.TRUST_PROXY_HOPS);

// Security & Middleware
app.use(helmet());
app.use(cors({ origin: env.ALLOWED_ORIGINS }));
app.use(express.json());
app.use(morgan('dev'));

// Swagger / OpenAPI Specification Document
const swaggerDocument = {
  openapi: '3.0.0',
  info: {
    title: 'Event Pulse REST API',
    version: '1.0.0',
    description: 'Production REST API for College & University Event Platform'
  },
  servers: [{ url: `http://localhost:${env.PORT}/api/v1` }],
  paths: {
    '/auth/register': { post: { summary: 'Register a new user' } },
    '/auth/login': { post: { summary: 'Authenticate user & issue JWT' } },
    '/auth/refresh': { post: { summary: 'Refresh JWT with token rotation & reuse detection' } },
    '/universities': { get: { summary: 'Search verified campus list' } },
    '/events': { get: { summary: 'Get personalized & university-filtered events' } },
    '/registrations': { post: { summary: 'Register for an event with capacity enforcement' } }
  }
};

// API Documentation Route
app.use('/api/docs', swaggerUi.serve, swaggerUi.setup(swaggerDocument));

// Health Check
app.get('/health', (req, res) => {
  res.status(200).json({ status: 'OK', timestamp: new Date().toISOString() });
});

// API V1 Routes
app.use('/api/v1/auth', authRoutes);
app.use('/api/v1/universities', universityRoutes);
app.use('/api/v1/events', eventRoutes);
app.use('/api/v1/registrations', registrationRoutes);
app.use('/api/v1/profile', profileRoutes);
app.use('/api/v1/admin', adminRoutes);
app.use('/api/v1/migration', migrationRoutes);
app.use('/api/v1/notifications', notificationRoutes);

// Global 404 Handler
app.use((req, res) => {
  res.status(404).json({ success: false, message: 'API Route not found.' });
});

// Start Server
if (require.main === module) {
  app.listen(env.PORT, '0.0.0.0', () => {
    console.log(`🚀 Event Pulse Production Backend Server running on port ${env.PORT}`);
    console.log(`📖 Swagger API Docs available at http://localhost:${env.PORT}/api/docs`);
  });
}

export default app;
