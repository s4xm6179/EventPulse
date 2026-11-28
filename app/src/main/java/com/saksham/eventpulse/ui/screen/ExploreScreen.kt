package com.saksham.eventpulse.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.ui.components.CategoryChip
import com.saksham.eventpulse.ui.components.EmptyState
import com.saksham.eventpulse.ui.components.EventCard
import com.saksham.eventpulse.ui.components.EventCardSkeleton
import com.saksham.eventpulse.ui.components.FilterBottomSheet
import com.saksham.eventpulse.ui.theme.PrimaryViolet
import com.saksham.eventpulse.ui.viewmodel.ExploreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    exploreViewModel: ExploreViewModel,
    onEventClick: (String) -> Unit
) {
    val uiState by exploreViewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Title
        Text(
            text = "Explore Events",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
        )

        // Search bar & Filter Button Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = { exploreViewModel.onQueryChange(it) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search by title, club or topic...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { exploreViewModel.onQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryViolet,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(PrimaryViolet, RoundedCornerShape(16.dp))
            ) {
                IconButton(
                    onClick = { exploreViewModel.toggleFilterSheet(true) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Active Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            item {
                CategoryChip(
                    category = EventCategory.ALL,
                    isSelected = uiState.selectedCategory == null || uiState.selectedCategory == EventCategory.ALL,
                    onClick = { exploreViewModel.onCategorySelect(null) }
                )
            }

            items(EventCategory.entries.filter { it != EventCategory.ALL }) { category ->
                CategoryChip(
                    category = category,
                    isSelected = uiState.selectedCategory == category,
                    onClick = { exploreViewModel.onCategorySelect(category) }
                )
            }

            if (uiState.isFreeOnly) {
                item {
                    FilterChip(
                        selected = true,
                        onClick = { exploreViewModel.onFreeOnlyToggle(false) },
                        label = { Text("Free Only ✕") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Event List or Empty/Loading State
        if (uiState.isLoading) {
            LazyColumn {
                items(5) {
                    EventCardSkeleton()
                }
            }
        } else if (uiState.events.isEmpty()) {
            EmptyState(
                title = "No events found",
                subtitle = "Try tweaking your search keywords or clear filters to discover more events."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.events) { event ->
                    EventCard(
                        event = event,
                        isSaved = uiState.savedEventIds.contains(event.id),
                        onEventClick = onEventClick,
                        onSaveToggle = { exploreViewModel.toggleSaveEvent(it) }
                    )
                }
            }
        }
    }

    // Filter Bottom Sheet Modal
    if (uiState.isFilterSheetVisible) {
        FilterBottomSheet(
            sheetState = sheetState,
            selectedCategory = uiState.selectedCategory,
            isFreeOnly = uiState.isFreeOnly,
            onCategorySelect = { exploreViewModel.onCategorySelect(it) },
            onFreeOnlyToggle = { exploreViewModel.onFreeOnlyToggle(it) },
            onClearFilters = { exploreViewModel.clearFilters() },
            onDismiss = { exploreViewModel.toggleFilterSheet(false) }
        )
    }
}
