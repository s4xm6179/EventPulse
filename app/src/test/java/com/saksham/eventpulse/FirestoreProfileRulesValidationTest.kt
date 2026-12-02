package com.saksham.eventpulse

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirestoreProfileRulesValidationTest {

    // Simulation helper of Firestore Security Rules logic for /users/{userId}
    private fun evaluateProfileReadRule(authUid: String?, targetUserId: String): Boolean {
        if (authUid == null) return false // Unauthenticated denied
        return authUid == targetUserId    // Can read ONLY own profile
    }

    private fun evaluateProfileCreateRule(
        authUid: String?,
        targetUserId: String,
        payload: Map<String, Any?>
    ): Boolean {
        if (authUid == null || authUid != targetUserId) return false
        if (payload["uid"] != targetUserId) return false
        if (payload["role"] != "STUDENT") return false // FORCED STUDENT ROLE
        if (payload["accountStatus"] != "ACTIVE") return false

        val fullName = payload["fullName"] as? String ?: return false
        if (fullName.isEmpty()) return false

        val allowedKeys = setOf(
            "uid", "fullName", "email", "photoUrl", "universityId",
            "universityName", "department", "role", "accountStatus",
            "emailVerified", "createdAt", "updatedAt"
        )
        if (!allowedKeys.containsAll(payload.keys)) return false // Reject unexpected fields

        return true
    }

    private fun evaluateProfileUpdateRule(
        authUid: String?,
        targetUserId: String,
        existingPayload: Map<String, Any?>,
        updatedPayload: Map<String, Any?>
    ): Boolean {
        if (authUid == null || authUid != targetUserId) return false

        val forbiddenKeys = setOf("uid", "email", "role", "accountStatus", "emailVerified", "createdAt")
        for (key in forbiddenKeys) {
            if (existingPayload[key] != updatedPayload[key]) return false // Cannot mutate forbidden fields
        }

        val allowedKeys = setOf(
            "uid", "fullName", "email", "photoUrl", "universityId",
            "universityName", "department", "role", "accountStatus",
            "emailVerified", "createdAt", "updatedAt"
        )
        if (!allowedKeys.containsAll(updatedPayload.keys)) return false // Reject unexpected fields

        return true
    }

    @Test
    fun testUnauthenticatedAccessDenied() {
        assertFalse(evaluateProfileReadRule(authUid = null, targetUserId = "user_123"))
        assertFalse(evaluateProfileCreateRule(authUid = null, targetUserId = "user_123", payload = emptyMap()))
    }

    @Test
    fun testUserCannotReadOtherUserProfile() {
        assertFalse(evaluateProfileReadRule(authUid = "user_123", targetUserId = "user_999"))
        assertTrue(evaluateProfileReadRule(authUid = "user_123", targetUserId = "user_123"))
    }

    @Test
    fun testRoleEscalationRejectedOnCreate() {
        val invalidPayload = mapOf(
            "uid" to "user_123",
            "fullName" to "Alex Morgan",
            "email" to "alex@univ.edu",
            "role" to "ADMIN", // REJECTED: Must be STUDENT
            "accountStatus" to "ACTIVE"
        )
        assertFalse(evaluateProfileCreateRule(authUid = "user_123", targetUserId = "user_123", payload = invalidPayload))
    }

    @Test
    fun testValidProfileCreateAccepted() {
        val validPayload = mapOf(
            "uid" to "user_123",
            "fullName" to "Alex Morgan",
            "email" to "alex@univ.edu",
            "photoUrl" to null,
            "universityId" to "",
            "universityName" to "Tech University",
            "department" to "Computer Science",
            "role" to "STUDENT",
            "accountStatus" to "ACTIVE",
            "emailVerified" to false,
            "createdAt" to System.currentTimeMillis(),
            "updatedAt" to System.currentTimeMillis()
        )
        assertTrue(evaluateProfileCreateRule(authUid = "user_123", targetUserId = "user_123", payload = validPayload))
    }

    @Test
    fun testRoleModificationRejectedOnUpdate() {
        val existing = mapOf("uid" to "user_123", "role" to "STUDENT", "accountStatus" to "ACTIVE", "fullName" to "Alex")
        val updated = mapOf("uid" to "user_123", "role" to "ORGANIZER", "accountStatus" to "ACTIVE", "fullName" to "Alex")

        assertFalse(evaluateProfileUpdateRule(authUid = "user_123", targetUserId = "user_123", existingPayload = existing, updatedPayload = updated))
    }

    @Test
    fun testApprovedFieldsUpdateAccepted() {
        val existing = mapOf("uid" to "user_123", "email" to "alex@univ.edu", "role" to "STUDENT", "accountStatus" to "ACTIVE", "emailVerified" to false, "createdAt" to 100L, "fullName" to "Alex")
        val updated = mapOf("uid" to "user_123", "email" to "alex@univ.edu", "role" to "STUDENT", "accountStatus" to "ACTIVE", "emailVerified" to false, "createdAt" to 100L, "fullName" to "Alex Morgan", "universityName" to "MIT")

        assertTrue(evaluateProfileUpdateRule(authUid = "user_123", targetUserId = "user_123", existingPayload = existing, updatedPayload = updated))
    }

    @Test
    fun testUnexpectedFieldRejected() {
        val existing = mapOf("uid" to "user_123", "email" to "alex@univ.edu", "role" to "STUDENT", "accountStatus" to "ACTIVE", "emailVerified" to false, "createdAt" to 100L, "fullName" to "Alex")
        val updated = mapOf("uid" to "user_123", "email" to "alex@univ.edu", "role" to "STUDENT", "accountStatus" to "ACTIVE", "emailVerified" to false, "createdAt" to 100L, "fullName" to "Alex", "maliciousAdminPermission" to true)

        assertFalse(evaluateProfileUpdateRule(authUid = "user_123", targetUserId = "user_123", existingPayload = existing, updatedPayload = updated))
    }
}
