import fs from 'fs';
import path from 'path';
import { prisma } from '../utils/prisma';
import bcrypt from 'bcryptjs';

export async function migrateLocalData(androidAppFilesDir?: String) {
  console.log('--- Starting Data Migration Strategy ---');

  // Seed default universities
  const defaultUnis = [
    { name: 'Tech University', domain: 'tech.edu' },
    { name: 'Stanford University', domain: 'stanford.edu' },
    { name: 'MIT', domain: 'mit.edu' },
    { name: 'Harvard University', domain: 'harvard.edu' },
    { name: 'Lovely Professional University', domain: 'lpu.in' },
    { name: 'Chandigarh University', domain: 'cuchd.in' },
    { name: 'Chitkara University', domain: 'chitkara.edu.in' }
  ];

  const uniMap = new Map<string, string>(); // name -> id
  for (const u of defaultUnis) {
    const record = await prisma.university.upsert({
      where: { name: u.name },
      update: {},
      create: {
        name: u.name,
        domain: u.domain,
        isVerified: true
      }
    });
    uniMap.set(u.name.toLowerCase(), record.id);
  }

  console.log(`✅ Default universities initialized: ${uniMap.size}`);

  // Attempt to read local JSON files if provided
  const targetDir = androidAppFilesDir ? path.resolve(androidAppFilesDir.toString()) : path.resolve(__dirname, '../../data');
  const accountsFile = path.join(targetDir, 'cloud_accounts.json');

  if (fs.existsSync(accountsFile)) {
    try {
      const data = JSON.parse(fs.readFileSync(accountsFile, 'utf8'));
      let migratedUsers = 0;
      for (const acc of data) {
        const email = acc.email.trim().lowercase();
        const uniName = acc.universityName || 'Tech University';
        let uniId = uniMap.get(uniName.toLowerCase());

        if (!uniId) {
          const newUni = await prisma.university.create({
            data: { name: uniName, isVerified: false }
          });
          uniId = newUni.id;
          uniMap.set(uniName.toLowerCase(), uniId);
        }

        const passwordHash = acc.passwordHash ? acc.passwordHash : await bcrypt.hash('password123', 10);

        await prisma.user.upsert({
          where: { email },
          update: {
            fullName: acc.fullName,
            universityId: uniId,
            department: acc.department || 'Computer Science'
          },
          create: {
            id: acc.uid || undefined,
            email,
            passwordHash,
            fullName: acc.fullName || 'Student',
            universityId: uniId,
            department: acc.department || 'Computer Science',
            role: acc.role || 'STUDENT'
          }
        });
        migratedUsers++;
      }
      console.log(`✅ Successfully migrated ${migratedUsers} local accounts to PostgreSQL.`);
    } catch (e) {
      console.error('Error parsing local accounts migration:', e);
    }
  } else {
    console.log('Info: No local JSON data file found at path. Database seed complete.');
  }
}

if (require.main === module) {
  migrateLocalData()
    .then(() => {
      console.log('Migration completed successfully.');
      process.exit(0);
    })
    .catch((err) => {
      console.error('Migration failed:', err);
      process.exit(1);
    });
}
