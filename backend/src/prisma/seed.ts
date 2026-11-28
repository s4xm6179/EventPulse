import { prisma } from '../utils/prisma';
import bcrypt from 'bcryptjs';

async function seed() {
  console.log('--- Starting Database Seeding ---');

  // Seed Universities
  const unis = [
    { name: 'Tech University', domain: 'tech.edu' },
    { name: 'Stanford University', domain: 'stanford.edu' },
    { name: 'MIT', domain: 'mit.edu' },
    { name: 'Harvard University', domain: 'harvard.edu' },
    { name: 'Lovely Professional University', domain: 'lpu.in' },
    { name: 'Chandigarh University', domain: 'cuchd.in' },
    { name: 'Chitkara University', domain: 'chitkara.edu.in' }
  ];

  const uniMap = new Map<string, string>();
  for (const u of unis) {
    const record = await prisma.university.upsert({
      where: { name: u.name },
      update: {},
      create: { name: u.name, domain: u.domain, isVerified: true }
    });
    uniMap.set(u.name, record.id);
  }

  // Seed Users
  const hashedPassword = await bcrypt.hash('password123', 10);

  const studentTech = await prisma.user.upsert({
    where: { email: 'saksham@university.edu' },
    update: {},
    create: {
      email: 'saksham@university.edu',
      passwordHash: hashedPassword,
      fullName: 'Saksham Sharma',
      universityId: uniMap.get('Tech University'),
      department: 'Computer Science & Engineering',
      role: 'STUDENT'
    }
  });

  const organizerTech = await prisma.user.upsert({
    where: { email: 'organizer@tech.edu' },
    update: {},
    create: {
      email: 'organizer@tech.edu',
      passwordHash: hashedPassword,
      fullName: 'ACM Tech Chapter',
      universityId: uniMap.get('Tech University'),
      department: 'Computer Science',
      role: 'EVENT_ORGANIZER'
    }
  });

  const organizerStanford = await prisma.user.upsert({
    where: { email: 'organizer@stanford.edu' },
    update: {},
    create: {
      email: 'organizer@stanford.edu',
      passwordHash: hashedPassword,
      fullName: 'Stanford Robotics Society',
      universityId: uniMap.get('Stanford University'),
      department: 'Electrical Engineering',
      role: 'EVENT_ORGANIZER'
    }
  });

  // Seed Events with proper Visibility (COLLEGE_ONLY, INTER_UNIVERSITY, PUBLIC)
  const currentTime = new Date();
  const dayMs = 86400000;

  const eventsData = [
    {
      title: "PulseHack '26: 36-Hour National Hackathon",
      description: "Join 500+ student developers for building AI prototypes, mentoring & $10k cash prizes!",
      posterUrl: "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000",
      category: "TECHNOLOGY" as const,
      organizerId: organizerTech.id,
      universityId: uniMap.get('Tech University')!,
      venue: "Main Auditorium & Computing Hub",
      startTime: new Date(currentTime.getTime() + 2 * dayMs),
      endTime: new Date(currentTime.getTime() + 3 * dayMs),
      capacity: 500,
      price: 0,
      visibility: "COLLEGE_ONLY" as const,
      status: "PUBLISHED" as const,
      isFeatured: true
    },
    {
      title: "Spring Symphony: Campus Music Night",
      description: "Live acoustic sets, battle of bands, and indie headline performance.",
      posterUrl: "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000",
      category: "MUSIC" as const,
      organizerId: organizerTech.id,
      universityId: uniMap.get('Tech University')!,
      venue: "Open Air Theatre (OAT)",
      startTime: new Date(currentTime.getTime() + 5 * dayMs),
      endTime: new Date(currentTime.getTime() + 5 * dayMs + 14400000),
      capacity: 800,
      price: 0,
      visibility: "COLLEGE_ONLY" as const,
      status: "PUBLISHED" as const,
      isFeatured: true
    },
    {
      title: "AI & ML Workshop with Google Engineers",
      description: "Hands-on LLM agent building masterclass.",
      posterUrl: "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000",
      category: "WORKSHOP" as const,
      organizerId: organizerStanford.id,
      universityId: uniMap.get('Stanford University')!,
      venue: "Innovation Hall 102",
      startTime: new Date(currentTime.getTime() + 1 * dayMs),
      endTime: new Date(currentTime.getTime() + 1 * dayMs + 10800000),
      capacity: 120,
      price: 0,
      visibility: "COLLEGE_ONLY" as const,
      status: "PUBLISHED" as const,
      isFeatured: true
    },
    {
      title: "Global Student Tech Summit '26",
      description: "Inter-university showcase open to all university students.",
      posterUrl: "https://images.unsplash.com/photo-1511578314322-379afb476865?auto=format&fit=crop&q=80&w=1000",
      category: "CAREER" as const,
      organizerId: organizerTech.id,
      universityId: uniMap.get('Tech University')!,
      venue: "Grand Convention Center",
      startTime: new Date(currentTime.getTime() + 10 * dayMs),
      endTime: new Date(currentTime.getTime() + 10 * dayMs + 28800000),
      capacity: 2000,
      price: 0,
      visibility: "PUBLIC" as const,
      status: "PUBLISHED" as const,
      isFeatured: true
    }
  ];

  for (const ev of eventsData) {
    await prisma.event.create({ data: ev });
  }

  console.log('✅ Seeding completed successfully.');
}

seed()
  .then(() => process.exit(0))
  .catch((e) => {
    console.error('Seeding failed:', e);
    process.exit(1);
  });
