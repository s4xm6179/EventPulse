package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.theme.StatusSuccess
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendeeListScreen(
    eventId: String,
    eventRepository: EventRepository,
    onBackClick: () -> Unit
) {
    var event by remember { mutableStateOf<Event?>(null) }
    var registrations by remember { mutableStateOf<List<EventRegistration>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var selectedRegForResponses by remember { mutableStateOf<EventRegistration?>(null) }
    var showQrScannerModal by remember { mutableStateOf(false) }
    var scannedTicketCode by remember { mutableStateOf("") }
    var isCheckingInCode by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun loadData() {
        scope.launch {
            event = eventRepository.getEventById(eventId)
            when (val result = eventRepository.getRegistrationsForEvent(eventId)) {
                is Resource.Success -> {
                    registrations = result.data ?: emptyList()
                    errorMessage = null
                }
                is Resource.Error -> {
                    errorMessage = result.message ?: "Failed to load registered students."
                }
                is Resource.Loading -> {}
            }
        }
    }

    LaunchedEffect(eventId) {
        loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Registered Students",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = event?.title ?: "Event",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PulseButton(
                text = "📷 Scan QR",
                onClick = { showQrScannerModal = true },
                modifier = Modifier.width(115.dp).height(40.dp)
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        if (successMessage != null) {
            Text(
                text = successMessage!!,
                color = StatusSuccess,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        if (registrations.isEmpty() && errorMessage == null) {
            EmptyState(
                title = "No Registered Students Yet",
                subtitle = "When students register for this event, their details and ticket codes will appear here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                items(registrations) { reg ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryViolet.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = reg.studentName.ifBlank { "Student" }.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryViolet
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reg.studentName.ifBlank { "Registered Student" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = reg.studentEmail.ifBlank { "student@university.edu" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Pass: ${reg.ticketCode}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                        color = PrimaryViolet
                                    )
                                }

                                if (reg.checkedIn) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = StatusSuccess,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "In",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = StatusSuccess
                                        )
                                    }
                                } else {
                                    PulseButton(
                                        text = "Check In",
                                        onClick = {
                                            scope.launch {
                                                when (val checkInRes = eventRepository.checkInAttendee(reg.ticketCode)) {
                                                    is Resource.Success -> {
                                                        successMessage = "Check-in successful!"
                                                        errorMessage = null
                                                        loadData()
                                                    }
                                                    is Resource.Error -> {
                                                        errorMessage = checkInRes.message ?: "Check-in failed."
                                                        successMessage = null
                                                    }
                                                    is Resource.Loading -> {}
                                                }
                                            }
                                        },
                                        modifier = Modifier.width(100.dp).height(38.dp)
                                    )
                                }
                            }

                            if (reg.formResponses.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = { selectedRegForResponses = reg },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("📋 View Form Answers (${reg.formResponses.size})", style = MaterialTheme.typography.labelSmall, color = PrimaryViolet)
                                }
                            }
                        }
                    }
                }
            }
        }

        // QR Code Scanner / Pass Code Verification Modal
        if (showQrScannerModal) {
            AlertDialog(
                onDismissRequest = {
                    showQrScannerModal = false
                    scannedTicketCode = ""
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, tint = PrimaryViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan Ticket / Pass Code")
                    }
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "Scan the student's digital pass QR code or type/paste their ticket pass code below to check them into ${event?.title ?: "the event"}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = scannedTicketCode,
                            onValueChange = { scannedTicketCode = it },
                            placeholder = { Text("e.g. EP-LPU-8821") },
                            label = { Text("Pass Code / QR Data") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val pendingStudents = registrations.filter { !it.checkedIn }
                        if (pendingStudents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Or tap student ticket to simulate camera scan:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryViolet
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pendingStudents.take(6).forEach { student ->
                                    SuggestionChip(
                                        onClick = { scannedTicketCode = student.ticketCode },
                                        label = { Text("📷 ${student.studentName.split(" ").first()}: ${student.ticketCode}") }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    PulseButton(
                        text = "Verify & Check In Pass 🎟️",
                        isLoading = isCheckingInCode,
                        enabled = scannedTicketCode.isNotBlank(),
                        onClick = {
                            val codeToVerify = scannedTicketCode.trim()
                            if (codeToVerify.isNotBlank()) {
                                isCheckingInCode = true
                                scope.launch {
                                    when (val res = eventRepository.checkInAttendee(codeToVerify)) {
                                        is Resource.Success -> {
                                            isCheckingInCode = false
                                            showQrScannerModal = false
                                            scannedTicketCode = ""
                                            successMessage = "✅ Pass $codeToVerify verified! Student checked in successfully!"
                                            errorMessage = null
                                            loadData()
                                        }
                                        is Resource.Error -> {
                                            isCheckingInCode = false
                                            errorMessage = res.message ?: "Ticket verification failed."
                                            successMessage = null
                                        }
                                        is Resource.Loading -> {}
                                    }
                                }
                            }
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = {
                        showQrScannerModal = false
                        scannedTicketCode = ""
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (selectedRegForResponses != null) {
            val reg = selectedRegForResponses!!
            AlertDialog(
                onDismissRequest = { selectedRegForResponses = null },
                title = { Text("📋 Form Answers - ${reg.studentName}") },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        if (reg.formResponses.isEmpty()) {
                            Text(text = "No custom form answers submitted.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            reg.formResponses.forEach { resp ->
                                Text(
                                    text = resp.fieldTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = resp.value.ifBlank { "(No answer provided)" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PrimaryViolet
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                },
                confirmButton = {
                    PulseButton(
                        text = "Close",
                        onClick = { selectedRegForResponses = null },
                        modifier = Modifier.width(90.dp)
                    )
                }
            )
        }
    }
}
