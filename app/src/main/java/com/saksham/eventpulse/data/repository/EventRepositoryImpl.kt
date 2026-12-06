package com.saksham.eventpulse.data.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.remote.dto.CheckInRequestDto
import com.saksham.eventpulse.data.remote.dto.CreateEventRequestDto
import com.saksham.eventpulse.data.remote.dto.RegisterEventRequestDto
import com.saksham.eventpulse.data.remote.dto.ToggleSaveRequestDto
import com.saksham.eventpulse.data.remote.dto.parseApiError
import com.saksham.eventpulse.data.remote.dto.toDomain
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID

fun formatEpochToIso(epochMillis: Long): String {
    val time = if (epochMillis <= 0L) System.currentTimeMillis() else epochMillis
    return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        java.time.Instant.ofEpochMilli(time).toString()
    } else {
        java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(java.util.Date(time))
    }
}

class EventRepositoryImpl : EventRepository {

    private val _events = MutableStateFlow<List<Event>>(SampleData.sampleEvents)
    private val _savedEventIds = MutableStateFlow<Set<String>>(SampleData.sampleSavedEventIds.toSet())
    private val _registrations = MutableStateFlow<List<EventRegistration>>(SampleData.sampleRegistrations.toList())

    override suspend fun refreshEvents(universityName: String?): Resource<List<Event>> {
        return try {
            val response = ApiClient.eventApi.getEvents(
                universityName = if (universityName.isNullOrBlank() || universityName == "All Universities") null else universityName
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val dtos = response.body()!!.data ?: emptyList()
                val domainEvents = dtos.map { it.toDomain() }
                _events.value = domainEvents
                Resource.Success(domainEvents)
            } else {
                val err = parseApiError(response)
                Resource.Error(err)
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load events from backend.")
        }
    }

    override suspend fun refreshSavedEvents(): Resource<Set<String>> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Success(_savedEventIds.value)
        }
        return try {
            val response = ApiClient.profileApi.getSavedEvents()
            if (response.isSuccessful && response.body()?.success == true) {
                val savedList = response.body()!!.data ?: emptyList()
                val set = savedList.toSet()
                _savedEventIds.value = set
                Resource.Success(set)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching saved events.")
        }
    }

    override suspend fun refreshMyRegistrations(): Resource<List<EventRegistration>> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Success(_registrations.value)
        }
        return try {
            val response = ApiClient.registrationApi.getMyRegistrations()
            if (response.isSuccessful && response.body()?.success == true) {
                val dtos = response.body()!!.data ?: emptyList()
                val domainRegistrations = dtos.map { it.toDomain() }
                _registrations.value = domainRegistrations

                // Sync embedded event details from backend registration payloads
                val embeddedEvents = dtos.mapNotNull { it.event?.toDomain() }
                if (embeddedEvents.isNotEmpty()) {
                    val currentMap = _events.value.associateBy { it.id }.toMutableMap()
                    embeddedEvents.forEach { ev -> currentMap[ev.id] = ev }
                    _events.value = currentMap.values.toList()
                }

                Resource.Success(domainRegistrations)
            } else {
                val err = parseApiError(response)
                Resource.Error(err)
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch registrations.")
        }
    }

    private fun isSameCollege(c1: String?, c2: String?): Boolean {
        val s1 = c1?.trim()?.lowercase().orEmpty()
        val s2 = c2?.trim()?.lowercase().orEmpty()
        if (s1.isBlank() || s2.isBlank()) return false
        if (s1 == s2) return true
        if (s1.contains(s2) || s2.contains(s1)) return true

        fun normalize(s: String): String {
            return s.replace("col_", "")
                .replace("_", " ")
                .replace("university", "")
                .replace("college", "")
                .replace("institute of technology", "")
                .trim()
        }

        val clean1 = normalize(s1)
        val clean2 = normalize(s2)
        if (clean1.isNotBlank() && clean2.isNotBlank()) {
            if (clean1 == clean2 || clean1.contains(clean2) || clean2.contains(clean1)) return true
        }

        val isLpu1 = s1 == "col_lpu" || s1 == "lpu" || s1.contains("lovely professional university")
        val isLpu2 = s2 == "col_lpu" || s2 == "lpu" || s2.contains("lovely professional university")
        if (isLpu1 && isLpu2) return true

        val isIitb1 = s1 == "col_iit_bombay" || s1 == "iitb" || s1.contains("iit bombay") || s1.contains("iitb")
        val isIitb2 = s2 == "col_iit_bombay" || s2 == "iitb" || s2.contains("iit bombay") || s2.contains("iitb")
        if (isIitb1 && isIitb2) return true

        return false
    }

    override fun observeEvents(universityName: String?): Flow<List<Event>> = _events.map { list ->
        val cleanFilter = universityName?.trim().orEmpty()
        if (cleanFilter.isBlank() || cleanFilter.equals("All Universities", ignoreCase = true)) {
            list
        } else {
            list.filter { event ->
                isSameCollege(event.universityId, cleanFilter) ||
                        isSameCollege(event.universityName, cleanFilter) ||
                        event.universityId.equals(cleanFilter, ignoreCase = true) ||
                        event.universityName.equals(cleanFilter, ignoreCase = true)
            }
        }
    }

    override fun observeFeaturedEvents(universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        list.filter { it.isFeatured }
    }

    override fun observeEventsByCategory(category: EventCategory, universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        if (category == EventCategory.ALL) list
        else list.filter { it.category == category }
    }

    override fun searchEvents(query: String, category: EventCategory?, universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        list.filter { event ->
            val matchesQuery = query.isBlank() ||
                    event.title.contains(query, ignoreCase = true) ||
                    event.organizerName.contains(query, ignoreCase = true) ||
                    event.venue.contains(query, ignoreCase = true) ||
                    event.tags.any { it.contains(query, ignoreCase = true) }
            val matchesCategory = category == null || category == EventCategory.ALL || event.category == category
            matchesQuery && matchesCategory
        }
    }

    override suspend fun getEventById(eventId: String): Event? {
        val cached = _events.value.find { it.id == eventId }
        if (cached != null) return cached

        return try {
            val response = ApiClient.eventApi.getEventById(eventId)
            if (response.isSuccessful && response.body()?.success == true) {
                val domainEvent = response.body()!!.data!!.toDomain()
                val current = _events.value.toMutableList()
                current.add(domainEvent)
                _events.value = current
                domainEvent
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createEvent(event: Event): Resource<Event> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to create event.")
        }

        return try {
            val request = CreateEventRequestDto(
                title = event.title,
                description = event.description,
                posterUrl = event.posterUrl,
                category = event.category.name,
                venue = event.venue,
                startTime = formatEpochToIso(event.startTime),
                endTime = formatEpochToIso(event.endTime),
                capacity = event.capacity,
                price = event.price,
                visibility = "COLLEGE_ONLY",
                requirements = event.requirements,
                rules = event.rules
            )
            val response = ApiClient.eventApi.createEvent(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val createdEvent = response.body()!!.data!!.toDomain()
                val currentList = _events.value.toMutableList()
                currentList.add(0, createdEvent)
                _events.value = currentList
                Resource.Success(createdEvent)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create event.")
        }
    }

    override suspend fun updateEvent(event: Event): Resource<Event> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to update event.")
        }

        return try {
            val request = CreateEventRequestDto(
                title = event.title,
                description = event.description,
                posterUrl = event.posterUrl,
                category = event.category.name,
                venue = event.venue,
                startTime = formatEpochToIso(event.startTime),
                endTime = formatEpochToIso(event.endTime),
                capacity = event.capacity,
                price = event.price,
                visibility = "COLLEGE_ONLY",
                requirements = event.requirements,
                rules = event.rules
            )
            val response = ApiClient.eventApi.updateEvent(event.id, request)
            if (response.isSuccessful && response.body()?.success == true) {
                val updated = response.body()!!.data!!.toDomain()
                val currentList = _events.value.map { if (it.id == event.id) updated else it }
                _events.value = currentList
                Resource.Success(updated)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update event.")
        }
    }

    override suspend fun deleteEvent(eventId: String): Resource<Unit> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to delete event.")
        }

        return try {
            val response = ApiClient.eventApi.deleteEvent(eventId)
            if (response.isSuccessful && response.body()?.success == true) {
                val currentList = _events.value.filterNot { it.id == eventId }
                _events.value = currentList
                Resource.Success(Unit)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete event.")
        }
    }

    override fun observeSavedEventIds(): Flow<Set<String>> = _savedEventIds.asStateFlow()

    override suspend fun toggleSaveEvent(eventId: String): Boolean {
        return try {
            val response = ApiClient.profileApi.toggleSaveEvent(ToggleSaveRequestDto(eventId))
            if (response.isSuccessful && response.body()?.success == true) {
                val isSaved = response.body()!!.data?.isSaved ?: false
                val currentSet = _savedEventIds.value.toMutableSet()
                if (isSaved) currentSet.add(eventId) else currentSet.remove(eventId)
                _savedEventIds.value = currentSet
                isSaved
            } else {
                toggleSaveLocal(eventId)
            }
        } catch (e: Exception) {
            toggleSaveLocal(eventId)
        }
    }

    private fun toggleSaveLocal(eventId: String): Boolean {
        val currentSet = _savedEventIds.value.toMutableSet()
        val isNowSaved = if (currentSet.contains(eventId)) {
            currentSet.remove(eventId)
            false
        } else {
            currentSet.add(eventId)
            true
        }
        _savedEventIds.value = currentSet
        return isNowSaved
    }

    override fun observeMyRegistrations(): Flow<List<EventRegistration>> = _registrations.asStateFlow()

    override suspend fun registerForEvent(
        eventId: String,
        userId: String,
        name: String,
        email: String,
        formResponses: List<com.saksham.eventpulse.domain.model.FormResponse>
    ): Resource<EventRegistration> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to register.")
        }

        return try {
            val response = ApiClient.registrationApi.registerForEvent(RegisterEventRequestDto(eventId))
            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()!!.data!!
                val newRegistration = dto.toDomain().copy(studentName = name, studentEmail = email)

                // Update local Flow list
                val updatedList = _registrations.value.filterNot { it.eventId == eventId && it.userId == userId }.toMutableList()
                updatedList.add(0, newRegistration)
                _registrations.value = updatedList

                // Refresh events to get updated registrationCount from PostgreSQL transaction
                refreshEvents()

                Resource.Success(newRegistration)
            } else {
                val errorMsg = parseApiError(response)
                Resource.Error(errorMsg)
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Registration failed.")
        }
    }

    override suspend fun cancelRegistration(eventId: String, userId: String): Resource<Unit> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to cancel registration.")
        }

        return try {
            val response = ApiClient.registrationApi.cancelRegistration(RegisterEventRequestDto(eventId))
            if (response.isSuccessful && response.body()?.success == true) {
                val updatedList = _registrations.value.map { reg ->
                    if (reg.eventId == eventId && (reg.userId == userId || userId.isBlank())) reg.copy(status = RegistrationStatus.CANCELLED)
                    else reg
                }
                _registrations.value = updatedList

                // Refresh events to update registrationCount from PostgreSQL
                refreshEvents()

                Resource.Success(Unit)
            } else {
                val errorMsg = parseApiError(response)
                Resource.Error(errorMsg)
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to cancel registration.")
        }
    }

    override suspend fun getRegistrationForEvent(eventId: String, userId: String): EventRegistration? {
        val activeLocal = _registrations.value.find {
            it.eventId == eventId && (it.userId == userId || userId.isBlank()) && it.status == RegistrationStatus.CONFIRMED
        }
        if (activeLocal != null) return activeLocal

        // If not found in local state flow, sync registrations from backend
        val token = ApiClient.getAuthToken()
        if (!token.isNullOrBlank()) {
            refreshMyRegistrations()
            return _registrations.value.find {
                it.eventId == eventId && (it.userId == userId || userId.isBlank()) && it.status == RegistrationStatus.CONFIRMED
            }
        }
        return null
    }

    override suspend fun getRegistrationsForEvent(eventId: String): Resource<List<EventRegistration>> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to view attendees.")
        }

        return try {
            val response = ApiClient.registrationApi.getEventAttendees(eventId)
            if (response.isSuccessful && response.body()?.success == true) {
                val dtos = response.body()!!.data ?: emptyList()
                val domainList = dtos.map { it.toDomain() }
                Resource.Success(domainList)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch event attendees.")
        }
    }

    override suspend fun checkInAttendee(ticketCode: String): Resource<EventRegistration> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Error("Authentication required to check in attendee.")
        }

        return try {
            val response = ApiClient.registrationApi.checkInAttendee(CheckInRequestDto(ticketCode))
            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()!!.data!!
                val domainReg = dto.toDomain()
                Resource.Success(domainReg)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Check-in failed.")
        }
    }

    override suspend fun getColleges(): Resource<List<com.saksham.eventpulse.domain.model.College>> {
        val sampleColleges = listOf(
            com.saksham.eventpulse.domain.model.College("col_tech_uni", "Tech University", "TechUni", "USA"),
            com.saksham.eventpulse.domain.model.College("col_stanford", "Stanford University", "Stanford", "USA"),
            com.saksham.eventpulse.domain.model.College("col_mit", "Massachusetts Institute of Technology", "MIT", "USA"),
            com.saksham.eventpulse.domain.model.College("col_cambridge", "University of Cambridge", "Cambridge", "UK"),
            com.saksham.eventpulse.domain.model.College("col_iitd", "IIT Delhi", "IITD", "India"),
            com.saksham.eventpulse.domain.model.College("col_oxford", "University of Oxford", "Oxford", "UK"),
            com.saksham.eventpulse.domain.model.College("col_nus", "National University of Singapore", "NUS", "Singapore")
        )
        return Resource.Success(sampleColleges)
    }
}
