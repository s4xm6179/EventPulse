package com.saksham.eventpulse.ui.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.core.DateUtils
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventStatus
import com.saksham.eventpulse.domain.model.FormField
import com.saksham.eventpulse.domain.model.FormFieldType
import com.saksham.eventpulse.domain.model.NotificationType
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseImage
import com.saksham.eventpulse.ui.components.PulseTextField
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import kotlinx.coroutines.launch
import java.util.Calendar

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
    val context = androidx.compose.ui.platform.LocalContext.current

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EventCategory.TECHNOLOGY) }
    var venue by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var capacityText by remember { mutableStateOf("200") }
    var priceText by remember { mutableStateOf("0") }
    var posterUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000") }
    var requirements by remember { mutableStateOf("Bring valid student ID") }
    var rules by remember { mutableStateOf("Respect campus code of conduct") }

    // Start and End Timing State (supports single and multi-day events)
    var startTimeMillis by remember { mutableStateOf(System.currentTimeMillis() + 86400000L) } // Tomorrow
    var endTimeMillis by remember { mutableStateOf(System.currentTimeMillis() + 86400000L + 14400000L) } // Tomorrow + 4 hours

    fun pickDateTime(initialMillis: Long, onDateTimeSelected: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        cal.set(Calendar.MINUTE, minute)
                        cal.set(Calendar.SECOND, 0)
                        onDateTimeSelected(cal.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val posterPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val compressedBytes = com.saksham.eventpulse.data.remote.ImageStorageUploader.compressUriToBytes(context, it)
            if (compressedBytes != null) {
                val base64 = android.util.Base64.encodeToString(compressedBytes, android.util.Base64.NO_WRAP)
                posterUrl = "data:image/jpeg;base64,$base64"
            } else {
                posterUrl = it.toString()
            }
        }
    }

    var customFormFields by remember {
        mutableStateOf(
            listOf(
                FormField("f_1", "T-Shirt Size / Food Preference", "Select your size & dietary preference", FormFieldType.SINGLE_CHOICE, true, "", listOf("Small", "Medium", "Large", "XL", "Vegetarian", "Non-Veg")),
                FormField("f_2", "GitHub Profile or Portfolio Link", "Link to your projects", FormFieldType.URL, false, "https://github.com/...", emptyList())
            )
        )
    }

    var newQuestionTitle by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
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

            // Start & End Date Time Picker Cards
            Text(
                text = "Event Schedule (Single & Multi-Day Support)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Start Date & Time
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            pickDateTime(startTimeMillis) { selected ->
                                startTimeMillis = selected
                                if (endTimeMillis <= startTimeMillis) {
                                    endTimeMillis = startTimeMillis + 14400000L // Default +4 hrs
                                }
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Start Date & Time", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = DateUtils.formatDate(startTimeMillis), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = DateUtils.formatTime(startTimeMillis), style = MaterialTheme.typography.bodySmall, color = PrimaryViolet)
                    }
                }

                // End Date & Time
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            pickDateTime(endTimeMillis) { selected ->
                                if (selected > startTimeMillis) {
                                    endTimeMillis = selected
                                } else {
                                    errorMessage = "End time must be after start time."
                                }
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "End Date & Time", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = DateUtils.formatDate(endTimeMillis), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = DateUtils.formatTime(endTimeMillis), style = MaterialTheme.typography.bodySmall, color = PrimaryViolet)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Poster Image Picker Card
            Text(
                text = "Event Poster Image",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable { posterPickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (posterUrl.isNotBlank()) {
                        PulseImage(
                            model = posterUrl,
                            contentDescription = "Event Poster Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .clip(CircleShape)
                                .background(PrimaryViolet)
                                .clickable { posterPickerLauncher.launch("image/*") }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Change Image",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = PrimaryViolet,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to choose poster photo from gallery 📷",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryViolet
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PulseTextField(
                value = posterUrl,
                onValueChange = { posterUrl = it },
                label = "Or enter Image URL",
                placeholder = "https://..."
            )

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

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "📋 Custom Registration Questions Builder",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryViolet
            )

            Spacer(modifier = Modifier.height(8.dp))

            customFormFields.forEachIndexed { index, field ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Q${index + 1}: ${field.title}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                customFormFields = customFormFields.filterIndexed { i, _ -> i != index }
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Question", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(text = "Type: ${field.fieldType.displayName} | Required: ${field.isRequired}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PulseTextField(
                    value = newQuestionTitle,
                    onValueChange = { newQuestionTitle = it },
                    label = "Add Custom Question Title",
                    placeholder = "e.g. Year of Study, Laptop Brand",
                    modifier = Modifier.weight(1f)
                )
                PulseButton(
                    text = "+ Add",
                    onClick = {
                        if (newQuestionTitle.isNotBlank()) {
                            val newField = FormField(
                                id = "f_${System.currentTimeMillis()}",
                                title = newQuestionTitle.trim(),
                                fieldType = FormFieldType.SHORT_TEXT,
                                isRequired = true
                            )
                            customFormFields = customFormFields + newField
                            newQuestionTitle = ""
                        }
                    },
                    modifier = Modifier.width(90.dp).height(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            PulseButton(
                text = "Publish Campus Event 🚀",
                isLoading = isLoading,
                onClick = {
                    val parsedCapacity = capacityText.toIntOrNull()
                    val parsedPrice = priceText.toDoubleOrNull()

                    if (title.isBlank() || venue.isBlank() || description.isBlank()) {
                        errorMessage = "Please fill in title, venue, and description."
                        return@PulseButton
                    }
                    if (parsedCapacity == null || parsedCapacity <= 0) {
                        errorMessage = "Capacity must be a positive number greater than zero."
                        return@PulseButton
                    }
                    if (parsedPrice == null || parsedPrice < 0.0) {
                        errorMessage = "Price cannot be negative."
                        return@PulseButton
                    }

                    if (endTimeMillis <= startTimeMillis) {
                        errorMessage = "Event end time must be after start time."
                        return@PulseButton
                    }

                    isLoading = true
                    scope.launch {
                        val organizerUniName = user.universityName.trim().ifBlank { user.primaryCollegeName.trim() }.ifBlank { "Lovely Professional University" }
                        val newEvent = Event(
                            title = title.trim(),
                            category = selectedCategory,
                            venue = venue.trim(),
                            description = description.trim(),
                            posterUrl = posterUrl.ifBlank { "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000" },
                            organizerName = user.fullName.ifBlank { "Campus Society" },
                            universityId = "",
                            universityName = organizerUniName,
                            capacity = parsedCapacity,
                            price = parsedPrice,
                            startTime = startTimeMillis,
                            endTime = endTimeMillis,
                            registrationDeadline = startTimeMillis - 86400000L,
                            requirements = requirements.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            rules = rules.trim(),
                            customFormFields = customFormFields,
                            status = EventStatus.PUBLISHED,
                            isFeatured = true
                        )

                        when (val result = eventRepository.createEvent(newEvent)) {
                            is Resource.Success -> {
                                val created = result.data!!
                                userRepository.addNotification(
                                    AppNotification(
                                        id = "notif_${System.currentTimeMillis()}",
                                        userId = user.uid,
                                        title = "Event Published!",
                                        message = "Your event '${created.title}' is now live for ${created.universityName} students.",
                                        type = NotificationType.EVENT_UPDATE,
                                        eventId = created.id
                                    )
                                )
                                isLoading = false
                                onEventCreated()
                            }
                            is Resource.Error -> {
                                isLoading = false
                                errorMessage = result.message ?: "Failed to create event."
                            }
                            is Resource.Loading -> {}
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}
