package com.saksham.eventpulse.data.sample

import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.Club
import com.saksham.eventpulse.domain.model.College
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.NotificationType
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole

object SampleData {

    val sampleUser = UserProfile(
        uid = "user_lpu_student_01",
        fullName = "Saksham Sharma",
        email = "saksham.lpu@student.lpu.in",
        photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=400",
        primaryCollegeId = "col_lpu",
        primaryCollegeName = "Lovely Professional University",
        universityId = "col_lpu",
        universityName = "Lovely Professional University",
        followedCollegeIds = listOf("col_lpu"),
        followedCollegeNames = listOf("Lovely Professional University"),
        department = "Computer Science & Engineering",
        interests = listOf("Hackathons", "AI & Robotics", "Cultural Night", "Gaming", "Music"),
        role = UserRole.STUDENT
    )

    val sampleColleges = listOf(
        College("col_lpu", "Lovely Professional University", "LPU", "India"),
        College("col_iit_bombay", "IIT Bombay", "IITB", "India"),
        College("col_tech_uni", "Tech University", "TechUni", "USA"),
        College("col_stanford", "Stanford University", "Stanford", "USA"),
        College("col_mit", "Massachusetts Institute of Technology", "MIT", "USA"),
        College("col_cambridge", "University of Cambridge", "Cambridge", "UK"),
        College("col_iitd", "IIT Delhi", "IITD", "India")
    )

    val sampleClubs = listOf(
        Club("club_01", "LPU ACM Student Chapter", "The premier CS community at LPU.", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=300", null, "Technology", "col_lpu", 2400),
        Club("club_02", "IIT Bombay Robotics Society", "Building autonomous rovers & drones at IITB.", "https://images.unsplash.com/photo-1561557944-6e7860d1a7eb?auto=format&fit=crop&q=80&w=300", null, "Technology", "col_iit_bombay", 1890)
    )

    private val currentTime = System.currentTimeMillis()
    private val dayMillis = 86400000L

    val demoLpuOrganizers = listOf(
        UserProfile("org_lpu_real_01", "Prof. Rajesh Verma", "organizer.lpu@gmail.com", universityId = "col_lpu", universityName = "Lovely Professional University", department = "LPU CSE Department", role = UserRole.ORGANIZER),
        UserProfile("org_iitb_real_01", "Dr. Vikram Seth", "organizer.iitb@gmail.com", universityId = "col_iit_bombay", universityName = "IIT Bombay", department = "IIT Bombay CSE Society", role = UserRole.ORGANIZER)
    )

    val sampleEvents: List<Event> = listOf(
        // --- 15 REAL EVENTS FOR LOVELY PROFESSIONAL UNIVERSITY ---
        Event("ev_lpu_01", "LPU AI & Quantum Computing Summit '26", "Explore Generative AI, LLMs, and Quantum Algorithms with expert speakers and hands-on coding labs at LPU.", "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Block 34 Auditorium, LPU Campus", startTime = currentTime + 2 * dayMillis, endTime = currentTime + 2 * dayMillis + 28800000L, registrationDeadline = currentTime + 1 * dayMillis, capacity = 300, registrationCount = 142, price = 0.0, isFeatured = true),
        Event("ev_lpu_02", "LPU Robowars & Autonomous Rover Championship", "Watch high-octane combat robots and autonomous rovers compete in the LPU Arena.", "https://images.unsplash.com/photo-1561557944-6e7860d1a7eb?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Robotics Arena, LPU Block 38", startTime = currentTime + 3 * dayMillis, endTime = currentTime + 3 * dayMillis + 32400000L, registrationDeadline = currentTime + 2 * dayMillis, capacity = 250, registrationCount = 198, price = 0.0, isFeatured = true),
        Event("ev_lpu_03", "LPU Cloud Native & Kubernetes Bootcamp", "Learn Docker containerization, Kubernetes orchestration, and cloud architecture.", "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000", EventCategory.WORKSHOP, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Computer Lab 402, LPU Block 32", startTime = currentTime + 4 * dayMillis, endTime = currentTime + 4 * dayMillis + 21600000L, registrationDeadline = currentTime + 3 * dayMillis, capacity = 100, registrationCount = 85, price = 0.0),
        Event("ev_lpu_04", "LPU CyberHack CTF Defense 2026", "A 12-hour Capture-The-Flag cybersecurity competition testing binary exploitation and web security.", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Cyber Security Center, LPU Block 34", startTime = currentTime + 5 * dayMillis, endTime = currentTime + 5 * dayMillis + 43200000L, registrationDeadline = currentTime + 4 * dayMillis, capacity = 150, registrationCount = 110, price = 0.0),
        Event("ev_lpu_05", "LPU FullStack Web Dev Sprint", "Build responsive web applications using React, Node.js, and modern CSS frameworks.", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&q=80&w=1000", EventCategory.WORKSHOP, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Lab 105, LPU Block 32", startTime = currentTime + 6 * dayMillis, endTime = currentTime + 6 * dayMillis + 25200000L, registrationDeadline = currentTime + 5 * dayMillis, capacity = 120, registrationCount = 92, price = 0.0),
        Event("ev_lpu_06", "LPU GameJam 2026: 48-Hr Game Build", "Design and program playable indie games using Unity or Unreal Engine in 48 hours.", "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&q=80&w=1000", EventCategory.GAMING, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Design Studio, LPU Block 36", startTime = currentTime + 7 * dayMillis, endTime = currentTime + 9 * dayMillis, registrationDeadline = currentTime + 6 * dayMillis, capacity = 200, registrationCount = 160, price = 0.0, isFeatured = true),
        Event("ev_lpu_07", "LPU Android & Jetpack Compose Workshop", "Master modern declarative UI design and coroutine-based architecture on Android.", "https://images.unsplash.com/photo-1607252650355-f7fd0460ccdb?auto=format&fit=crop&q=80&w=1000", EventCategory.WORKSHOP, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Seminar Hall 2, LPU Block 34", startTime = currentTime + 8 * dayMillis, endTime = currentTime + 8 * dayMillis + 18000000L, registrationDeadline = currentTime + 7 * dayMillis, capacity = 100, registrationCount = 78, price = 0.0),
        Event("ev_lpu_08", "LPU Data Science & Analytics Masterclass", "Hands-on data modeling, Pandas analytics, and predictive ML models.", "https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&q=80&w=1000", EventCategory.ACADEMIC, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Data Analytics Hub, LPU Block 32", startTime = currentTime + 9 * dayMillis, endTime = currentTime + 9 * dayMillis + 21600000L, registrationDeadline = currentTime + 8 * dayMillis, capacity = 120, registrationCount = 105, price = 0.0),
        Event("ev_lpu_09", "LPU Algorithmic Coding Cup 2026", "Test your data structures and competitive programming skills against top student coders.", "https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Computing Hub, LPU Block 32", startTime = currentTime + 10 * dayMillis, endTime = currentTime + 10 * dayMillis + 14400000L, registrationDeadline = currentTime + 9 * dayMillis, capacity = 400, registrationCount = 310, price = 0.0),
        Event("ev_lpu_10", "LPU Annual Cultural Fest: Tarang 2026", "A mega celebration of music, theatre, fashion shows, food stalls, and celebrity night performances!", "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000", EventCategory.CULTURAL, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Unipolis Grand Stage, LPU Campus", startTime = currentTime + 12 * dayMillis, endTime = currentTime + 14 * dayMillis, registrationDeadline = currentTime + 11 * dayMillis, capacity = 2000, registrationCount = 1650, price = 0.0, isFeatured = true),
        Event("ev_lpu_11", "LPU Battle of the Campus Bands", "Indie, Rock, and Fusion campus bands compete live for the grand trophy and recording contract.", "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=1000", EventCategory.MUSIC, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Open Air Theatre, LPU Campus", startTime = currentTime + 15 * dayMillis, endTime = currentTime + 15 * dayMillis + 28800000L, registrationDeadline = currentTime + 14 * dayMillis, capacity = 600, registrationCount = 490, price = 0.0),
        Event("ev_lpu_12", "LPU Premier League T20 Cricket Tournament", "Inter-college T20 cricket tournament with day-night matches under stadium floodlights.", "https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&q=80&w=1000", EventCategory.SPORTS, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "LPU Sports Stadium", startTime = currentTime + 18 * dayMillis, endTime = currentTime + 22 * dayMillis, registrationDeadline = currentTime + 17 * dayMillis, capacity = 800, registrationCount = 620, price = 0.0),
        Event("ev_lpu_13", "LPU Global Youth Entrepreneurship Summit", "Connect with venture capitalists, startup mentors, and successful alumni founders.", "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&q=80&w=1000", EventCategory.BUSINESS, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Management Auditorium, LPU Block 14", startTime = currentTime + 23 * dayMillis, endTime = currentTime + 23 * dayMillis + 28800000L, registrationDeadline = currentTime + 22 * dayMillis, capacity = 250, registrationCount = 180, price = 0.0, isFeatured = true),
        Event("ev_lpu_14", "LPU Inter-Hostel Esports LAN Championship", "Battle Royale and Valorant tournament with live shoutcasting and gaming gear prizes.", "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&q=80&w=1000", EventCategory.GAMING, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Gaming Hub, LPU Student Center", startTime = currentTime + 25 * dayMillis, endTime = currentTime + 25 * dayMillis + 32400000L, registrationDeadline = currentTime + 24 * dayMillis, capacity = 250, registrationCount = 210, price = 0.0, isFeatured = true),
        Event("ev_lpu_15", "LPU Placement & Career Leadership Conclave", "Keynote talks, resume reviews, and mock interview prep with top corporate recruiters.", "https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&q=80&w=1000", EventCategory.CAREER, "org_lpu_real_01", "Prof. Rajesh Verma", universityId = "col_lpu", universityName = "Lovely Professional University", venue = "Block 34 Auditorium, LPU Campus", startTime = currentTime + 28 * dayMillis, endTime = currentTime + 28 * dayMillis + 28800000L, registrationDeadline = currentTime + 27 * dayMillis, capacity = 400, registrationCount = 310, price = 0.0, isFeatured = true),

        // --- 15 REAL EVENTS FOR IIT BOMBAY ---
        Event("ev_iitb_01", "IIT Bombay Techfest 2026 Flagship Hackathon", "Asia’s largest science and technology festival hackathon! Build deep tech solutions in AI, Robotics, and Green Energy.", "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Convocation Hall, IIT Bombay Campus", startTime = currentTime + 2 * dayMillis, endTime = currentTime + 4 * dayMillis, registrationDeadline = currentTime + 1 * dayMillis, capacity = 500, registrationCount = 380, price = 0.0, isFeatured = true),
        Event("ev_iitb_02", "IIT Bombay Mood Indigo Cultural Fest", "Asia’s biggest college cultural festival featuring concerts, classical dance, pro-nights, and international artists.", "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&q=80&w=1000", EventCategory.CULTURAL, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Gymkhana Grounds, IIT Bombay", startTime = currentTime + 5 * dayMillis, endTime = currentTime + 8 * dayMillis, registrationDeadline = currentTime + 4 * dayMillis, capacity = 3000, registrationCount = 2400, price = 0.0, isFeatured = true),
        Event("ev_iitb_03", "IIT Bombay E-Cell Eureka! Startup Pitch", "Pitch your business prototype to top Indian angel investors and venture capital firms for ₹10 Lakhs seed funding.", "https://images.unsplash.com/photo-1559136555-9303baea8ebd?auto=format&fit=crop&q=80&w=1000", EventCategory.BUSINESS, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "SOM Auditorium, IIT Bombay", startTime = currentTime + 6 * dayMillis, endTime = currentTime + 6 * dayMillis + 28800000L, registrationDeadline = currentTime + 5 * dayMillis, capacity = 300, registrationCount = 215, price = 0.0, isFeatured = true),
        Event("ev_iitb_04", "IIT Bombay Quantum Computing & Physics Workshop", "Quantum circuits, Qiskit programming, and qubit manipulation with IIT Bombay physics professors.", "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000", EventCategory.WORKSHOP, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Physics Department Hall, IIT Bombay", startTime = currentTime + 7 * dayMillis, endTime = currentTime + 7 * dayMillis + 21600000L, registrationDeadline = currentTime + 6 * dayMillis, capacity = 150, registrationCount = 130, price = 0.0),
        Event("ev_iitb_05", "IIT Bombay Machine Learning & Computer Vision Sprint", "Build real-time PyTorch object detection models and autonomous vision pipelines.", "https://images.unsplash.com/photo-1555949963-ff9fe0c870eb?auto=format&fit=crop&q=80&w=1000", EventCategory.WORKSHOP, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "KReSIT Computer Lab, IIT Bombay", startTime = currentTime + 9 * dayMillis, endTime = currentTime + 9 * dayMillis + 25200000L, registrationDeadline = currentTime + 8 * dayMillis, capacity = 120, registrationCount = 110, price = 0.0),
        Event("ev_iitb_06", "IIT Bombay Robocon & Humanoid Drone Challenge", "Autonomous humanoid robotics competition and drone obstacle race.", "https://images.unsplash.com/photo-1508614589041-895b88991e3e?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Mechanical Engineering Arena, IIT Bombay", startTime = currentTime + 11 * dayMillis, endTime = currentTime + 11 * dayMillis + 32400000L, registrationDeadline = currentTime + 10 * dayMillis, capacity = 250, registrationCount = 200, price = 0.0, isFeatured = true),
        Event("ev_iitb_07", "IIT Bombay Competitive Coding Grand Prix", "Solve complex algorithmic tasks under strict execution constraints.", "https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "FCSE Computer Lab, IIT Bombay", startTime = currentTime + 13 * dayMillis, endTime = currentTime + 13 * dayMillis + 18000000L, registrationDeadline = currentTime + 12 * dayMillis, capacity = 300, registrationCount = 270, price = 0.0),
        Event("ev_iitb_08", "IIT Bombay Blockchain & ZK-Proofs Symposium", "Zero-knowledge proofs, Layer-2 scaling solutions, and Ethereum smart contract security.", "https://images.unsplash.com/photo-1639762681485-074b7f938ba0?auto=format&fit=crop&q=80&w=1000", EventCategory.TECHNOLOGY, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Kanwal Rekhi Building, IIT Bombay", startTime = currentTime + 15 * dayMillis, endTime = currentTime + 15 * dayMillis + 21600000L, registrationDeadline = currentTime + 14 * dayMillis, capacity = 180, registrationCount = 145, price = 0.0),
        Event("ev_iitb_09", "IIT Bombay Inter-IIT Sports Meet Qualifying Round", "Basketball, Football, and Swimming trials for the national Inter-IIT championship.", "https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&q=80&w=1000", EventCategory.SPORTS, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "IIT Bombay Sports Complex", startTime = currentTime + 17 * dayMillis, endTime = currentTime + 20 * dayMillis, registrationDeadline = currentTime + 16 * dayMillis, capacity = 600, registrationCount = 480, price = 0.0),
        Event("ev_iitb_10", "IIT Bombay Live Symphony & Music Night", "Classical instrumentation, rock fusion bands, and acoustic jam sessions.", "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&q=80&w=1000", EventCategory.MUSIC, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Open Air Theatre, IIT Bombay", startTime = currentTime + 21 * dayMillis, endTime = currentTime + 21 * dayMillis + 28800000L, registrationDeadline = currentTime + 20 * dayMillis, capacity = 800, registrationCount = 690, price = 0.0, isFeatured = true),
        Event("ev_iitb_11", "IIT Bombay Inter-College Gaming League", "CS2 and Valorant LAN tournament broadcast live on Twitch.", "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&q=80&w=1000", EventCategory.GAMING, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Hostel 12 Common Room, IIT Bombay", startTime = currentTime + 22 * dayMillis, endTime = currentTime + 23 * dayMillis, registrationDeadline = currentTime + 21 * dayMillis, capacity = 200, registrationCount = 180, price = 0.0),
        Event("ev_iitb_12", "IIT Bombay National Parliamentary Debate", "Debate pressing socio-economic policies, technology regulation, and international security.", "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&q=80&w=1000", EventCategory.ACADEMIC, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Humanities Hall, IIT Bombay", startTime = currentTime + 24 * dayMillis, endTime = currentTime + 24 * dayMillis + 21600000L, registrationDeadline = currentTime + 23 * dayMillis, capacity = 150, registrationCount = 125, price = 0.0),
        Event("ev_iitb_13", "IIT Bombay Placement & Industry Connect 2026", "Interact with engineering leaders and HR directors from top global technology firms.", "https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&q=80&w=1000", EventCategory.CAREER, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Main Building Auditorium, IIT Bombay", startTime = currentTime + 26 * dayMillis, endTime = currentTime + 26 * dayMillis + 28800000L, registrationDeadline = currentTime + 25 * dayMillis, capacity = 500, registrationCount = 420, price = 0.0, isFeatured = true),
        Event("ev_iitb_14", "IIT Bombay Astronomy & Stargazing Night", "Observe Saturn’s rings and deep space nebulae using professional optical telescopes.", "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&q=80&w=1000", EventCategory.COMMUNITY, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "Physics Terrace Observatory, IIT Bombay", startTime = currentTime + 27 * dayMillis, endTime = currentTime + 27 * dayMillis + 14400000L, registrationDeadline = currentTime + 26 * dayMillis, capacity = 200, registrationCount = 175, price = 0.0),
        Event("ev_iitb_15", "IIT Bombay Photography & Short Film Expo", "Screening of student films and photography gallery exhibition.", "https://images.unsplash.com/photo-1452587925148-ce544e77e70d?auto=format&fit=crop&q=80&w=1000", EventCategory.CULTURAL, "org_iitb_real_01", "Dr. Vikram Seth", universityId = "col_iit_bombay", universityName = "IIT Bombay", venue = "IDC School of Design, IIT Bombay", startTime = currentTime + 29 * dayMillis, endTime = currentTime + 29 * dayMillis + 21600000L, registrationDeadline = currentTime + 28 * dayMillis, capacity = 200, registrationCount = 160, price = 0.0)
    )

    val sampleSavedEventIds = listOf("ev_lpu_01", "ev_lpu_06", "ev_iitb_01")

    val sampleRegistrations = listOf(
        EventRegistration(
            id = "reg_lpu_01",
            eventId = "ev_lpu_01",
            userId = "user_lpu_student_01",
            studentName = "Saksham Sharma",
            studentEmail = "saksham.lpu@student.lpu.in",
            registeredAt = currentTime - (1 * dayMillis),
            ticketCode = "EP-LPU-8821",
            status = RegistrationStatus.CONFIRMED,
            checkedIn = false
        )
    )

    val sampleNotifications = listOf(
        AppNotification(
            id = "notif_01",
            userId = "user_lpu_student_01",
            title = "Pass Confirmed! 🎟️",
            message = "Your registration for LPU AI & Quantum Computing Summit '26 is confirmed.",
            type = NotificationType.REGISTRATION,
            eventId = "ev_lpu_01",
            isRead = false,
            createdAt = currentTime - (1 * dayMillis)
        )
    )
}
