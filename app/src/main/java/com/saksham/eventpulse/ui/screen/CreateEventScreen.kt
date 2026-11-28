package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.domain.model.NotificationType
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseTextField
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateEventScreen(
    eventRepository: EventRepository,
    userRepository: UserRepository,
    onBackClick: () -> Unit,
    onEventCreated: () -> Unit
) {
    val user by userRepository.observeCurrentUser().collectAsState(initial = com.saksham.eventpulse.data.sample.SampleData.sampleUser)
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EventCategory.TECHNOLOGY) }
    var venue by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var capacityText by remember { mutableStateOf("200") }
    var priceText by remember { mutableStateOf("0") }
    var posterUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000") }
    var requirements by remember { mutableStateOf("Bring valid student ID") }
    var rules by remember { mutableStateOf("Respect campus code of conduct") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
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
            Text(
                text = "Create New Event",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            PulseTextField(
                value = title,
                onValueChange = { title = it },
                label = "Event Title",
                placeholder = "e.g. AI Hackathon '26"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Event Category",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EventCategory.entries.filter { it != EventCategory.ALL }.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category.displayName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = venue,
                onValueChange = { venue = it },
                label = "Campus Venue / Location",
                placeholder = "e.g. Main Auditorium, Block C"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PulseTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it },
                    label = "Capacity (Seats)",
                    placeholder = "200",
                    modifier = Modifier.weight(1f)
                )

                PulseTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = "Price (₹ 0 for Free)",
                    placeholder = "0",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = description,
                onValueChange = { description = it },
                label = "Event Description",
                placeholder = "Explain what students will learn, experience or win...",
                singleLine = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = posterUrl,
                onValueChange = { posterUrl = it },
                label = "Poster Image URL",
                placeholder = "https://..."
            )

            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = requirements,
                onValueChange = { requirements = it },
                label = "Requirements (Comma separated)",
                placeholder = "Bring student ID, Bring laptop"
            )

            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = rules,
                onValueChange = { rules = it },
                label = "Rules & Code of Conduct",
                placeholder = "Standard event conduct applies"
            )

            Spacer(modifier = Modifier.height(28.dp))

            PulseButton(
                text = "Publish Campus Event 🚀",
                isLoading = isLoading,
                onClick = {
                    if (title.isBlank() || venue.isBlank() || description.isBlank()) {
                        errorMessage = "Please fill in title, venue and description."
                        return@PulseButton
                    }

                    isLoading = true
                    scope.launch {
                        val currentTime = System.currentTimeMillis()
                        val newEvent = Event(
                            title = title.trim(),
                            category = selectedCategory,
                            venue = venue.trim(),
                            description = description.trim(),
                            posterUrl = posterUrl.ifBlank { "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000" },
                            organizerName = user.fullName.ifBlank { "Campus Society" },
                            universityName = user.universityName,
                            capacity = capacityText.toIntOrNull() ?: 200,
                            price = priceText.toDoubleOrNull() ?: 0.0,
                            startTime = currentTime + 172800000L, // 2 days later
                            endTime = currentTime + 187200000L,
                            requirements = requirements.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            rules = rules.trim(),
                            status = EventStatus.PUBLISHED,
                            isFeatured = true
                        )

                        eventRepository.createEvent(newEvent)

                        userRepository.addNotification(
                            AppNotification(
                                id = "notif_${System.currentTimeMillis()}",
                                userId = user.uid,
                                title = "Event Published!",
                                message = "Your event '${newEvent.title}' is now live for ${newEvent.universityName} students.",
                                type = NotificationType.EVENT_UPDATE,
                                eventId = newEvent.id
                            )
                        )

                        isLoading = false
                        onEventCreated()
                    }
                }
            )

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}
