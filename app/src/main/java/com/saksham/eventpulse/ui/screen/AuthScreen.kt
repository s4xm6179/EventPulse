package com.saksham.eventpulse.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saksham.eventpulse.BuildConfig
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseTextField
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Login, 1: Signup
    var isPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // App Logo & Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryViolet),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ElectricBolt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "EVENT PULSE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Campus Experience Platform",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Tabs: Sign In / Sign Up
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clip(CircleShape)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    if (selectedTab != 0) {
                        selectedTab = 0
                        authViewModel.resetForm()
                    }
                },
                text = {
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    if (selectedTab != 1) {
                        selectedTab = 1
                        authViewModel.resetForm()
                    }
                },
                text = {
                    Text(
                        text = "Sign Up",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Error message banner
        AnimatedVisibility(visible = uiState.errorMessage != null) {
            uiState.errorMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(14.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // Form Fields
        if (selectedTab == 1) {
            PulseTextField(
                value = uiState.fullName,
                onValueChange = { authViewModel.onFullNameChange(it) },
                label = "Full Name",
                placeholder = "e.g. Alex Morgan",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null)
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            PulseTextField(
                value = uiState.university,
                onValueChange = { authViewModel.onUniversityChange(it) },
                label = "University / College",
                placeholder = "e.g. Tech University, Stanford, MIT",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.School, contentDescription = null)
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Account Type",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = uiState.role == UserRole.STUDENT,
                    onClick = { authViewModel.onRoleChange(UserRole.STUDENT) },
                    label = { Text("Student") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                FilterChip(
                    selected = uiState.role == UserRole.ORGANIZER,
                    onClick = { authViewModel.onRoleChange(UserRole.ORGANIZER) },
                    label = { Text("Event Organizer") }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        PulseTextField(
            value = uiState.email,
            onValueChange = { authViewModel.onEmailChange(it) },
            label = "University Email",
            placeholder = "student@university.edu",
            leadingIcon = {
                Icon(imageVector = Icons.Default.Email, contentDescription = null)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        PulseTextField(
            value = uiState.password,
            onValueChange = { authViewModel.onPasswordChange(it) },
            label = "Password",
            placeholder = "••••••••",
            leadingIcon = {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null)
            },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password visibility"
                    )
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(32.dp))

        PulseButton(
            text = if (selectedTab == 0) "Sign In" else "Create Account",
            isLoading = uiState.isLoading,
            onClick = {
                if (selectedTab == 0) {
                    authViewModel.signIn(onSuccess = onAuthSuccess)
                } else {
                    authViewModel.signUp(onSuccess = onAuthSuccess)
                }
            }
        )

        if (BuildConfig.ENABLE_DEV_SERVER_CONFIG) {
            var showServerDialog by remember { mutableStateOf(false) }
            var tempServerUrl by remember { mutableStateOf(ApiClient.getServerUrl()) }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { showServerDialog = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "⚙️ Dev: Server URL (${ApiClient.getServerUrl()})",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryViolet
                )
            }

            if (showServerDialog) {
                AlertDialog(
                    onDismissRequest = { showServerDialog = false },
                    title = { Text("Configure Backend Server URL") },
                    text = {
                        Column {
                            Text(
                                text = "Enter laptop local LAN IP for physical device testing (e.g. http://192.168.x.x:5000/api/v1/) or emulator IP (http://10.0.2.2:5000/api/v1/).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            PulseTextField(
                                value = tempServerUrl,
                                onValueChange = { tempServerUrl = it },
                                label = "Base Server URL",
                                placeholder = "http://10.0.2.2:5000/api/v1/"
                            )
                        }
                    },
                    confirmButton = {
                        PulseButton(
                            text = "Save URL",
                            onClick = {
                                authViewModel.updateServerUrl(tempServerUrl)
                                showServerDialog = false
                            },
                            modifier = Modifier.width(110.dp)
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = { showServerDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
