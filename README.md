# EventPulse — Campus Event Discovery & Management Platform

[![Android](https://img.shields.io/badge/Android-Kotlin%202.2.10-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20Storage-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Backend](https://img.shields.io/badge/Backend-Node.js%20%7C%20Express%20%7C%20TypeScript-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%2016%20%7C%20Prisma%20ORM-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)

EventPulse is a multi-university campus event discovery and management platform. Designed for universities, college clubs, and student organizations, the system combines a native **Android Application** built with Kotlin and Jetpack Compose with **Firebase Live Cloud Services** and a **Node.js REST API Service** backed by PostgreSQL and Prisma ORM.

---

## 📌 Problem Statement & Project Objectives

Campus event management across universities often suffers from fragmented communications, unverified multi-college access, registration race conditions during popular fests, and insecure authentication.

**EventPulse addresses these challenges by providing:**
1. **Server-Side Campus Event Visibility & Feed Scoping**: Strict visibility enforcement (`COLLEGE_ONLY`, `INTER_UNIVERSITY`, and `PUBLIC`) ensuring events are scoped and accessible to authorized university students based on institutional email domain and user profile association.
2. **Atomic Registration Concurrency & QR Pass Generation**: Atomic conditional updates preventing seat overbooking during high-demand registrations, issuing genuine digital pass QR codes for instant check-in.
3. **Universal Cloud Photo Persistence**: Native device gallery image pickers for profile avatars and event posters, automatically uploading to **Firebase Storage** to produce public cloud URLs accessible across all devices and user accounts.
4. **In-App Organizer QR Code Scanner & Check-In**: Native QR code ticket scanner and pass verification modal enabling event organizers to check in attendees directly at event venues.
5. **Enterprise Security & Token Rotation**: Bcrypt password hashing, short-lived JWT Access Tokens, single-use Refresh Token Rotation with reuse attack detection, and production **Firestore Security Rules**.
6. **Role-Based Governance**: Multi-tier access control supporting Students, Event Organizers, University Administrators, and Super Administrators.

---

## ✨ Implemented Features

### 📱 **Android Client Application**
- **Modern Jetpack Compose UI**: 100% declarative Material 3 interface featuring dynamic category chips, scarcity badges (`🔥 Only X seats left`), skeleton loading states, and 5-item bottom bar navigation (**Home**, **Explore**, **My Events**, **Organize**, **Profile**).
- **Campus-Scoped Event Search**: Smooth, undebounced real-time search on the Explore tab, strictly filtered to the user's university campus (*LPU, IIT Bombay, Stanford, MIT, etc.*).
- **Hero Event Details & One-Tap Bookmark**: Hero poster headers with top overlay controls, interactive share intents, date/venue cards, requirement checklists, custom registration question builders, and one-tap event bookmarking.
- **Digital Passes & QR Code Generator**: Generates genuine QR bitmaps for ticket pass codes, organizing passes into **Upcoming**, **Past**, and **Cancelled** event tabs.
- **Organizer Portal & Live QR Scanner**: Includes summary metrics (Total Events, Published, Total Registrations), student mode role switching, attendee lists, custom form responses, and a built-in **"📷 Scan QR"** ticket scanner modal.
- **Device Gallery Image Picker**: Photo picker integration for profile pictures and event posters with automatic **Firebase Storage** upload.

### ☁️ **Firebase & Cloud Infrastructure**
- **Firebase Authentication**: Email/password authentication, account creation, password resets, email verification, and session restoration.
- **Cloud Firestore Database**: Real-time collections for `/events`, `/registrations`, `/users/{uid}`, `/colleges`, `/users/{uid}/savedEvents`, and `/users/{uid}/notifications`.
- **Firestore Security Rules (`firestore.rules`)**: Production rules verifying document structures, subcollections (`savedEvents`, `notifications`), user profile updates, and organizer event ownership.
- **Firebase Storage**: Cloud hosting for profile photos (`avatars/{uid}.jpg`) and event posters (`event_posters/poster_{eventId}.jpg`).

### ⚙️ **Node.js + PostgreSQL Backend Service**
- **RESTful API Engine**: Express + TypeScript architecture served with Helmet security headers, CORS enforcement, and Morgan request logging.
- **Prisma ORM & PostgreSQL Database**: Normalized models featuring composite unique constraints, cascade deletion rules, and indexing on `(universityId, startTime)`.
- **Token Rotation & Security Engine**: SHA-256 hashed refresh token storage in PostgreSQL. Reused refresh tokens trigger automatic session revocation.
- **OpenAPI / Swagger Documentation**: Live API documentation served at `/api/docs`.

---

## 👥 User Roles & Permissions Matrix

| Feature / Action | Student | Event Organizer | University Admin | Super Admin |
| :--- | :---: | :---: | :---: | :---: |
| **Browse Public & Campus Events** | ✅ | ✅ | ✅ | ✅ |
| **Register for Events & View QR Tickets** | ✅ | ✅ | ✅ | ✅ |
| **Save / Bookmark Events** | ✅ | ✅ | ✅ | ✅ |
| **Pick Profile & Event Poster Photos from Gallery** | ✅ | ✅ | ✅ | ✅ |
| **Request Addition of Unlisted College** | ✅ | ✅ | ✅ | ✅ |
| **Create & Submit Campus Events** | ❌ | ✅ (`PENDING_APPROVAL`) | ✅ (`PUBLISHED`) | ✅ (`PUBLISHED`) |
| **Edit / Delete Own Events** | ❌ | ✅ (Own events only) | ✅ (Campus events) | ✅ (All events) |
| **View Attendee List & Perform QR Check-In** | ❌ | ✅ (Own events only) | ✅ (Campus events) | ✅ (All events) |
| **Approve Pending Campus Events** | ❌ | ❌ | ✅ (Campus events) | ✅ (All events) |
| **Elevate User Roles & System Import** | ❌ | ❌ | ❌ | ✅ |

---

## 🛠️ Technology Stack & Dependencies

### **Android Application**
- **Language**: Kotlin 2.2.10
- **UI Framework**: Jetpack Compose (Material 3, Navigation Compose, Compose Foundation)
- **Architecture**: MVVM + Repository Pattern with Kotlin StateFlow & Coroutines
- **Firebase SDK**: Firebase Auth, Cloud Firestore, Firebase Storage, Firebase Messaging, Crashlytics
- **Networking**: Retrofit 2.11.0 + Gson Converter + OkHttp 4.12.0
- **Image Loading**: Coil Compose 2.7.0
- **QR Code Engine**: ZXing 3.5.3
- **Local Persistence**: Jetpack DataStore Preferences 1.1.1
- **Testing**: JUnit 4, Espresso, Compose UI Testing (32 unit tests passing)

### **Backend Service**
- **Runtime & Language**: Node.js 20+ & TypeScript 5.5
- **Web Framework**: Express 4.19
- **Database & ORM**: PostgreSQL 16 & Prisma ORM 5.19
- **Security & Auth**: JSONWebToken 9.0, BcryptJS 2.4, Helmet 7.1, CORS 2.8
- **Documentation**: Swagger UI Express 5.0
- **Testing**: Jest 29, Supertest 7

---

## 📱 Running the App (USB Debugging / Android Studio)

### 1. **USB Debugging on Physical Device**
1. Connect your Android phone to your PC using a USB cable.
2. On your phone, go to **Settings > About Phone** -> Tap **Build Number** 7 times to enable **Developer Options**.
3. Go to **Settings > Developer Options** -> Turn ON **USB Debugging**.
4. In Android Studio, select your phone from the top toolbar device dropdown and click **Run ▶** (or press `Shift + F10`).
5. Tap **Allow** on your phone prompt when asked to allow USB debugging.

---

## 🧪 Testing Instructions

### **Android Unit Tests**
Execute native Android unit tests via Gradle wrapper:
```bash
./gradlew testDebugUnitTest
```

### **Backend Tests**
Execute backend test suite:
```bash
cd backend
npm test
```
