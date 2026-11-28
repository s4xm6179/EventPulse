package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.EventCard
import com.saksham.eventpulse.ui.components.EventCardSkeleton
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.viewmodel.SavedEventsViewModel

@Composable
fun SavedEventsScreen(
    savedEventsViewModel: SavedEventsViewModel,
    onEventClick: (String) -> Unit,
    onExploreClick: () -> Unit
) {
    val uiState by savedEventsViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = "Saved Events",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
        )

        if (uiState.isLoading) {
            LazyColumn {
                items(3) {
                    EventCardSkeleton()
                }
            }
        } else if (uiState.savedEvents.isEmpty()) {
            EmptyState(
                title = "No Saved Events Yet",
                subtitle = "Save interesting hackathons, concerts, and workshops so you can quickly find them later.",
                icon = Icons.Default.BookmarkBorder,
                actionButton = {
                    PulseButton(
                        text = "Explore Events",
                        onClick = onExploreClick
                    )
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.savedEvents) { event ->
                    EventCard(
                        event = event,
                        isSaved = true,
                        onEventClick = onEventClick,
                        onSaveToggle = { savedEventsViewModel.toggleSaveEvent(it) }
                    )
                }
            }
        }
    }
}
