package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.ui.components.CategoryChip
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.EventCard
import com.saksham.eventpulse.ui.components.EventCardSkeleton
import com.saksham.eventpulse.ui.components.FeaturedEventCard
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.PulseImage
import com.saksham.eventpulse.ui.components.SectionHeader
import com.saksham.eventpulse.ui.theme.PrimaryDarkViolet
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    onEventClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onSeeAllClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val universityName = uiState.currentUser?.universityName?.trim().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // User Greeting Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulseImage(
                model = uiState.currentUser?.photoUrl,
                contentDescription = "Profile Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onProfileClick() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (universityName.isNotBlank()) "🎓 $universityName" else "🎓 College Not Set",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryViolet,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = uiState.currentUser?.fullName?.ifBlank { "Student" } ?: "Student",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(onClick = onNotificationsClick) {
                if (uiState.unreadNotificationCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = PrimaryViolet) {
                                Text(text = uiState.unreadNotificationCount.toString())
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Hero Welcome Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .clickable { onSeeAllClick() },
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PrimaryViolet,
                                PrimaryDarkViolet
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "👋 Campus Discovery",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Icon(
                            imageVector = Icons.Default.CompassCalibration,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (universityName.isNotBlank()) "Explore ${universityName}'s Live Events" else "Discover Campus Experiences",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Hackathons, workshops, cultural fests & esports tournaments live on your campus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // College Empty Prompt Banner
        if (universityName.isBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { onProfileClick() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryViolet.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set Your College / University",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap to choose your campus and unlock your local college events!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category Chips Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(EventCategory.entries) { category ->
                CategoryChip(
                    category = category,
                    isSelected = uiState.selectedCategory == category,
                    onClick = { homeViewModel.onCategorySelected(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Featured Events Banner Carousel
        if (uiState.featuredEvents.isNotEmpty()) {
            SectionHeader(
                title = "Featured Experiences 🔥"
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.featuredEvents) { event ->
                    FeaturedEventCard(
                        event = event,
                        onEventClick = onEventClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Trending Events Vertical Section
        SectionHeader(
            title = if (universityName.isNotBlank()) "Campus Events ($universityName)" else "Campus Events",
            actionText = "See All",
            onActionClick = onSeeAllClick
        )

        if (uiState.isLoading) {
            repeat(3) {
                EventCardSkeleton()
            }
        } else if (uiState.trendingEvents.isEmpty()) {
            EmptyState(
                title = if (universityName.isBlank()) "No College Selected" else "No Events for $universityName",
                subtitle = if (universityName.isBlank())
                    "Please tap 'Profile' and set your college to view events."
                else
                    "No upcoming events matching '$universityName' were found. Try adjusting your search query or category filter!",
                actionButton = {
                    if (universityName.isBlank()) {
                        PulseButton(
                            text = "Set College in Profile",
                            onClick = onProfileClick
                        )
                    }
                }
            )
        } else {
            uiState.trendingEvents.forEach { event ->
                EventCard(
                    event = event,
                    onEventClick = onEventClick
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
