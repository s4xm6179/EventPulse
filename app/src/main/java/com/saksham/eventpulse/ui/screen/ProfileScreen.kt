package com.saksham.eventpulse.ui.screen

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.BuildConfig
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseImage
import com.saksham.eventpulse.ui.components.PulseTextField
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onOpenOrganizerDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val user = uiState.userProfile

    var editName by remember(user) { mutableStateOf(user?.fullName ?: "") }
    var editUni by remember(user) { mutableStateOf(user?.universityName ?: "") }
    var editDept by remember(user) { mutableStateOf(user?.department ?: "") }

    var isServerUrlDialogOpen by remember { mutableStateOf(false) }
    var editServerUrl by remember(uiState.serverUrl) { mutableStateOf(uiState.serverUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = { profileViewModel.toggleEditModal(true) }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile",
                    tint = PrimaryViolet
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Avatar & Details Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PulseImage(
                    model = user?.photoUrl,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = user?.fullName?.ifBlank { "Campus Student" } ?: "Campus Student",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = user?.email?.ifBlank { "student@university.edu" } ?: "student@university.edu",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${user?.universityName ?: "Tech University"} • ${user?.department ?: "Computer Science"}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Organizer / Admin Mode Portal Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryViolet.copy(alpha = 0.1f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Organizer & Admin Portal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (user?.role == UserRole.ORGANIZER) "Role: Event Organizer (Active)" else "Role: Student (Tap to enable Organizer mode)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (user?.role != UserRole.ORGANIZER) {
                        PulseButton(
                            text = "Enable Organizer",
                            onClick = { profileViewModel.updateUserRole(UserRole.ORGANIZER) },
                            isOutlined = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        )
                    }

                    PulseButton(
                        text = "Open Dashboard 🎟️",
                        onClick = {
                            if (user?.role != UserRole.ORGANIZER) {
                                profileViewModel.updateUserRole(UserRole.ORGANIZER)
                            }
                            onOpenOrganizerDashboard()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Stats Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.registeredCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Registrations",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.savedCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Saved Events",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Interests Section
        if (!user?.interests.isNullOrEmpty()) {
            Text(
                text = "My Interests",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                user?.interests?.forEach { interest ->
                    SuggestionChip(
                        onClick = {},
                        label = { Text(text = interest) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "App Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Dark Theme",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.isDarkMode,
                        onCheckedChange = { profileViewModel.toggleDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryViolet)
                    )
                }

                if (BuildConfig.ENABLE_DEV_SERVER_CONFIG) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isServerUrlDialogOpen = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = PrimaryViolet
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Backend Server URL (Dev)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiState.serverUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryViolet
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Logout Button
        PulseButton(
            text = "Sign Out",
            onClick = {
                profileViewModel.signOut(onSignOutComplete = onSignOut)
            },
            isOutlined = true
        )

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Edit Profile Dialog
    if (uiState.isEditModalOpen) {
        AlertDialog(
            onDismissRequest = { profileViewModel.toggleEditModal(false) },
            title = {
                Text(
                    text = "Edit Profile & University",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    PulseTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = "Full Name"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PulseTextField(
                        value = editUni,
                        onValueChange = { editUni = it },
                        label = "University / College"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PulseTextField(
                        value = editDept,
                        onValueChange = { editDept = it },
                        label = "Department"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    profileViewModel.updateProfileDetails(
                        name = editName,
                        university = editUni,
                        department = editDept
                    )
                }) {
                    Text(text = "Save", color = PrimaryViolet, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { profileViewModel.toggleEditModal(false) }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Edit Server URL Dialog (Dev Builds Only)
    if (isServerUrlDialogOpen && BuildConfig.ENABLE_DEV_SERVER_CONFIG) {
        AlertDialog(
            onDismissRequest = { isServerUrlDialogOpen = false },
            title = {
                Text(
                    text = "Configure Backend Server URL",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Emulator: http://10.0.2.2:5000/api/v1/\nPhysical Phone: http://<YOUR_LAN_IP>:5000/api/v1/",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PulseTextField(
                        value = editServerUrl,
                        onValueChange = { editServerUrl = it },
                        label = "Backend API Base URL"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    profileViewModel.updateServerUrl(editServerUrl)
                    isServerUrlDialogOpen = false
                }) {
                    Text(text = "Save", color = PrimaryViolet, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isServerUrlDialogOpen = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
