package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.ui.components.PulseImage
import com.saksham.eventpulse.core.DateUtils
import com.saksham.eventpulse.ui.components.CategoryBadge
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.EventCardSkeleton
import com.saksham.eventpulse.ui.components.PulseButton
import com.saksham.eventpulse.ui.components.TicketCard
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.viewmodel.MyEventsTab
import com.saksham.eventpulse.ui.viewmodel.MyEventsViewModel
import com.saksham.eventpulse.ui.viewmodel.RegistrationWithEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyEventsScreen(
    myEventsViewModel: MyEventsViewModel,
    onEventClick: (String) -> Unit,
    onExploreClick: () -> Unit
) {
    val uiState by myEventsViewModel.uiState.collectAsState()
    val ticketSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Text(
            text = "My Events",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
        )

        // Tabs Row: Upcoming / Past / Cancelled
        TabRow(
            selectedTabIndex = uiState.selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryViolet
        ) {
            MyEventsTab.entries.forEach { tab ->
                Tab(
                    selected = uiState.selectedTab == tab,
                    onClick = { myEventsViewModel.onTabSelected(tab) },
                    text = {
                        Text(
                            text = tab.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (uiState.selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.isLoading) {
            LazyColumn {
                items(3) {
                    EventCardSkeleton()
                }
            }
        } else if (uiState.registrations.isEmpty()) {
            EmptyState(
                title = when (uiState.selectedTab) {
                    MyEventsTab.UPCOMING -> "No Upcoming Registrations"
                    MyEventsTab.PAST -> "No Past Events"
                    MyEventsTab.CANCELLED -> "No Cancelled Events"
                },
                subtitle = when (uiState.selectedTab) {
                    MyEventsTab.UPCOMING -> "You haven't registered for any upcoming events yet. Explore events to grab your spot!"
                    MyEventsTab.PAST -> "Events you attend will be recorded here for your history."
                    MyEventsTab.CANCELLED -> "Any cancelled registrations will be shown here."
                },
                icon = Icons.Default.ConfirmationNumber,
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
                items(uiState.registrations) { item ->
                    RegistrationCard(
                        item = item,
                        onEventClick = onEventClick,
                        onOpenTicket = { myEventsViewModel.openTicket(item) }
                    )
                }
            }
        }
    }

    // Ticket Modal Bottom Sheet
    uiState.selectedTicket?.let { ticketItem ->
        ModalBottomSheet(
            onDismissRequest = { myEventsViewModel.closeTicket() },
            sheetState = ticketSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            TicketCard(
                event = ticketItem.event,
                registration = ticketItem.registration
            )
        }
    }
}

@Composable
fun RegistrationCard(
    item: RegistrationWithEvent,
    onEventClick: (String) -> Unit,
    onOpenTicket: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clickable { onEventClick(item.event.id) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    PulseImage(
                        model = item.event.posterUrl,
                        contentDescription = item.event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    CategoryBadge(category = item.event.category)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.event.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = DateUtils.formatDateTimeRange(item.event.startTime, item.event.endTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryViolet
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Row: Open Ticket Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryViolet.copy(alpha = 0.1f))
                    .clickable { onOpenTicket() }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "View Digital Ticket & QR Code",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryViolet
                    )
                }
            }
        }
    }
}
