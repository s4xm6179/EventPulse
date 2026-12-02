import { initializeApp, cert, getApps } from 'firebase-admin/app';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';
import { getAuth } from 'firebase-admin/auth';
import * as path from 'path';
import * as fs from 'fs';
import dotenv from 'dotenv';

dotenv.config({ path: path.resolve(__dirname, '../../../.env') });

function initFirebaseAdminApp() {
  if (getApps().length > 0) return;

  const saPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.resolve(__dirname, '../../service-account.json');
  if (fs.existsSync(saPath)) {
    console.log(`🔐 Initializing Firebase Admin with service account key: ${saPath}`);
    const serviceAccount = JSON.parse(fs.readFileSync(saPath, 'utf8'));
    initializeApp({
      credential: cert(serviceAccount)
    });
  } else {
    console.log(`⚠️ Service account file not found at ${saPath}. Defaulting to Google Application Default Credentials.`);
    initializeApp({
      projectId: 'eventpulse-b980d'
    });
  }
}

export async function seedLpuDemoData() {
  initFirebaseAdminApp();
  const db = getFirestore();
  const auth = getAuth();

  console.log('🚀 Starting Idempotent LPU Demo Data Seeding...');

  // 1. Seed LPU College Document
  const collegeRef = db.collection('colleges').doc('col_lpu');
  await collegeRef.set({
    id: 'col_lpu',
    name: 'Lovely Professional University',
    shortName: 'LPU',
    country: 'India',
    logoUrl: 'https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&q=80&w=300',
    isVerified: true,
    updatedAt: FieldValue.serverTimestamp()
  }, { merge: true });
  console.log('✅ College "col_lpu" (Lovely Professional University) seeded.');

  // 2. Seed 30 Demo Organizer Profiles and Trusted Affiliations
  const demoOrganizers = [
    { uid: 'org_lpu_01', name: 'DEMO Organizer - LPU CSE Society', email: 'org01.cse@demo.lpu.in', dept: 'LPU CSE Department' },
    { uid: 'org_lpu_02', name: 'DEMO Organizer - LPU Robotics Guild', email: 'org02.robotics@demo.lpu.in', dept: 'LPU Robotics Club' },
    { uid: 'org_lpu_03', name: 'DEMO Organizer - LPU Cloud & DevOps Guild', email: 'org03.devops@demo.lpu.in', dept: 'LPU Cloud Guild' },
    { uid: 'org_lpu_04', name: 'DEMO Organizer - LPU Cyber Security Cell', email: 'org04.cyber@demo.lpu.in', dept: 'LPU Cyber Cell' },
    { uid: 'org_lpu_05', name: 'DEMO Organizer - LPU Web Dev Society', email: 'org05.webdev@demo.lpu.in', dept: 'LPU Web Dev Society' },
    { uid: 'org_lpu_06', name: 'DEMO Organizer - LPU Game Dev Studio', email: 'org06.game@demo.lpu.in', dept: 'LPU Game Studio' },
    { uid: 'org_lpu_07', name: 'DEMO Organizer - LPU Mobile App Club', email: 'org07.mobile@demo.lpu.in', dept: 'LPU Mobile App Club' },
    { uid: 'org_lpu_08', name: 'DEMO Organizer - LPU Data Science Lab', email: 'org08.datascience@demo.lpu.in', dept: 'LPU Data Science Lab' },
    { uid: 'org_lpu_09', name: 'DEMO Organizer - LPU Coding Club', email: 'org09.coding@demo.lpu.in', dept: 'LPU Coding Club' },
    { uid: 'org_lpu_10', name: 'DEMO Organizer - LPU AI Research Guild', email: 'org10.ai@demo.lpu.in', dept: 'LPU AI Guild' },
    { uid: 'org_lpu_11', name: 'DEMO Organizer - LPU UI/UX Design Society', email: 'org11.design@demo.lpu.in', dept: 'LPU UI/UX Society' },
    { uid: 'org_lpu_12', name: 'DEMO Organizer - LPU Open Source Club', email: 'org12.opensource@demo.lpu.in', dept: 'LPU Open Source' },
    { uid: 'org_lpu_13', name: 'DEMO Organizer - LPU Drone Tech Club', email: 'org13.drones@demo.lpu.in', dept: 'LPU Drone Club' },
    { uid: 'org_lpu_14', name: 'DEMO Organizer - LPU Web3 Lab', email: 'org14.web3@demo.lpu.in', dept: 'LPU Web3 Lab' },
    { uid: 'org_lpu_15', name: 'DEMO Organizer - LPU Algorithmic League', email: 'org15.algo@demo.lpu.in', dept: 'LPU Algo League' },
    { uid: 'org_lpu_16', name: 'DEMO Organizer - LPU IoT Society', email: 'org16.iot@demo.lpu.in', dept: 'LPU IoT Society' },
    { uid: 'org_lpu_17', name: 'DEMO Organizer - LPU Hacking Cell', email: 'org17.hacking@demo.lpu.in', dept: 'LPU Hacking Cell' },
    { uid: 'org_lpu_18', name: 'DEMO Organizer - LPU Cloud Guild', email: 'org18.cloud@demo.lpu.in', dept: 'LPU Cloud Guild' },
    { uid: 'org_lpu_19', name: 'DEMO Organizer - LPU AR/VR Studio', email: 'org19.arvr@demo.lpu.in', dept: 'LPU AR/VR Studio' },
    { uid: 'org_lpu_20', name: 'DEMO Organizer - LPU Embedded Systems', email: 'org20.embedded@demo.lpu.in', dept: 'LPU Embedded Systems' },
    { uid: 'org_lpu_21', name: 'DEMO Organizer - LPU ECE Department', email: 'org21.ece@demo.lpu.in', dept: 'LPU ECE Department' },
    { uid: 'org_lpu_22', name: 'DEMO Organizer - LPU ML Lab', email: 'org22.ml@demo.lpu.in', dept: 'LPU ML Lab' },
    { uid: 'org_lpu_23', name: 'DEMO Organizer - LPU Software Eng Club', email: 'org23.se@demo.lpu.in', dept: 'LPU Software Eng Club' },
    { uid: 'org_lpu_24', name: 'DEMO Organizer - LPU AWS Academy', email: 'org24.aws@demo.lpu.in', dept: 'LPU AWS Academy' },
    { uid: 'org_lpu_25', name: 'DEMO Organizer - LPU Deep Learning Center', email: 'org25.deeplearning@demo.lpu.in', dept: 'LPU Deep Learning Center' },
    { uid: 'org_lpu_26', name: 'DEMO Organizer - LPU E-Cell', email: 'org26.ecell@demo.lpu.in', dept: 'LPU E-Cell' },
    { uid: 'org_lpu_27', name: 'DEMO Organizer - LPU Cultural Council', email: 'org27.cultural@demo.lpu.in', dept: 'LPU Cultural Council' },
    { uid: 'org_lpu_28', name: 'DEMO Organizer - LPU Dance & Arts Society', email: 'org28.dance@demo.lpu.in', dept: 'LPU Dance & Arts' },
    { uid: 'org_lpu_29', name: 'DEMO Organizer - LPU Sports Board', email: 'org29.sports@demo.lpu.in', dept: 'LPU Sports Board' },
    { uid: 'org_lpu_30', name: 'DEMO Organizer - LPU Literary Society', email: 'org30.literary@demo.lpu.in', dept: 'LPU Literary Society' }
  ];

  for (const org of demoOrganizers) {
    await db.collection('users').doc(org.uid).set({
      uid: org.uid,
      fullName: org.name,
      email: org.email,
      photoUrl: null,
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      department: org.dept,
      role: 'ORGANIZER',
      accountStatus: 'ACTIVE',
      emailVerified: true,
      updatedAt: FieldValue.serverTimestamp()
    }, { merge: true });

    // Seed trusted organizer affiliation document
    await db.collection('organizerAffiliations').doc(`${org.uid}_col_lpu`).set({
      id: `${org.uid}_col_lpu`,
      organizerUid: org.uid,
      collegeId: 'col_lpu',
      collegeName: 'Lovely Professional University',
      status: 'APPROVED',
      approvedBy: 'admin_system',
      approvedAt: FieldValue.serverTimestamp()
    }, { merge: true });

    try {
      await auth.getUser(org.uid);
    } catch (err: any) {
      if (err.code === 'auth/user-not-found') {
        try {
          await auth.createUser({
            uid: org.uid,
            email: org.email,
            displayName: org.name,
            emailVerified: true
          });
        } catch (_e) {}
      }
    }
  }
  console.log(`✅ 30 DEMO Organizer Profiles, Auth Accounts & Trusted Affiliations seeded.`);
}

if (require.main === module) {
  seedLpuDemoData().catch(console.error);
}
