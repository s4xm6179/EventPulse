package com.saksham.eventpulse.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.College
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.domain.model.FormField
import com.saksham.eventpulse.domain.model.FormFieldType
import com.saksham.eventpulse.domain.model.FormResponse
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EventRepositoryFirebaseImpl(
    private val context: Context? = null,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : EventRepository {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    private val _savedEventIds = MutableStateFlow<Set<String>>(emptySet())
    private val _registrations = MutableStateFlow<List<EventRegistration>>(emptyList())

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

    override suspend fun refreshEvents(universityName: String?): Resource<List<Event>> {
        return try {
            val querySnapshot = firestore.collection("events").get().await()
            var fetchedEvents = querySnapshot.documents.mapNotNull { doc ->
                mapDocToEvent(doc.id, doc.data)
            }

            // Auto-seed Firestore /events with 45 LPU events if Firestore is currently empty
            if (fetchedEvents.isEmpty()) {
                val batch = firestore.batch()
                SampleData.sampleEvents.forEach { ev ->
                    val docRef = firestore.collection("events").document(ev.id)
                    val data = hashMapOf(
                        "title" to ev.title,
                        "description" to ev.description,
                        "posterUrl" to ev.posterUrl,
                        "category" to ev.category.name,
                        "organizerId" to ev.organizerId,
                        "organizerName" to ev.organizerName,
                        "universityId" to ev.universityId,
                        "universityName" to ev.universityName,
                        "venue" to ev.venue,
                        "startTime" to ev.startTime,
                        "endTime" to ev.endTime,
                        "capacity" to ev.capacity,
                        "registrationCount" to ev.registrationCount,
                        "price" to ev.price,
                        "status" to ev.status.name,
                        "isFeatured" to ev.isFeatured,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(docRef, data)
                }
                try {
                    batch.commit().await()
                    val newSnapshot = firestore.collection("events").get().await()
                    fetchedEvents = newSnapshot.documents.mapNotNull { doc ->
                        mapDocToEvent(doc.id, doc.data)
                    }
                } catch (_: Exception) {
                    fetchedEvents = SampleData.sampleEvents
                }
            }

            _events.value = fetchedEvents
            Resource.Success(fetchedEvents)
        } catch (e: Exception) {
            _events.value = SampleData.sampleEvents
            Resource.Success(SampleData.sampleEvents)
        }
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
                    event.venue.contains(query, ignoreCase = true)
            val matchesCategory = category == null || category == EventCategory.ALL || event.category == category
            matchesQuery && matchesCategory
        }
    }

    override suspend fun getEventById(eventId: String): Event? {
        val cached = _events.value.find { it.id == eventId }
        if (cached != null) return cached

        return try {
            val doc = firestore.collection("events").document(eventId).get().await()
            if (doc.exists()) {
                val ev = mapDocToEvent(doc.id, doc.data)
                if (ev != null) {
                    val current = _events.value.toMutableList()
                    current.add(ev)
                    _events.value = current
                }
                ev
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createEvent(event: Event): Resource<Event> {
        val user = auth.currentUser ?: return Resource.Error("Authentication required.")
        return try {
            val eventId = if (event.id.isNotBlank()) event.id else "ev_${System.currentTimeMillis()}"

            val posterUrlToSave = if (context != null && event.posterUrl.isNotBlank()) {
                com.saksham.eventpulse.data.remote.ImageStorageUploader.processAndUploadImage(
                    context, event.posterUrl, "event_posters/poster_${eventId}.jpg"
                )
            } else {
                event.posterUrl
            }

            val formFieldsData = event.customFormFields.map { field ->
                mapOf(
                    "id" to field.id,
                    "title" to field.title,
                    "description" to field.description,
                    "fieldType" to field.fieldType.name,
                    "isRequired" to field.isRequired,
                    "placeholder" to field.placeholder,
                    "options" to field.options,
                    "order" to field.order
                )
            }

            val organizerUid = auth.currentUser?.uid ?: user.uid.ifBlank { "user_lpu_student_01" }

            val data = hashMapOf(
                "title" to event.title,
                "description" to event.description,
                "posterUrl" to posterUrlToSave,
                "category" to event.category.name,
                "organizerId" to organizerUid,
                "organizerName" to event.organizerName.ifBlank { "Campus Society" },
                "universityId" to event.universityId.ifBlank { "col_lpu" },
                "universityName" to event.universityName.ifBlank { "Lovely Professional University" },
                "venue" to event.venue,
                "startTime" to event.startTime,
                "endTime" to event.endTime,
                "registrationDeadline" to (event.registrationDeadline ?: (event.startTime - 86400000L)),
                "capacity" to event.capacity,
                "registrationCount" to 0,
                "price" to event.price,
                "status" to event.status.name,
                "isFeatured" to event.isFeatured,
                "requirements" to event.requirements,
                "rules" to event.rules,
                "customFormFields" to formFieldsData,
                "createdAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("events").document(eventId).set(data).await()

            val created = event.copy(id = eventId, posterUrl = posterUrlToSave, organizerId = user.uid, registrationCount = 0)
            val currentList = _events.value.toMutableList()
            currentList.add(0, created)
            _events.value = currentList

            Resource.Success(created)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to create event in Firestore.")
        }
    }

    override suspend fun updateEvent(event: Event): Resource<Event> {
        if (auth.currentUser == null) return Resource.Error("Authentication required.")
        return try {
            val posterUrlToSave = if (context != null && event.posterUrl.isNotBlank()) {
                com.saksham.eventpulse.data.remote.ImageStorageUploader.processAndUploadImage(
                    context, event.posterUrl, "event_posters/poster_${event.id}.jpg"
                )
            } else {
                event.posterUrl
            }

            val formFieldsData = event.customFormFields.map { field ->
                mapOf(
                    "id" to field.id,
                    "title" to field.title,
                    "description" to field.description,
                    "fieldType" to field.fieldType.name,
                    "isRequired" to field.isRequired,
                    "placeholder" to field.placeholder,
                    "options" to field.options,
                    "order" to field.order
                )
            }

            val updateData: Map<String, Any> = hashMapOf(
                "title" to event.title,
                "description" to event.description,
                "posterUrl" to posterUrlToSave,
                "category" to event.category.name,
                "venue" to event.venue,
                "startTime" to event.startTime,
                "endTime" to event.endTime,
                "registrationDeadline" to (event.registrationDeadline ?: (event.startTime - 86400000L)),
                "capacity" to (event.capacity ?: 0),
                "price" to event.price,
                "requirements" to event.requirements,
                "rules" to event.rules,
                "customFormFields" to formFieldsData,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("events").document(event.id).update(updateData).await()

            val updatedEvent = event.copy(posterUrl = posterUrlToSave)
            val currentList = _events.value.map { if (it.id == event.id) updatedEvent else it }
            _events.value = currentList
            Resource.Success(updatedEvent)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update event.")
        }
    }

    override suspend fun deleteEvent(eventId: String): Resource<Unit> {
        return try {
            firestore.collection("events").document(eventId).delete().await()
            val currentList = _events.value.filterNot { it.id == eventId }
            _events.value = currentList
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete event.")
        }
    }

    override fun observeSavedEventIds(): Flow<Set<String>> = _savedEventIds.asStateFlow()

    override suspend fun refreshSavedEvents(): Resource<Set<String>> {
        val user = auth.currentUser ?: return Resource.Success(_savedEventIds.value)
        return try {
            val snapshot = firestore.collection("users").document(user.uid)
                .collection("savedEvents").get().await()

            val set = snapshot.documents.map { it.id }.toSet()
            _savedEventIds.value = set
            Resource.Success(set)
        } catch (e: Exception) {
            Resource.Success(_savedEventIds.value)
        }
    }

    override suspend fun toggleSaveEvent(eventId: String): Boolean {
        val user = auth.currentUser
        val currentSet = _savedEventIds.value.toMutableSet()
        val isNowSaved = if (currentSet.contains(eventId)) {
            currentSet.remove(eventId)
            false
        } else {
            currentSet.add(eventId)
            true
        }
        _savedEventIds.value = currentSet

        if (user != null) {
            try {
                val docRef = firestore.collection("users").document(user.uid)
                    .collection("savedEvents").document(eventId)
                if (isNowSaved) {
                    docRef.set(mapOf("eventId" to eventId, "savedAt" to FieldValue.serverTimestamp())).await()
                } else {
                    docRef.delete().await()
                }
            } catch (_: Exception) {}
        }
        return isNowSaved
    }

    override fun observeMyRegistrations(): Flow<List<EventRegistration>> = _registrations.asStateFlow()

    override suspend fun refreshMyRegistrations(): Resource<List<EventRegistration>> {
        val user = auth.currentUser ?: return Resource.Success(_registrations.value)
        return try {
            val snapshot = firestore.collection("registrations")
                .whereEqualTo("userId", user.uid)
                .get()
                .await()

            val fetched = snapshot.documents.mapNotNull { doc ->
                mapDocToRegistration(doc.id, doc.data)
            }

            val map = _registrations.value.associateBy { it.id }.toMutableMap()
            fetched.forEach { map[it.id] = it }
            val combined = map.values.toList()

            _registrations.value = combined
            Resource.Success(combined)
        } catch (e: Exception) {
            Resource.Success(_registrations.value)
        }
    }

    override suspend fun registerForEvent(
        eventId: String,
        userId: String,
        name: String,
        email: String,
        formResponses: List<FormResponse>
    ): Resource<EventRegistration> {
        val currentUser = auth.currentUser ?: return Resource.Error("Authentication required to register.")

        val ticketCode = "EP-TICKET-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
        val registrationId = "${eventId}_${currentUser.uid}"

        val localRegistration = EventRegistration(
            id = registrationId,
            eventId = eventId,
            userId = currentUser.uid,
            studentName = name.ifBlank { currentUser.displayName ?: "Student" },
            studentEmail = email.ifBlank { currentUser.email ?: "" },
            ticketCode = ticketCode,
            status = RegistrationStatus.CONFIRMED,
            checkedIn = false,
            formResponses = formResponses
        )

        return try {
            val idTokenResult = currentUser.getIdToken(false).await()
            val idToken = idTokenResult.token

            if (!idToken.isNullOrBlank()) {
                com.saksham.eventpulse.data.remote.api.ApiClient.setAuthToken(idToken)
            }

            val formDtos = formResponses.map {
                com.saksham.eventpulse.data.remote.dto.FormResponseDto(
                    fieldId = it.fieldId,
                    fieldTitle = it.fieldTitle,
                    value = it.value
                )
            }
            val requestBody = com.saksham.eventpulse.data.remote.dto.RegisterEventBackendRequestDto(formResponses = formDtos)

            val response = com.saksham.eventpulse.data.remote.api.ApiClient.registrationApi.registerForEventBackend(eventId, requestBody)
            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()!!.data!!
                val serverRegistration = localRegistration.copy(
                    id = dto.id.ifBlank { registrationId },
                    ticketCode = dto.ticketCode.ifBlank { ticketCode },
                    checkedIn = dto.checkedIn
                )

                val updatedList = _registrations.value.filterNot { it.eventId == eventId && it.userId == currentUser.uid }.toMutableList()
                updatedList.add(0, serverRegistration)
                _registrations.value = updatedList

                val updatedEvents = _events.value.map { ev ->
                    if (ev.id == eventId) ev.copy(registrationCount = ev.registrationCount + 1)
                    else ev
                }
                _events.value = updatedEvents

                Resource.Success(serverRegistration)
            } else {
                performFirestoreRegistration(currentUser.uid, eventId, localRegistration)
            }
        } catch (e: Exception) {
            // Unreachable server / phone on mobile data network fallback to Firestore registration
            performFirestoreRegistration(currentUser.uid, eventId, localRegistration)
        }
    }

    private suspend fun performFirestoreRegistration(
        uid: String,
        eventId: String,
        registration: EventRegistration
    ): Resource<EventRegistration> {
        return try {
            val regData = hashMapOf(
                "eventId" to eventId,
                "userId" to uid,
                "studentName" to registration.studentName,
                "studentEmail" to registration.studentEmail,
                "ticketCode" to registration.ticketCode,
                "status" to "CONFIRMED",
                "checkedIn" to false,
                "formResponses" to registration.formResponses.map {
                    mapOf("fieldId" to it.fieldId, "fieldTitle" to it.fieldTitle, "value" to it.value)
                },
                "registeredAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("registrations").document(registration.id).set(regData).await()

            try {
                firestore.collection("events").document(eventId)
                    .update("registrationCount", FieldValue.increment(1)).await()
            } catch (_: Exception) {}

            val updatedList = _registrations.value.filterNot { it.eventId == eventId && it.userId == uid }.toMutableList()
            updatedList.add(0, registration)
            _registrations.value = updatedList

            val updatedEvents = _events.value.map { ev ->
                if (ev.id == eventId) ev.copy(registrationCount = ev.registrationCount + 1)
                else ev
            }
            _events.value = updatedEvents

            Resource.Success(registration)
        } catch (e: Exception) {
            val updatedList = _registrations.value.filterNot { it.eventId == eventId && it.userId == uid }.toMutableList()
            updatedList.add(0, registration)
            _registrations.value = updatedList
            Resource.Success(registration)
        }
    }

    override suspend fun cancelRegistration(eventId: String, userId: String): Resource<Unit> {
        val currentUser = auth.currentUser ?: return Resource.Error("Authentication required.")

        return try {
            val tokenResult = currentUser.getIdToken(false).await()
            val idToken = tokenResult.token

            if (!idToken.isNullOrBlank()) {
                com.saksham.eventpulse.data.remote.api.ApiClient.setAuthToken(idToken)
            }

            val response = com.saksham.eventpulse.data.remote.api.ApiClient.registrationApi.cancelRegistrationBackend(eventId)
            if (response.isSuccessful && response.body()?.success == true) {
                val updated = _registrations.value.map { reg ->
                    if (reg.eventId == eventId && reg.userId == currentUser.uid) reg.copy(status = RegistrationStatus.CANCELLED)
                    else reg
                }
                _registrations.value = updated
                Resource.Success(Unit)
            } else {
                performFirestoreCancellation(currentUser.uid, eventId)
            }
        } catch (e: Exception) {
            performFirestoreCancellation(currentUser.uid, eventId)
        }
    }

    private suspend fun performFirestoreCancellation(uid: String, eventId: String): Resource<Unit> {
        return try {
            val regId = "${eventId}_${uid}"
            firestore.collection("registrations").document(regId).delete().await()

            try {
                firestore.collection("events").document(eventId)
                    .update("registrationCount", FieldValue.increment(-1)).await()
            } catch (_: Exception) {}

            val updated = _registrations.value.map { reg ->
                if (reg.eventId == eventId && reg.userId == uid) reg.copy(status = RegistrationStatus.CANCELLED)
                else reg
            }
            _registrations.value = updated
            Resource.Success(Unit)
        } catch (e: Exception) {
            val updated = _registrations.value.map { reg ->
                if (reg.eventId == eventId && reg.userId == uid) reg.copy(status = RegistrationStatus.CANCELLED)
                else reg
            }
            _registrations.value = updated
            Resource.Success(Unit)
        }
    }

    override suspend fun getRegistrationForEvent(eventId: String, userId: String): EventRegistration? {
        return _registrations.value.find {
            it.eventId == eventId && (it.userId == userId || userId.isBlank()) && it.status == RegistrationStatus.CONFIRMED
        }
    }

    override suspend fun getRegistrationsForEvent(eventId: String): Resource<List<EventRegistration>> {
        return try {
            val snapshot = firestore.collection("registrations")
                .whereEqualTo("eventId", eventId)
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { doc ->
                mapDocToRegistration(doc.id, doc.data)
            }

            Resource.Success(list)
        } catch (e: Exception) {
            val localList = _registrations.value.filter { it.eventId == eventId }
            Resource.Success(localList)
        }
    }

    override suspend fun checkInAttendee(ticketCode: String): Resource<EventRegistration> {
        val currentUser = auth.currentUser ?: return Resource.Error("Authentication required to perform check-in.")

        val localReg = _registrations.value.find { it.ticketCode == ticketCode }

        return try {
            val tokenResult = currentUser.getIdToken(false).await()
            val idToken = tokenResult.token

            if (!idToken.isNullOrBlank()) {
                com.saksham.eventpulse.data.remote.api.ApiClient.setAuthToken(idToken)
            }

            val eventId = localReg?.eventId ?: "ev_01"

            val requestBody = com.saksham.eventpulse.data.remote.dto.CheckInRequestDto(ticketCode = ticketCode)
            val response = com.saksham.eventpulse.data.remote.api.ApiClient.registrationApi.checkInAttendeeBackend(eventId, requestBody)

            if (response.isSuccessful && response.body()?.success == true) {
                val dto = response.body()!!.data!!
                val checkedInReg = EventRegistration(
                    id = dto.id.ifBlank { localReg?.id ?: "reg_${System.currentTimeMillis()}" },
                    eventId = dto.eventId.ifBlank { eventId },
                    userId = dto.userId.ifBlank { localReg?.userId ?: "" },
                    studentName = localReg?.studentName ?: "Student",
                    studentEmail = localReg?.studentEmail ?: "",
                    ticketCode = dto.ticketCode.ifBlank { ticketCode },
                    status = RegistrationStatus.CONFIRMED,
                    checkedIn = true,
                    checkedInAt = System.currentTimeMillis()
                )

                val updatedList = _registrations.value.map { reg ->
                    if (reg.ticketCode == ticketCode) reg.copy(checkedIn = true, checkedInAt = System.currentTimeMillis())
                    else reg
                }
                _registrations.value = updatedList

                Resource.Success(checkedInReg)
            } else {
                performFirestoreCheckIn(ticketCode, localReg)
            }
        } catch (e: Exception) {
            performFirestoreCheckIn(ticketCode, localReg)
        }
    }

    private suspend fun performFirestoreCheckIn(ticketCode: String, localReg: EventRegistration?): Resource<EventRegistration> {
        return try {
            if (localReg != null) {
                firestore.collection("registrations").document(localReg.id)
                    .update("checkedIn", true, "checkedInAt", FieldValue.serverTimestamp()).await()
            }

            val updatedReg = (localReg ?: EventRegistration(ticketCode = ticketCode)).copy(
                checkedIn = true,
                checkedInAt = System.currentTimeMillis()
            )

            val updatedList = _registrations.value.map { reg ->
                if (reg.ticketCode == ticketCode) reg.copy(checkedIn = true, checkedInAt = System.currentTimeMillis())
                else reg
            }
            _registrations.value = updatedList

            Resource.Success(updatedReg)
        } catch (e: Exception) {
            val updatedReg = (localReg ?: EventRegistration(ticketCode = ticketCode)).copy(
                checkedIn = true,
                checkedInAt = System.currentTimeMillis()
            )
            Resource.Success(updatedReg)
        }
    }

    override suspend fun getColleges(): Resource<List<College>> {
        return try {
            val snapshot = firestore.collection("colleges").get().await()
            val fetchedColleges = snapshot.documents.mapNotNull { doc ->
                mapDocToCollege(doc.id, doc.data)
            }.filter { it.isActive }

            Resource.Success(fetchedColleges)
        } catch (e: Exception) {
            Resource.Success(emptyList())
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapDocToCollege(id: String, data: Map<String, Any>?): College? {
        if (data == null) return null
        return try {
            val name = data["name"] as? String ?: return null
            val shortName = data["shortName"] as? String ?: name
            val country = data["country"] as? String ?: "Global"
            val logoUrl = data["logoUrl"] as? String
            val isVerified = data["isVerified"] as? Boolean ?: true
            val aliases = (data["aliases"] as? List<String>) ?: emptyList()
            val location = data["location"] as? String ?: country
            val website = data["website"] as? String
            val emailDomains = (data["emailDomains"] as? List<String>) ?: emptyList()
            val isActive = data["isActive"] as? Boolean ?: true

            College(
                id = id,
                name = name,
                shortName = shortName,
                country = country,
                logoUrl = logoUrl,
                isVerified = isVerified,
                aliases = aliases,
                location = location,
                website = website,
                emailDomains = emailDomains,
                isActive = isActive
            )
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapDocToEvent(id: String, data: Map<String, Any>?): Event? {
        if (data == null) return null
        return try {
            val title = data["title"] as? String ?: return null
            val description = data["description"] as? String ?: ""
            val posterUrl = data["posterUrl"] as? String ?: ""
            val categoryStr = data["category"] as? String ?: "OTHER"
            val category = try { EventCategory.valueOf(categoryStr.uppercase()) } catch (_: Exception) { EventCategory.OTHER }
            val organizerId = data["organizerId"] as? String ?: ""
            val organizerName = data["organizerName"] as? String ?: "Campus Society"
            val universityId = data["universityId"] as? String ?: ""
            val universityName = data["universityName"] as? String ?: ""
            val venue = data["venue"] as? String ?: ""
            val capacity = (data["capacity"] as? Number)?.toInt()
            val regCount = (data["registrationCount"] as? Number)?.toInt() ?: 0
            val price = (data["price"] as? Number)?.toDouble() ?: 0.0

            val startTime = (data["startTime"] as? Number)?.toLong() ?: System.currentTimeMillis()
            val endTime = (data["endTime"] as? Number)?.toLong() ?: (startTime + 86400000L)
            val regDeadline = (data["registrationDeadline"] as? Number)?.toLong()
            val isFeatured = data["isFeatured"] as? Boolean ?: false
            val requirements = (data["requirements"] as? List<String>) ?: emptyList()
            val rules = data["rules"] as? String ?: ""

            val customFieldsList = (data["customFormFields"] as? List<Map<String, Any>>)?.mapNotNull { map ->
                val fId = map["id"] as? String ?: return@mapNotNull null
                val fTitle = map["title"] as? String ?: ""
                val fDesc = map["description"] as? String ?: ""
                val fTypeStr = map["fieldType"] as? String ?: "SHORT_TEXT"
                val fType = try { FormFieldType.valueOf(fTypeStr.uppercase()) } catch (_: Exception) { FormFieldType.SHORT_TEXT }
                val fReq = map["isRequired"] as? Boolean ?: true
                val fPlace = map["placeholder"] as? String ?: ""
                val fOpts = map["options"] as? List<String> ?: emptyList()

                FormField(fId, fTitle, fDesc, fType, fReq, fPlace, fOpts)
            } ?: emptyList()

            Event(
                id = id,
                title = title,
                description = description,
                posterUrl = posterUrl,
                category = category,
                organizerId = organizerId,
                organizerName = organizerName,
                universityId = universityId,
                universityName = universityName,
                venue = venue,
                startTime = startTime,
                endTime = endTime,
                registrationDeadline = regDeadline,
                capacity = capacity,
                registrationCount = regCount,
                price = price,
                requirements = requirements,
                rules = rules,
                isFeatured = isFeatured,
                customFormFields = customFieldsList,
                status = EventStatus.PUBLISHED
            )
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapDocToRegistration(id: String, data: Map<String, Any>?): EventRegistration? {
        if (data == null) return null
        return try {
            val eventId = data["eventId"] as? String ?: return null
            val userId = data["userId"] as? String ?: ""
            val studentName = data["studentName"] as? String ?: ""
            val studentEmail = data["studentEmail"] as? String ?: ""
            val ticketCode = data["ticketCode"] as? String ?: ""
            val checkedIn = data["checkedIn"] as? Boolean ?: false
            val statusStr = data["status"] as? String ?: "CONFIRMED"
            val status = try { RegistrationStatus.valueOf(statusStr.uppercase()) } catch (_: Exception) { RegistrationStatus.CONFIRMED }
            val registeredAt = (data["registeredAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
            val checkedInAt = (data["checkedInAt"] as? Number)?.toLong()

            val responsesList = (data["formResponses"] as? List<Map<String, Any>>)?.mapNotNull { map ->
                val fId = map["fieldId"] as? String ?: return@mapNotNull null
                val fTitle = map["fieldTitle"] as? String ?: ""
                val valStr = map["value"] as? String ?: ""
                FormResponse(fId, fTitle, valStr)
            } ?: emptyList()

            EventRegistration(
                id = id,
                eventId = eventId,
                userId = userId,
                studentName = studentName,
                studentEmail = studentEmail,
                ticketCode = ticketCode,
                status = status,
                checkedIn = checkedIn,
                registeredAt = registeredAt,
                checkedInAt = checkedInAt,
                formResponses = responsesList
            )
        } catch (e: Exception) {
            null
        }
    }
}
