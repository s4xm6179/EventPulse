package com.saksham.eventpulse.data.sample

import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.Club
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.domain.model.NotificationType
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole

object SampleData {

    val sampleUser = UserProfile(
        uid = "user_001",
        fullName = "Saksham Sharma",
        email = "saksham@university.edu",
        photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=400",
        universityId = "univ_01",
        universityName = "",
        department = "Computer Science",
        interests = listOf("Hackathons", "AI & Robotics", "Cultural Night", "Gaming", "Music"),
        role = UserRole.STUDENT,
        followedClubIds = listOf("club_01", "club_03")
    )

    val sampleClubs = listOf(
        Club(
            id = "club_01",
            name = "ACM Student Chapter",
            description = "The premier computer science community on campus organizing hackathons, workshops and tech talks.",
            logoUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=300",
            category = "Technology",
            followerCount = 1420
        ),
        Club(
            id = "club_02",
            name = "Aero & Robotics Society",
            description = "Building autonomous drones, rovers, and competing in national robotics leagues.",
            logoUrl = "https://images.unsplash.com/photo-1561557944-6e7860d1a7eb?auto=format&fit=crop&q=80&w=300",
            category = "Technology",
            followerCount = 890
        ),
        Club(
            id = "club_03",
            name = "Campus Cultural Crew",
            description = "Bringing music, dance, theatre, and artistic vibes to campus festivity.",
            logoUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=300",
            category = "Cultural",
            followerCount = 2300
        ),
        Club(
            id = "club_04",
            name = "E-Sports & Gaming Guild",
            description = "Competitive gaming tournaments, casual LAN parties, and game development meetups.",
            logoUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=300",
            category = "Gaming",
            followerCount = 1750
        )
    )

    private val currentTime = System.currentTimeMillis()
    private val dayMillis = 86400000L

    val sampleEvents = listOf(
        Event(
            id = "event_01",
            title = "PulseHack '26: 36-Hour National Hackathon",
            description = "Join over 500+ student developers, designers, and innovators for a weekend of intense building, AI workshops, mentoring, and $10,000 in cash prizes! Free food, swags, and sponsorship booths from top tech companies.",
            posterUrl = "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.TECHNOLOGY,
            organizerId = "org_01",
            organizerName = "ACM Student Chapter",
            organizerLogoUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=300",
            clubId = "club_01",
            universityName = "Tech University",
            venue = "Main Auditorium & Computing Hub, Block B",
            startTime = currentTime + (2 * dayMillis),
            endTime = currentTime + (3 * dayMillis) + 43200000L,
            registrationDeadline = currentTime + (1 * dayMillis),
            capacity = 500,
            registrationCount = 384,
            price = 0.0,
            tags = listOf("Hackathon", "AI", "Coding", "Prizes", "Free Swag"),
            requirements = listOf("Bring your student ID", "Bring your own laptop & charger", "Teams of 2-4 members"),
            rules = "Standard hackathon honor code applies. Plagiarism or pre-built projects result in immediate disqualification.",
            status = EventStatus.PUBLISHED,
            isFeatured = true
        ),
        Event(
            id = "event_02",
            title = "Spring Symphony: Campus Music Night",
            description = "An unforgettable evening featuring live acoustic performances, battle of the campus bands, open mic, and headline set by local Indie artists. Refreshments and food trucks available on site.",
            posterUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.MUSIC,
            organizerId = "org_03",
            organizerName = "Campus Cultural Crew",
            organizerLogoUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=300",
            clubId = "club_03",
            universityName = "Tech University",
            venue = "Open Air Theatre (OAT)",
            startTime = currentTime + (5 * dayMillis),
            endTime = currentTime + (5 * dayMillis) + 14400000L,
            registrationDeadline = currentTime + (4 * dayMillis),
            capacity = 800,
            registrationCount = 612,
            price = 0.0,
            tags = listOf("Live Music", "Bands", "Concert", "Nightlife"),
            requirements = listOf("Digital ticket entry", "Valid University ID"),
            rules = "No outside alcohol or dangerous items permitted. Respect campus grounds.",
            status = EventStatus.PUBLISHED,
            isFeatured = true
        ),
        Event(
            id = "event_03",
            title = "AI & Machine Learning Workshop with Google Engineers",
            description = "Hands-on masterclass on building LLM agents and deploying TensorFlow models on Android. Taught directly by Google Developer Experts and senior AI research leads.",
            posterUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.WORKSHOP,
            organizerId = "org_01",
            organizerName = "ACM Student Chapter",
            organizerLogoUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=300",
            clubId = "club_01",
            universityName = "Stanford University",
            venue = "Seminar Hall 102, Innovation Center",
            startTime = currentTime + (1 * dayMillis),
            endTime = currentTime + (1 * dayMillis) + 10800000L,
            registrationDeadline = currentTime + 43200000L,
            capacity = 120,
            registrationCount = 118,
            price = 0.0,
            tags = listOf("AI", "Machine Learning", "Google", "Python"),
            requirements = listOf("Basic Python knowledge", "Laptop with Colab/Jupyter installed"),
            rules = "Please arrive 15 minutes before the start time to claim seat.",
            status = EventStatus.PUBLISHED,
            isFeatured = true
        ),
        Event(
            id = "event_04",
            title = "Inter-College Valorant & CS2 Arena Tournament",
            description = "5v5 esports showdown on 240Hz gaming rigs! Compete for the Campus Esports Trophy and cash rewards. Matches will be live streamed on Twitch with student casters.",
            posterUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.GAMING,
            organizerId = "org_04",
            organizerName = "E-Sports & Gaming Guild",
            organizerLogoUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=300",
            clubId = "club_04",
            universityName = "MIT",
            venue = "Student Activity Center Lounge",
            startTime = currentTime + (7 * dayMillis),
            endTime = currentTime + (8 * dayMillis),
            registrationDeadline = currentTime + (6 * dayMillis),
            capacity = 64,
            registrationCount = 64,
            price = 100.0,
            currency = "INR",
            tags = listOf("Esports", "Valorant", "Gaming", "Tournament"),
            requirements = listOf("Riot/Steam ID registration", "Pre-registered team of 5"),
            rules = "Zero tolerance for toxicity or cheating tools.",
            status = EventStatus.PUBLISHED,
            isFeatured = false
        ),
        Event(
            id = "event_05",
            title = "Annual University Career & Internship Expo '26",
            description = "Connect with 40+ top hiring managers from Microsoft, Amazon, Deloitte, startup founders, and research labs. Bring updated printed resumes for on-spot interviews!",
            posterUrl = "https://images.unsplash.com/photo-1511578314322-379afb476865?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.CAREER,
            organizerId = "org_career",
            organizerName = "Training & Placement Cell",
            universityName = "Tech University",
            venue = "Multi-Purpose Sports Complex",
            startTime = currentTime + (10 * dayMillis),
            endTime = currentTime + (10 * dayMillis) + 25200000L,
            registrationDeadline = currentTime + (9 * dayMillis),
            capacity = 1500,
            registrationCount = 920,
            price = 0.0,
            tags = listOf("Jobs", "Internships", "Career", "Networking"),
            requirements = listOf("Formal attire required", "At least 5 printed copies of resume"),
            rules = "Open exclusively to pre-final and final year students.",
            status = EventStatus.PUBLISHED,
            isFeatured = true
        ),
        Event(
            id = "event_06",
            title = "Autonomous Drone Racing & Robotics Show",
            description = "Watch high-speed FPV drone racing through custom obstacle tracks, autonomous maze solver demonstrations, and humanoid robot showcases.",
            posterUrl = "https://images.unsplash.com/photo-1508614589041-895b88991e3e?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.TECHNOLOGY,
            organizerId = "org_02",
            organizerName = "Aero & Robotics Society",
            organizerLogoUrl = "https://images.unsplash.com/photo-1561557944-6e7860d1a7eb?auto=format&fit=crop&q=80&w=300",
            clubId = "club_02",
            universityName = "Stanford University",
            venue = "University Football Grounds",
            startTime = currentTime + (4 * dayMillis),
            endTime = currentTime + (4 * dayMillis) + 18000000L,
            registrationDeadline = currentTime + (3 * dayMillis),
            capacity = 400,
            registrationCount = 210,
            price = 0.0,
            tags = listOf("Drones", "Robotics", "FPV", "Engineering"),
            requirements = listOf("Spectators must stay behind designated safety nets"),
            rules = "Do not cross safety barriers during active flight tests.",
            status = EventStatus.PUBLISHED,
            isFeatured = false
        ),
        Event(
            id = "event_07",
            title = "TEDx Campus: Ideas Worth Spreading",
            description = "Featuring 8 inspiring talks by student entrepreneurs, research scholars, social activists, and industry leaders exploring sustainability and future technologies.",
            posterUrl = "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&q=80&w=1000",
            category = EventCategory.ACADEMIC,
            organizerId = "org_tedx",
            organizerName = "TEDx Organising Team",
            universityName = "Harvard University",
            venue = "Auditorium Hall B",
            startTime = currentTime + (14 * dayMillis),
            endTime = currentTime + (14 * dayMillis) + 21600000L,
            registrationDeadline = currentTime + (12 * dayMillis),
            capacity = 300,
            registrationCount = 280,
            price = 250.0,
            currency = "INR",
            tags = listOf("TEDx", "Inspiration", "Talks", "Innovation"),
            requirements = listOf("Seated by 9:30 AM", "Mobile phones on silent mode"),
            rules = "No video recording permitted during speaker talks.",
            status = EventStatus.PUBLISHED,
            isFeatured = false
        )
    )

    val sampleRegistrations = mutableListOf(
        EventRegistration(
            id = "reg_01",
            eventId = "event_01",
            userId = "user_001",
            studentName = "Saksham Sharma",
            studentEmail = "saksham@university.edu",
            registeredAt = currentTime - (1 * dayMillis),
            ticketCode = "EP-HACK26-8942",
            status = RegistrationStatus.CONFIRMED,
            checkedIn = false
        ),
        EventRegistration(
            id = "reg_02",
            eventId = "event_03",
            userId = "user_001",
            studentName = "Saksham Sharma",
            studentEmail = "saksham@university.edu",
            registeredAt = currentTime - (2 * dayMillis),
            ticketCode = "EP-AIWORK-1102",
            status = RegistrationStatus.CONFIRMED,
            checkedIn = true,
            checkedInAt = currentTime - 3600000L
        )
    )

    val sampleSavedEventIds = mutableSetOf("event_01", "event_02", "event_05")

    val sampleNotifications = listOf(
        AppNotification(
            id = "notif_01",
            userId = "user_001",
            title = "Registration Confirmed!",
            message = "You're registered for PulseHack '26. Tap to view your digital QR ticket.",
            type = NotificationType.REGISTRATION,
            eventId = "event_01",
            isRead = false,
            createdAt = currentTime - 3600000L
        ),
        AppNotification(
            id = "notif_02",
            userId = "user_001",
            title = "Workshop Reminder",
            message = "AI & Machine Learning Workshop starts in 24 hours at Innovation Center.",
            type = NotificationType.EVENT_REMINDER,
            eventId = "event_03",
            isRead = true,
            createdAt = currentTime - (12 * dayMillis)
        )
    )
}
