package com.saksham.eventpulse.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.saksham.eventpulse.ui.theme.PrimaryViolet

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home, Icons.Outlined.Home)
    object MyEvents : BottomNavItem("my_events", "My Events", Icons.Default.ConfirmationNumber, Icons.Outlined.ConfirmationNumber)
    object Saved : BottomNavItem("saved", "Saved", Icons.Default.Bookmark, Icons.Outlined.BookmarkBorder)
    object Organize : BottomNavItem("organizer_dashboard", "Organize", Icons.Default.Dashboard, Icons.Outlined.Dashboard)
    object Profile : BottomNavItem("profile", "Profile", Icons.Default.Person, Icons.Outlined.Person)
}

@Composable
fun PulseBottomNavigation(
    currentRoute: String,
    isOrganizer: Boolean = false,
    onNavigate: (String) -> Unit
) {
    val items = if (isOrganizer) {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.MyEvents,
            BottomNavItem.Organize,
            BottomNavItem.Profile
        )
    } else {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.MyEvents,
            BottomNavItem.Saved,
            BottomNavItem.Profile
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = { Text(text = item.title, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryViolet,
                    selectedTextColor = PrimaryViolet,
                    indicatorColor = PrimaryViolet.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
