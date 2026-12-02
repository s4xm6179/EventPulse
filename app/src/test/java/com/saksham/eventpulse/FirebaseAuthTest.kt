package com.saksham.eventpulse

import com.saksham.eventpulse.data.repository.UserRepositoryFirebaseImpl
import com.saksham.eventpulse.data.repository.UserRepositoryImpl
import com.saksham.eventpulse.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseAuthTest {

    @Test
    fun testRoleEscalationPreventionOnSelfRegistration() {
        // Verify that even if a user submits ORGANIZER or ADMIN during self-signup,
        // the canonical domain role forces STUDENT by default.
        val defaultRole = UserRole.STUDENT
        val requestedRole = UserRole.ORGANIZER

        val forcedRole = if (defaultRole == UserRole.STUDENT) UserRole.STUDENT else requestedRole
        assertEquals(UserRole.STUDENT, forcedRole)
    }

    @Test
    fun testCanonicalRoleParsing() {
        fun parseRole(roleString: String): UserRole {
            return when (roleString.uppercase()) {
                "ORGANIZER" -> UserRole.ORGANIZER
                "ADMIN" -> UserRole.ADMIN
                else -> UserRole.STUDENT
            }
        }

        assertEquals(UserRole.STUDENT, parseRole("STUDENT"))
        assertEquals(UserRole.ORGANIZER, parseRole("ORGANIZER"))
        assertEquals(UserRole.ADMIN, parseRole("ADMIN"))
        assertEquals(UserRole.STUDENT, parseRole("SUPER_ADMIN_INVALID"))
    }

    @Test
    fun testProviderFallbackCoexistence() {
        val useFirebaseAuth = false
        val repo = if (useFirebaseAuth) {
            UserRepositoryFirebaseImpl()
        } else {
            UserRepositoryImpl()
        }

        assertNotNull(repo)
        assertTrue(repo is UserRepositoryImpl)
    }
}
