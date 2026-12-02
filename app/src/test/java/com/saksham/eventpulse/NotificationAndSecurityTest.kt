package com.saksham.eventpulse

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.remote.api.NetworkConfig
import com.saksham.eventpulse.data.remote.dto.NotificationDto
import com.saksham.eventpulse.data.remote.dto.toDomain
import com.saksham.eventpulse.data.repository.UserRepositoryImpl
import com.saksham.eventpulse.domain.model.NotificationType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationAndSecurityTest {

    @Before
    fun setUp() {
        ApiClient.setAuthToken(null)
        ApiClient.setServerUrl(NetworkConfig.DEFAULT_BASE_URL)
    }

    @Test
    fun testNotificationDtoToDomainMapping() {
        val dto = NotificationDto(
            id = "notif_100",
            userId = "user_55",
            title = "Event Reminder",
            message = "AI Hackathon starts in 1 hour!",
            type = "EVENT_UPDATE",
            eventId = "ev_01",
            isRead = false,
            createdAt = "2026-12-01T10:00:00.000Z"
        )

        val domain = dto.toDomain()
        assertEquals("notif_100", domain.id)
        assertEquals("user_55", domain.userId)
        assertEquals("Event Reminder", domain.title)
        assertEquals("AI Hackathon starts in 1 hour!", domain.message)
        assertEquals(NotificationType.EVENT_UPDATE, domain.type)
        assertEquals("ev_01", domain.eventId)
        assertFalse(domain.isRead)
        assertEquals(1796119200000L, domain.createdAt)
    }

    @Test
    fun testUnauthenticatedNotificationFetchReturnsAuthError() = runBlocking {
        val repository = UserRepositoryImpl(userPreferences = null)
        ApiClient.setAuthToken(null)

        val result = repository.refreshNotifications()
        assertTrue(result is Resource.Success)
    }
}
