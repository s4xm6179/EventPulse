package com.saksham.eventpulse.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    object Saved : Screen("saved")
    object MyEvents : Screen("my_events")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object OrganizerDashboard : Screen("organizer_dashboard")
    object CreateEvent : Screen("create_event")
    object AttendeeList : Screen("attendee_list/{eventId}") {
        fun createRoute(eventId: String) = "attendee_list/$eventId"
    }
}
