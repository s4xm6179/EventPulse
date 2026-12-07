package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import com.saksham.eventpulse.ui.components.CategoryBadge
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseImage
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import kotlinx.coroutines.launch

@Composable
fun OrganizerDashboardScreen(
    eventRepository: EventRepository,
    userRepository: UserRepository,
    onBackClick: () -> Unit,
    onCreateEventClick: () -> Unit,
    onViewAttendeesClick: (String) -> Unit
) {
    val events by eventRepository.observeEvents().collectAsState(initial = emptyList())
    val user by userRepository.observeCurrentUser().collectAsState(initial = UserProfile())
    val scope = rememberCoroutineScope()
    var eventToDelete by remember { mutableStateOf<Event?>(null) }

    LaunchedEffect(Unit) {
        eventRepository.refreshEvents()
    }

    // Role Security Guard: Student State with option to switch to Organizer Mode
    if (user.uid.isNotBlank() && user.role == UserRole.STUDENT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Organizer Portal",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            EmptyState(
                title = "Organizer Mode Off",
                subtitle = "Your account (${user.email}) is currently in Student mode. Tap below to switch to Organizer Mode and start publishing events for ${user.universityName.ifBlank { "your campus" }}!",
                icon = Icons.Default.Lock,
                actionButton = {
                    PulseButton(
                        text = "Switch to Organizer Mode 🎟️",
                        onClick = {
                            scope.launch {
                                userRepository.setUserSession(
                                    name = user.fullName,
                                    email = user.email,
                                    university = user.universityName,
                                    department = user.department ?: "",
                                    role = UserRole.ORGANIZER
                                )
                            }
                        }
                    )
                }
            )
        }
        return
    }

    // Filter events for this organizer
    val myEvents = events.filter {
        it.organizerId == user.uid ||
                (it.organizerId.isBlank() && it.universityName.equals(user.universityName, ignoreCase = true)) ||
                user.role == UserRole.ADMIN
    }

    val totalEvents = myEvents.size
    val publishedEvents = myEvents.count { it.status == EventStatus.PUBLISHED }
    val totalRegistrations = myEvents.sumOf { it.registrationCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Organizer Portal",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${user.fullName.ifBlank { "Organizer" }} • ${user.universityName.ifBlank { "Campus" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PulseButton(
                text = "+ Create",
                onClick = onCreateEventClick,
                modifier = Modifier.width(110.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Stat Cards Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = PrimaryViolet
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = totalEvents.toString(),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "$publishedEvents Published",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = PrimaryViolet
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = totalRegistrations.toString(),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Total Registrations",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Managed Campus Events",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            if (myEvents.isEmpty()) {
                item {
                    EmptyState(
                        title = "No Events Created Yet",
                        subtitle = "Tap '+ Create' at the top to publish your first campus event for ${user.universityName.ifBlank { "students" }}!",
                        actionButton = {
                            PulseButton(
                                text = "+ Create Event",
                                onClick = onCreateEventClick
                            )
                        }
                    )
                }
            } else {
                // Events List
                items(myEvents) { event ->
                    OrganizerEventCard(
                        event = event,
                        onViewAttendees = { onViewAttendeesClick(event.id) },
                        onDeleteEvent = { eventToDelete = event }
                    )
                }
            }
        }

        if (eventToDelete != null) {
            val ev = eventToDelete!!
            AlertDialog(
                onDismissRequest = { eventToDelete = null },
                title = { Text("Delete Event?") },
                text = { Text("Are you sure you want to delete '${ev.title}'? This action cannot be undone.") },
                confirmButton = {
                    PulseButton(
                        text = "Delete",
                        onClick = {
                            scope.launch {
                                eventRepository.deleteEvent(ev.id)
                                eventRepository.refreshEvents()
                                eventToDelete = null
                            }
                        },
                        modifier = Modifier.width(100.dp)
                    )
                },
                dismissButton = {
                    TextButton(onClick = { eventToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun OrganizerEventCard(
    event: Event,
    onViewAttendees: () -> Unit,
    onDeleteEvent: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    PulseImage(
                        model = event.posterUrl,
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    CategoryBadge(category = event.category)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${event.registrationCount} / ${event.capacity ?: "∞"} Registered",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryViolet
                    )
                }

                IconButton(onClick = onDeleteEvent) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Event", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PulseButton(
                text = "View Attendees & Check-In 🎟️",
                onClick = onViewAttendees,
                isOutlined = true,
                modifier = Modifier.height(44.dp)
            )
        }
    }
}
