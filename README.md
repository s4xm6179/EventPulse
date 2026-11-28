# EventPulse — Campus Event Discovery & Management Platform

[![Android](https://img.shields.io/badge/Android-Kotlin%202.2.10-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Backend](https://img.shields.io/badge/Backend-Node.js%20%7C%20Express%20%7C%20TypeScript-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%2016%20%7C%20Prisma%20ORM-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)

EventPulse is a multi-university campus event discovery and management platform currently under active development. Designed for universities, college clubs, and student organizations, the system combines a native **Android Application** built with Kotlin and Jetpack Compose with a **Node.js REST API Service** backed by PostgreSQL and Prisma ORM.

---

## 📌 Problem Statement & Project Objectives

Campus event management across universities often suffers from fragmented communications, unverified multi-college access, registration race conditions during popular fests, and insecure authentication.

**EventPulse addresses these challenges by providing:**
1. **Server-Side Campus Event Visibility**: Strict visibility enforcement (`COLLEGE_ONLY`, `INTER_UNIVERSITY`, and `PUBLIC`) ensuring events are accessible only to authorized university students based on institutional email domain and user profile association.
2. **Atomic Registration Concurrency**: Atomic PostgreSQL conditional updates preventing seat overbooking during high-demand event registrations.
3. **Enterprise Security & Token Rotation**: Bcrypt password hashing (cost factor 10), short-lived JWT Access Tokens (15m), single-use Refresh Token Rotation (7d) with minimum 32-character secret length enforcement, and reuse attack detection.
4. **Role-Based Governance**: Multi-tier access control supporting Students, Event Organizers, University Administrators, and Super Administrators.

---

## ✨ Implemented Features

### 📱 **Android Client Application**
- **Modern Jetpack Compose UI**: 100% declarative Material 3 interface featuring dynamic category chips, event cards, skeleton loading states, and custom bottom navigation.
- **Campus Event Filtering**: Live search, category filtering (Technology, Cultural, Sports, Workshops, etc.), and university-specific event scoping.
- **Event Detail & Interactive Registration**: Venue descriptions, requirement checklists, and instant ticket generation with secure unique ticket codes.
- **Organizer Dashboard & Attendee Management**: Live attendee listing, ticket check-in validation, and event creation workflow.
- **Offline Resilience & Network Interceptors**: Custom OkHttp interceptor wrapping DNS/socket failures into safe `IOException` instances, backed by `PulseImage` gradient fallback components.

### ⚙️ **Node.js + PostgreSQL Backend Service**
- **RESTful API Engine**: Express + TypeScript architecture served with Helmet security headers, production CORS origin enforcement, and Morgan request logging.
- **Prisma ORM & PostgreSQL Database**: 9 normalized models featuring composite unique constraints, cascade deletion rules, and indexing on `(universityId, startTime)`.
- **Token Rotation & Security Engine**: SHA-256 hashed refresh token storage in PostgreSQL. Reused refresh tokens trigger automatic session revocation for the affected user account.
- **Email Dispatcher & Password Reset**: SMTP integration via Nodemailer providing single-use signed password reset tokens (15m expiration), invalidating active sessions upon password reset, and student email account verification.
- **Data Migration Importer**: Authenticated `SUPER_ADMIN` endpoint (`POST /api/v1/migration/import-local-data`) to import local accounts, registrations, and saved events into PostgreSQL without data loss.
- **Interactive OpenAPI / Swagger Documentation**: Live API documentation served at `/api/docs`.

---

## 👥 User Roles & Permissions Matrix

| Feature / Action | Student | Event Organizer | University Admin | Super Admin |
| :--- | :---: | :---: | :---: | :---: |
| **Browse Public & Campus Events** | ✅ | ✅ | ✅ | ✅ |
| **Register for Events & View Tickets** | ✅ | ✅ | ✅ | ✅ |
| **Save / Bookmark Events** | ✅ | ✅ | ✅ | ✅ |
| **Request Addition of Unlisted College** | ✅ | ✅ | ✅ | ✅ |
| **Create & Submit Campus Events** | ❌ | ✅ (`PENDING_APPROVAL`) | ✅ (`PUBLISHED`) | ✅ (`PUBLISHED`) |
| **Edit / Delete Own Events** | ❌ | ✅ (Own events only) | ✅ (Campus events) | ✅ (All events) |
| **View Attendee List & Perform Check-In** | ❌ | ✅ (Own events only) | ✅ (Campus events) | ✅ (All events) |
| **Approve Pending Campus Events** | ❌ | ❌ | ✅ (Campus events) | ✅ (All events) |
| **Approve University Addition Requests** | ❌ | ❌ | ✅ | ✅ |
| **Elevate User Roles & System Import** | ❌ | ❌ | ❌ | ✅ |

---

## 🛠️ Technology Stack & Dependencies

### **Android Application**
- **Language**: Kotlin 2.2.10
- **UI Framework**: Jetpack Compose (Material 3, Navigation Compose, Compose Foundation)
- **Architecture**: MVVM + Repository Pattern with Kotlin StateFlow & Coroutines
- **Networking**: Retrofit 2.11.0 + Gson Converter + OkHttp 4.12.0
- **Image Loading**: Coil Compose 2.7.0
- **Local Persistence**: Jetpack DataStore Preferences 1.1.1
- **Testing**: JUnit 4, Espresso, Compose UI Testing

### **Backend Service**
- **Runtime & Language**: Node.js 20+ & TypeScript 5.5
- **Web Framework**: Express 4.19
- **Database & ORM**: PostgreSQL 16 & Prisma ORM 5.19
- **Security & Auth**: JSONWebToken 9.0, BcryptJS 2.4, Helmet 7.1, CORS 2.8
- **Email Delivery**: Nodemailer 6.9
- **Documentation**: Swagger UI Express 5.0
- **Testing & Containerization**: Jest 29, Supertest 7, Docker (Multi-stage build)

---

## 🏛️ High-Level System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                   Android Application                       │
│         Jetpack Compose (UI)  <──> ViewModels               │
│                                  │                          │
│                            Repository Layer                 │
│                                  │                          │
│                        Retrofit 2 + OkHttp                  │
└──────────────────────────────┬──────────────────────────────┘
                               │ HTTP / JSON (Bearer Token)
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 Node.js + Express Backend                   │
│   Helmet Security  ──>  CORS Middleware  ──>  Morgan Logs   │
│                                  │                          │
│                      Auth & RBAC Middleware                 │
│                                  │                          │
│                         Express Controllers                 │
│                                  │                          │
│                           Prisma ORM 5                      │
└──────────────────────────────┬──────────────────────────────┘
                               │ SQL Queries
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                    PostgreSQL 16 Database                   │
│   users  │  universities  │  events  │  registrations       │
│   refresh_tokens  │  saved_events  │  notifications         │
└──────────────────────────────┬──────────────────────────────┘
```

---

## 🗄️ Database Schema Overview

The database is built on PostgreSQL 16 using Prisma ORM. Key tables include:

1. **`universities`**: Institutional records containing `name`, `domain` (for domain auto-verification), and `isVerified`.
2. **`users`**: User profiles with `email`, `passwordHash` (bcrypt), `universityId` (FK), `department`, and `role`.
3. **`refresh_tokens`**: Hashed single-use refresh tokens (`tokenHash`) with `userId` (FK) and `expiresAt`.
4. **`events`**: Campus events storing `title`, `category`, `organizerId`, `universityId`, `venue`, `startTime`, `capacity`, `registrationCount`, `visibility`, and `status`. Indexed on `(universityId, startTime)`.
5. **`event_registrations`**: Event registrations with composite unique key `@@unique([eventId, userId])` and secure `ticketCode`.
6. **`event_participating_universities`**: Join table for `INTER_UNIVERSITY` event access.
7. **`saved_events`**: User bookmarks with composite primary key `@@id([userId, eventId])`.
8. **`notifications`**: User notification history.
9. **`university_requests`**: Unlisted college addition requests submitted by students.

---

## 🌐 API Endpoint Overview

All API endpoints are prefixed with `/api/v1`.

### 🔑 **Authentication (`/api/v1/auth`)**
- `POST /register`: Register a new user account.
- `POST /login`: Authenticate credentials & issue JWT token pair.
- `POST /refresh`: Refresh JWT with single-use token rotation & reuse detection.
- `POST /logout`: Invalidate active refresh session.
- `POST /forgot-password`: Dispatch password reset link via SMTP.
- `POST /reset-password`: Verify reset token & update password.
- `GET /verify-email`: Verify student email account.

### 🎓 **Universities (`/api/v1/universities`)**
- `GET /`: Search verified campus listing.
- `POST /request`: Submit an unlisted university addition request (`STUDENT`).

### 📅 **Events (`/api/v1/events`)**
- `GET /`: Fetch personalized, university-filtered events.
- `GET /:id`: Fetch event details with server-side visibility access control.
- `POST /`: Create a new campus event (`EVENT_ORGANIZER`, `UNIVERSITY_ADMIN`).
- `PUT /:id`: Edit an event (Organizer ownership check required).
- `DELETE /:id`: Delete an event (Organizer ownership check required).
- `POST /:id/approve`: Approve pending event (`UNIVERSITY_ADMIN`, `SUPER_ADMIN`).

### 🎟️ **Registrations (`/api/v1/registrations`)**
- `POST /`: Register for an event with PostgreSQL atomic concurrency lock.
- `GET /my-registrations`: Fetch student ticket registrations.
- `POST /cancel`: Cancel active registration & decrement registrationCount safely using `GREATEST("registrationCount" - 1, 0)`.
- `GET /event/:eventId/attendees`: View event attendee list (Organizer ownership check required).
- `POST /check-in`: Perform ticket code check-in.

---

## 🚀 Setup & Installation Instructions

### 1. **Prerequisites**
- **JDK 17** & **Android Studio (2024.1 / Koala / Ladybug or newer)**
- **Node.js 20+** & **npm 10+**
- **Docker Desktop** (or local PostgreSQL 16 service)

---

### 2. **Backend Setup & Environment Configuration**

1. **Navigate to the backend directory**:
   ```bash
   cd backend
   ```

2. **Install Node.js dependencies**:
   ```bash
   npm install
   ```

3. **Start local PostgreSQL container using Docker**:
   ```bash
   docker run --name postgres-eventpulse -e POSTGRES_PASSWORD=your_secure_local_password -e POSTGRES_DB=event_pulse_db -p 5432:5432 -d postgres:16-alpine
   ```

4. **Configure environment variables**:
   Create `backend/.env` using `backend/.env.example` as a template:
   ```bash
   cp .env.example .env
   ```

   **Environment Variable Reference (`backend/.env.example`)**:
   ```env
   PORT=5000
   NODE_ENV=development

   # Database connection URL (PostgreSQL)
   DATABASE_URL="postgresql://your_postgres_user:your_postgres_password@localhost:5432/your_database_name?schema=public"

   # JWT Authentication Secrets (Must be at least 32 characters long)
   JWT_ACCESS_SECRET="your_jwt_access_secret_min_32_chars_here"
   JWT_REFRESH_SECRET="your_jwt_refresh_secret_min_32_chars_here"
   JWT_ACCESS_EXPIRES_IN="15m"
   JWT_REFRESH_EXPIRES_IN="7d"

   # SMTP Mail Server Credentials (Optional for email delivery)
   SMTP_HOST="smtp.example.com"
   SMTP_PORT=587
   SMTP_USER="your_smtp_username"
   SMTP_PASS="your_smtp_password"
   SMTP_FROM="Event Pulse <no-reply@yourdomain.com>"

   # CORS configuration
   ALLOWED_ORIGINS="*"
   ```

   > ⚠️ **Security Notice**: Generate your own cryptographically random strings of at least **32 characters** for `JWT_ACCESS_SECRET` and `JWT_REFRESH_SECRET`. Never commit your `backend/.env` file to source control.

5. **Apply Prisma Database Migrations & Seed Data**:
   Apply existing migration history from `backend/prisma/migrations/`:
   ```bash
   npx prisma migrate dev
   ```
   Seed development database with initial universities and sample events:
   ```bash
   npm run prisma:seed
   ```

6. **Build & Start Backend Server**:
   - Development mode (with auto-reload):
     ```bash
     npm run dev
     ```
   - Production mode:
     ```bash
     npm run build
     npm start
     ```
   - Access Swagger API Documentation at: `http://localhost:5000/api/docs`

---

### 3. **Android Application Setup**

1. **Open Project in Android Studio**:
   Open the root repository directory in Android Studio.

2. **Configure Host Backend URL**:
   Ensure `app/src/main/java/com/saksham/eventpulse/data/remote/api/NetworkConfig.kt` points to your backend instance:
   - For Android Emulator: `http://10.0.2.2:5000/api/v1/`
   - For Physical Device: `http://<YOUR_LOCAL_LAN_IP>:5000/api/v1/`

3. **Build & Run**:
   Select the `app` run configuration and click **Run** on an Android Emulator (API 26+) or connected physical device.

---

## 🧪 Testing Instructions

### **Backend Tests**
The backend includes unit tests and PostgreSQL HTTP integration tests using Jest and Supertest.

Execute complete backend test suite:
```bash
cd backend
npm test
```

### **Android Unit Tests**
Execute native Android unit tests via Gradle wrapper:
```bash
./gradlew testDebugUnitTest
```

---

## 🔮 Future Improvements & Planned Features

While the core platform, authentication, event visibility, and transactional registration systems are fully implemented and verified, future planned enhancements include:

- 🔔 **Firebase Cloud Messaging (FCM)**: Real-time background push notifications for event updates and registration reminders.
- 📷 **In-App Camera QR Code Scanner**: Native camera scanner allowing event organizers to scan attendee ticket QR codes directly inside the app.
- 💳 **Payment Gateway Integration**: Razorpay / Stripe integration for paid ticketed university workshops and fests.
- 📊 **Organizer Analytics Dashboard**: Visual graphs detailing registration velocity, attendance rate, and student demographic distribution.
