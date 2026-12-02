import { initializeApp, cert, getApps } from 'firebase-admin/app';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';
import * as path from 'path';
import * as fs from 'fs';

function initFirebaseAdminApp() {
  if (getApps().length > 0) return;

  const saPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.resolve(__dirname, '../../service-account.json');
  if (fs.existsSync(saPath)) {
    const serviceAccount = JSON.parse(fs.readFileSync(saPath, 'utf8'));
    initializeApp({
      credential: cert(serviceAccount)
    });
  } else {
    initializeApp({
      projectId: process.env.FIREBASE_PROJECT_ID || 'eventpulse-b980d'
    });
  }
}

async function seedDatabase() {
  initFirebaseAdminApp();
  const db = getFirestore();

  console.log('🚀 Seeding Live Firestore Database for EventPulse...');

  const currentTime = Date.now();
  const dayMillis = 86400000;

  // 1. Create Organizer Accounts in /users
  const lpuOrganizer = {
    uid: 'org_lpu_real_01',
    fullName: 'Prof. Rajesh Verma',
    email: 'organizer.lpu@gmail.com',
    photoUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=400',
    universityId: 'col_lpu',
    universityName: 'Lovely Professional University',
    department: 'LPU CSE Department',
    role: 'ORGANIZER',
    accountStatus: 'ACTIVE',
    emailVerified: true,
    createdAt: FieldValue.serverTimestamp()
  };

  const iitbOrganizer = {
    uid: 'org_iitb_real_01',
    fullName: 'Dr. Vikram Seth',
    email: 'organizer.iitb@gmail.com',
    photoUrl: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=400',
    universityId: 'col_iit_bombay',
    universityName: 'IIT Bombay',
    department: 'IIT Bombay CSE & Tech Society',
    role: 'ORGANIZER',
    accountStatus: 'ACTIVE',
    emailVerified: true,
    createdAt: FieldValue.serverTimestamp()
  };

  await db.collection('users').doc('org_lpu_real_01').set(lpuOrganizer);
  await db.collection('users').doc('org_iitb_real_01').set(iitbOrganizer);
  console.log('✅ Created Organizer Accounts: organizer.lpu@gmail.com & organizer.iitb@gmail.com');

  // 2. 15 Real Events for Lovely Professional University
  const lpuEvents = [
    {
      id: 'ev_lpu_db_01',
      title: "LPU AI & Quantum Computing Summit '26",
      description: 'Explore the frontier of Generative AI, LLMs, and Quantum Algorithms with expert speakers and hands-on coding labs at LPU.',
      posterUrl: 'https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Block 34 Auditorium, LPU Campus',
      startTime: currentTime + 2 * dayMillis,
      endTime: currentTime + 2 * dayMillis + 28800000,
      registrationDeadline: currentTime + 1 * dayMillis,
      capacity: 300,
      registrationCount: 142,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_02',
      title: 'LPU Robowars & Autonomous Rover Championship',
      description: 'Watch high-octane combat robots and autonomous rovers compete in the LPU Arena for cash prizes.',
      posterUrl: 'https://images.unsplash.com/photo-1561557944-6e7860d1a7eb?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Robotics Arena, LPU Block 38',
      startTime: currentTime + 3 * dayMillis,
      endTime: currentTime + 3 * dayMillis + 32400000,
      registrationDeadline: currentTime + 2 * dayMillis,
      capacity: 250,
      registrationCount: 198,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_03',
      title: 'LPU Cloud Native & Kubernetes Bootcamp',
      description: 'Learn Docker containerization, Kubernetes orchestration, and cloud architecture from industry DevOps engineers.',
      posterUrl: 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000',
      category: 'WORKSHOP',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Computer Lab 402, LPU Block 32',
      startTime: currentTime + 4 * dayMillis,
      endTime: currentTime + 4 * dayMillis + 21600000,
      registrationDeadline: currentTime + 3 * dayMillis,
      capacity: 100,
      registrationCount: 85,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_04',
      title: 'LPU CyberHack CTF Defense 2026',
      description: 'A 12-hour Capture-The-Flag cybersecurity competition testing binary exploitation, cryptography, and web security.',
      posterUrl: 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Cyber Security Center, LPU Block 34',
      startTime: currentTime + 5 * dayMillis,
      endTime: currentTime + 5 * dayMillis + 43200000,
      registrationDeadline: currentTime + 4 * dayMillis,
      capacity: 150,
      registrationCount: 110,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_05',
      title: 'LPU FullStack Web Dev Sprint',
      description: 'Build responsive web applications using React, Node.js, and modern CSS frameworks in an intensive weekend.',
      posterUrl: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=1000',
      category: 'WORKSHOP',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Lab 105, LPU Block 32',
      startTime: currentTime + 6 * dayMillis,
      endTime: currentTime + 6 * dayMillis + 25200000,
      registrationDeadline: currentTime + 5 * dayMillis,
      capacity: 120,
      registrationCount: 92,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_06',
      title: 'LPU GameJam 2026: 48-Hr Game Build',
      description: 'Design and program playable indie games using Unity or Unreal Engine in 48 hours.',
      posterUrl: 'https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=1000',
      category: 'GAMING',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Design Studio, LPU Block 36',
      startTime: currentTime + 7 * dayMillis,
      endTime: currentTime + 9 * dayMillis,
      registrationDeadline: currentTime + 6 * dayMillis,
      capacity: 200,
      registrationCount: 160,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_07',
      title: 'LPU Android & Jetpack Compose Workshop',
      description: 'Master modern declarative UI design and coroutine-based architecture on Android.',
      posterUrl: 'https://images.unsplash.com/photo-1607252650355-f7fd0460ccdb?auto=format&fit=crop&q=80&w=1000',
      category: 'WORKSHOP',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Seminar Hall 2, LPU Block 34',
      startTime: currentTime + 8 * dayMillis,
      endTime: currentTime + 8 * dayMillis + 18000000,
      registrationDeadline: currentTime + 7 * dayMillis,
      capacity: 100,
      registrationCount: 78,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_08',
      title: 'LPU Data Science & Analytics Masterclass',
      description: 'Hands-on data modeling, Pandas analytics, and predictive ML models using real-world datasets.',
      posterUrl: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&q=80&w=1000',
      category: 'ACADEMIC',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Data Analytics Hub, LPU Block 32',
      startTime: currentTime + 9 * dayMillis,
      endTime: currentTime + 9 * dayMillis + 21600000,
      registrationDeadline: currentTime + 8 * dayMillis,
      capacity: 120,
      registrationCount: 105,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_09',
      title: 'LPU Algorithmic Coding Cup 2026',
      description: 'Test your data structures and competitive programming skills against top student coders.',
      posterUrl: 'https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Computing Hub, LPU Block 32',
      startTime: currentTime + 10 * dayMillis,
      endTime: currentTime + 10 * dayMillis + 14400000,
      registrationDeadline: currentTime + 9 * dayMillis,
      capacity: 400,
      registrationCount: 310,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_10',
      title: 'LPU Annual Cultural Fest: Tarang 2026',
      description: 'A mega celebration of music, theatre, fashion shows, food stalls, and celebrity night performances!',
      posterUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000',
      category: 'CULTURAL',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Unipolis Grand Stage, LPU Campus',
      startTime: currentTime + 12 * dayMillis,
      endTime: currentTime + 14 * dayMillis,
      registrationDeadline: currentTime + 11 * dayMillis,
      capacity: 2000,
      registrationCount: 1650,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_11',
      title: 'LPU Battle of the Campus Bands',
      description: 'Indie, Rock, and Fusion campus bands compete live for the grand trophy and recording contract.',
      posterUrl: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=1000',
      category: 'MUSIC',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Open Air Theatre, LPU Campus',
      startTime: currentTime + 15 * dayMillis,
      endTime: currentTime + 15 * dayMillis + 28800000,
      registrationDeadline: currentTime + 14 * dayMillis,
      capacity: 600,
      registrationCount: 490,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_12',
      title: 'LPU Premier League T20 Cricket Tournament',
      description: 'Inter-college T20 cricket tournament with day-night matches under stadium floodlights.',
      posterUrl: 'https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&q=80&w=1000',
      category: 'SPORTS',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'LPU Sports Stadium',
      startTime: currentTime + 18 * dayMillis,
      endTime: currentTime + 22 * dayMillis,
      registrationDeadline: currentTime + 17 * dayMillis,
      capacity: 800,
      registrationCount: 620,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_lpu_db_13',
      title: 'LPU Global Youth Entrepreneurship Summit',
      description: 'Connect with venture capitalists, startup mentors, and successful alumni founders.',
      posterUrl: 'https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&q=80&w=1000',
      category: 'BUSINESS',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Management Auditorium, LPU Block 14',
      startTime: currentTime + 23 * dayMillis,
      endTime: currentTime + 23 * dayMillis + 28800000,
      registrationDeadline: currentTime + 22 * dayMillis,
      capacity: 250,
      registrationCount: 180,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_14',
      title: 'LPU Inter-Hostel Esports LAN Championship',
      description: 'Battle Royale and Valorant tournament with live shoutcasting and gaming gear prizes.',
      posterUrl: 'https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&q=80&w=1000',
      category: 'GAMING',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Gaming Hub, LPU Student Center',
      startTime: currentTime + 25 * dayMillis,
      endTime: currentTime + 25 * dayMillis + 32400000,
      registrationDeadline: currentTime + 24 * dayMillis,
      capacity: 250,
      registrationCount: 210,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_lpu_db_15',
      title: 'LPU Placement & Career Leadership Conclave',
      description: 'Keynote talks, resume reviews, and mock interview prep with top corporate recruiters.',
      posterUrl: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&q=80&w=1000',
      category: 'CAREER',
      organizerId: 'org_lpu_real_01',
      organizerName: 'Prof. Rajesh Verma',
      universityId: 'col_lpu',
      universityName: 'Lovely Professional University',
      venue: 'Block 34 Auditorium, LPU Campus',
      startTime: currentTime + 28 * dayMillis,
      endTime: currentTime + 28 * dayMillis + 28800000,
      registrationDeadline: currentTime + 27 * dayMillis,
      capacity: 400,
      registrationCount: 310,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    }
  ];

  // 3. 15 Real Events for IIT Bombay
  const iitbEvents = [
    {
      id: 'ev_iitb_db_01',
      title: 'IIT Bombay Techfest 2026 Flagship Hackathon',
      description: 'Asia’s largest science and technology festival hackathon! Build deep tech solutions in AI, Robotics, and Green Energy.',
      posterUrl: 'https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Convocation Hall, IIT Bombay Campus',
      startTime: currentTime + 2 * dayMillis,
      endTime: currentTime + 4 * dayMillis,
      registrationDeadline: currentTime + 1 * dayMillis,
      capacity: 500,
      registrationCount: 380,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_02',
      title: 'IIT Bombay Mood Indigo Cultural Fest',
      description: 'Asia’s biggest college cultural festival featuring concerts, classical dance, pro-nights, and international artists.',
      posterUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000',
      category: 'CULTURAL',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Gymkhana Grounds, IIT Bombay',
      startTime: currentTime + 5 * dayMillis,
      endTime: currentTime + 8 * dayMillis,
      registrationDeadline: currentTime + 4 * dayMillis,
      capacity: 3000,
      registrationCount: 2400,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_03',
      title: 'IIT Bombay E-Cell Eureka! Startup Pitch',
      description: 'Pitch your business prototype to top Indian angel investors and venture capital firms for ₹10 Lakhs seed funding.',
      posterUrl: 'https://images.unsplash.com/photo-1559136555-9303baea8ebd?auto=format&fit=crop&q=80&w=1000',
      category: 'BUSINESS',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'SOM Auditorium, IIT Bombay',
      startTime: currentTime + 6 * dayMillis,
      endTime: currentTime + 6 * dayMillis + 28800000,
      registrationDeadline: currentTime + 5 * dayMillis,
      capacity: 300,
      registrationCount: 215,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_04',
      title: 'IIT Bombay Quantum Computing & Physics Workshop',
      description: 'Quantum circuits, Qiskit programming, and qubit manipulation with IIT Bombay physics professors.',
      posterUrl: 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000',
      category: 'WORKSHOP',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Physics Department Hall, IIT Bombay',
      startTime: currentTime + 7 * dayMillis,
      endTime: currentTime + 7 * dayMillis + 21600000,
      registrationDeadline: currentTime + 6 * dayMillis,
      capacity: 150,
      registrationCount: 130,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_05',
      title: 'IIT Bombay Machine Learning & Computer Vision Sprint',
      description: 'Build real-time PyTorch object detection models and autonomous vision pipelines.',
      posterUrl: 'https://images.unsplash.com/photo-1555949963-ff9fe0c870eb?auto=format&fit=crop&q=80&w=1000',
      category: 'WORKSHOP',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'KReSIT Computer Lab, IIT Bombay',
      startTime: currentTime + 9 * dayMillis,
      endTime: currentTime + 9 * dayMillis + 25200000,
      registrationDeadline: currentTime + 8 * dayMillis,
      capacity: 120,
      registrationCount: 110,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_06',
      title: 'IIT Bombay Robocon & Humanoid Drone Challenge',
      description: 'Autonomous humanoid robotics competition and drone obstacle race.',
      posterUrl: 'https://images.unsplash.com/photo-1508614589041-895b88991e3e?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Mechanical Engineering Arena, IIT Bombay',
      startTime: currentTime + 11 * dayMillis,
      endTime: currentTime + 11 * dayMillis + 32400000,
      registrationDeadline: currentTime + 10 * dayMillis,
      capacity: 250,
      registrationCount: 200,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_07',
      title: 'IIT Bombay Competitive Coding Grand Prix',
      description: 'Solve complex algorithmic tasks under strict execution constraints.',
      posterUrl: 'https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'FCSE Computer Lab, IIT Bombay',
      startTime: currentTime + 13 * dayMillis,
      endTime: currentTime + 13 * dayMillis + 18000000,
      registrationDeadline: currentTime + 12 * dayMillis,
      capacity: 300,
      registrationCount: 270,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_08',
      title: 'IIT Bombay Blockchain & ZK-Proofs Symposium',
      description: 'Zero-knowledge proofs, Layer-2 scaling solutions, and Ethereum smart contract security.',
      posterUrl: 'https://images.unsplash.com/photo-1639762681485-074b7f938ba0?auto=format&fit=crop&q=80&w=1000',
      category: 'TECHNOLOGY',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Kanwal Rekhi Building, IIT Bombay',
      startTime: currentTime + 15 * dayMillis,
      endTime: currentTime + 15 * dayMillis + 21600000,
      registrationDeadline: currentTime + 14 * dayMillis,
      capacity: 180,
      registrationCount: 145,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_09',
      title: 'IIT Bombay Inter-IIT Sports Meet Qualifying Round',
      description: 'Basketball, Football, and Swimming trials for the national Inter-IIT championship.',
      posterUrl: 'https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&q=80&w=1000',
      category: 'SPORTS',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'IIT Bombay Sports Complex',
      startTime: currentTime + 17 * dayMillis,
      endTime: currentTime + 20 * dayMillis,
      registrationDeadline: currentTime + 16 * dayMillis,
      capacity: 600,
      registrationCount: 480,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_10',
      title: 'IIT Bombay Live Symphony & Music Night',
      description: 'Classical classical instrumentation, rock fusion bands, and acoustic jam sessions.',
      posterUrl: 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=1000',
      category: 'MUSIC',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Open Air Theatre, IIT Bombay',
      startTime: currentTime + 21 * dayMillis,
      endTime: currentTime + 21 * dayMillis + 28800000,
      registrationDeadline: currentTime + 20 * dayMillis,
      capacity: 800,
      registrationCount: 690,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_11',
      title: 'IIT Bombay Inter-College Gaming League',
      description: 'CS2 and Valorant LAN tournament broadcast live on Twitch.',
      posterUrl: 'https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&q=80&w=1000',
      category: 'GAMING',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Hostel 12 Common Room, IIT Bombay',
      startTime: currentTime + 22 * dayMillis,
      endTime: currentTime + 23 * dayMillis,
      registrationDeadline: currentTime + 21 * dayMillis,
      capacity: 200,
      registrationCount: 180,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_12',
      title: 'IIT Bombay National Parliamentary Debate',
      description: 'Debate pressing socio-economic policies, technology regulation, and international security.',
      posterUrl: 'https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&q=80&w=1000',
      category: 'ACADEMIC',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Humanities Hall, IIT Bombay',
      startTime: currentTime + 24 * dayMillis,
      endTime: currentTime + 24 * dayMillis + 21600000,
      registrationDeadline: currentTime + 23 * dayMillis,
      capacity: 150,
      registrationCount: 125,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_13',
      title: 'IIT Bombay Placement & Industry Connect 2026',
      description: 'Interact with engineering leaders and HR directors from top global technology firms.',
      posterUrl: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&q=80&w=1000',
      category: 'CAREER',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Main Building Auditorium, IIT Bombay',
      startTime: currentTime + 26 * dayMillis,
      endTime: currentTime + 26 * dayMillis + 28800000,
      registrationDeadline: currentTime + 25 * dayMillis,
      capacity: 500,
      registrationCount: 420,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: true
    },
    {
      id: 'ev_iitb_db_14',
      title: 'IIT Bombay Astronomy & Stargazing Night',
      description: 'Observe Saturn’s rings and deep space nebulae using professional optical telescopes.',
      posterUrl: 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000',
      category: 'COMMUNITY',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'Physics Terrace Observatory, IIT Bombay',
      startTime: currentTime + 27 * dayMillis,
      endTime: currentTime + 27 * dayMillis + 14400000,
      registrationDeadline: currentTime + 26 * dayMillis,
      capacity: 200,
      registrationCount: 175,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    },
    {
      id: 'ev_iitb_db_15',
      title: 'IIT Bombay Photography & Short Film Expo',
      description: 'Screening of student films and photography gallery exhibition.',
      posterUrl: 'https://images.unsplash.com/photo-1452587925148-ce544e77e70d?auto=format&fit=crop&q=80&w=1000',
      category: 'CULTURAL',
      organizerId: 'org_iitb_real_01',
      organizerName: 'Dr. Vikram Seth',
      universityId: 'col_iit_bombay',
      universityName: 'IIT Bombay',
      venue: 'IDC School of Design, IIT Bombay',
      startTime: currentTime + 29 * dayMillis,
      endTime: currentTime + 29 * dayMillis + 21600000,
      registrationDeadline: currentTime + 28 * dayMillis,
      capacity: 200,
      registrationCount: 160,
      price: 0.0,
      status: 'PUBLISHED',
      isFeatured: false
    }
  ];

  // Batch seed LPU events
  const batchLpu = db.batch();
  lpuEvents.forEach(ev => {
    const docRef = db.collection('events').doc(ev.id);
    batchLpu.set(docRef, { ...ev, createdAt: FieldValue.serverTimestamp() });
  });
  await batchLpu.commit();
  console.log('✅ Seeded 15 Real Events for Lovely Professional University');

  // Batch seed IIT Bombay events
  const batchIitb = db.batch();
  iitbEvents.forEach(ev => {
    const docRef = db.collection('events').doc(ev.id);
    batchIitb.set(docRef, { ...ev, createdAt: FieldValue.serverTimestamp() });
  });
  await batchIitb.commit();
  console.log('✅ Seeded 15 Real Events for IIT Bombay');

  // 4. Seed Colleges Collection
  await db.collection('colleges').doc('col_lpu').set({
    id: 'col_lpu',
    name: 'Lovely Professional University',
    shortName: 'LPU',
    country: 'India',
    location: 'Phagwara, Punjab',
    website: 'https://www.lpu.in',
    isVerified: true,
    isActive: true
  });
  await db.collection('colleges').doc('col_iit_bombay').set({
    id: 'col_iit_bombay',
    name: 'IIT Bombay',
    shortName: 'IITB',
    country: 'India',
    location: 'Powai, Mumbai',
    website: 'https://www.iitb.ac.in',
    isVerified: true,
    isActive: true
  });
  console.log('✅ Seeded Colleges Directory in Firestore');

  console.log('🎉 Live Firestore Seeding Completed Successfully!');
  process.exit(0);
}

seedDatabase().catch(err => {
  console.error('❌ Seeding failed:', err);
  process.exit(1);
});
