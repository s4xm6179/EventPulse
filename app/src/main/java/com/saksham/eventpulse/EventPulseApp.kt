package com.saksham.eventpulse

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.remote.CloudSyncEngine
import com.saksham.eventpulse.data.repository.EventRepositoryFirebaseImpl
import com.saksham.eventpulse.data.repository.EventRepositoryImpl
import com.saksham.eventpulse.data.repository.UserRepositoryFirebaseImpl
import com.saksham.eventpulse.data.repository.UserRepositoryImpl
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import com.saksham.eventpulse.ui.components.PulseBottomNavigation
import com.saksham.eventpulse.ui.navigation.Screen
import com.saksham.eventpulse.ui.screen.AttendeeListScreen
import com.saksham.eventpulse.ui.screen.AuthScreen
import com.saksham.eventpulse.ui.screen.CreateEventScreen
import com.saksham.eventpulse.ui.screen.EventDetailScreen
import com.saksham.eventpulse.ui.screen.ExploreScreen
import com.saksham.eventpulse.ui.screen.HomeScreen
import com.saksham.eventpulse.ui.screen.MyEventsScreen
import com.saksham.eventpulse.ui.screen.NotificationsScreen
import com.saksham.eventpulse.ui.screen.OnboardingScreen
import com.saksham.eventpulse.ui.screen.OrganizerDashboardScreen
import com.saksham.eventpulse.ui.screen.ProfileScreen
import com.saksham.eventpulse.ui.screen.SavedEventsScreen
import com.saksham.eventpulse.ui.screen.SplashScreen
import com.saksham.eventpulse.ui.theme.EventPulseTheme
import com.saksham.eventpulse.ui.viewmodel.AuthViewModel
import com.saksham.eventpulse.ui.viewmodel.EventDetailViewModel
import com.saksham.eventpulse.ui.viewmodel.ExploreViewModel
import com.saksham.eventpulse.ui.viewmodel.HomeViewModel
import com.saksham.eventpulse.ui.viewmodel.MyEventsViewModel
import com.saksham.eventpulse.ui.viewmodel.ProfileViewModel
import com.saksham.eventpulse.ui.viewmodel.SavedEventsViewModel
import com.saksham.eventpulse.ui.viewmodel.SimpleViewModelFactory

@Composable
fun EventPulseApp() {
    val context = LocalContext.current

    val userPreferences = remember { UserPreferences(context) }
    val cloudSyncEngine = remember { CloudSyncEngine(context) }
    
    val USE_FIREBASE_AUTH = true
    val USE_FIREBASE_DATA = true

    val eventRepository: EventRepository = remember(USE_FIREBASE_DATA) {
        if (USE_FIREBASE_DATA) {
            EventRepositoryFirebaseImpl()
        } else {
            EventRepositoryImpl()
        }
    }

    val userRepository: UserRepository = remember(USE_FIREBASE_AUTH) {
        if (USE_FIREBASE_AUTH) {
            UserRepositoryFirebaseImpl(userPreferences)
        } else {
            UserRepositoryImpl(userPreferences)
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val restored = userRepository.restoreSession()
        if (restored) {
            eventRepository.refreshEvents()
            eventRepository.refreshSavedEvents()
            eventRepository.refreshMyRegistrations()
        }
    }

    val currentUserState by userRepository.observeCurrentUser().collectAsState(initial = com.saksham.eventpulse.data.sample.SampleData.sampleUser)
    val isOrganizer = currentUserState.role == UserRole.ORGANIZER

    val isDarkMode by userPreferences.isDarkMode.collectAsState(initial = false)
    val isOnboardingCompleted by userPreferences.isOnboardingCompleted.collectAsState(initial = false)
    val isLoggedIn by userPreferences.isLoggedIn.collectAsState(initial = false)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Splash.route

    val bottomBarRoutes = listOf(
        Screen.Home.route,
        Screen.Explore.route,
        Screen.MyEvents.route,
        Screen.Saved.route,
        Screen.OrganizerDashboard.route,
        Screen.Profile.route
    )

    val showBottomBar = currentRoute in bottomBarRoutes

    EventPulseTheme(darkTheme = isDarkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    PulseBottomNavigation(
                        currentRoute = currentRoute,
                        isOrganizer = isOrganizer,
                        onNavigate = { route ->
                            if (currentRoute != route) {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        isOnboardingCompleted = isOnboardingCompleted,
                        isLoggedIn = isLoggedIn,
                        onNavigateNext = { nextRoute ->
                            navController.navigate(nextRoute) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Onboarding.route) {
                    val authViewModel: AuthViewModel = viewModel(factory = SimpleViewModelFactory { AuthViewModel(userPreferences, userRepository, cloudSyncEngine) })
                    OnboardingScreen(
                        onFinishOnboarding = {
                            authViewModel.completeOnboarding {
                                val destination = if (isLoggedIn) Screen.Home.route else Screen.Auth.route
                                navController.navigate(destination) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(Screen.Auth.route) {
                    val authViewModel: AuthViewModel = viewModel(factory = SimpleViewModelFactory { AuthViewModel(userPreferences, userRepository, cloudSyncEngine) })
                    AuthScreen(
                        authViewModel = authViewModel,
                        onAuthSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Home.route) {
                    val homeViewModel: HomeViewModel = viewModel(factory = SimpleViewModelFactory { HomeViewModel(eventRepository, userRepository) })
                    HomeScreen(
                        homeViewModel = homeViewModel,
                        onEventClick = { eventId ->
                            navController.navigate(Screen.EventDetail.createRoute(eventId))
                        },
                        onNotificationsClick = {
                            navController.navigate(Screen.Notifications.route)
                        },
                        onProfileClick = {
                            navController.navigate(Screen.Profile.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.Explore.route) {
                    val exploreViewModel: ExploreViewModel = viewModel(factory = SimpleViewModelFactory { ExploreViewModel(eventRepository, userRepository) })
                    ExploreScreen(
                        exploreViewModel = exploreViewModel,
                        onEventClick = { eventId ->
                            navController.navigate(Screen.EventDetail.createRoute(eventId))
                        }
                    )
                }

                composable(
                    route = Screen.EventDetail.route,
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                    val eventDetailViewModel: EventDetailViewModel = viewModel(factory = SimpleViewModelFactory { EventDetailViewModel(eventRepository, userRepository) })
                    EventDetailScreen(
                        eventId = eventId,
                        viewModel = eventDetailViewModel,
                        onBackClick = { navController.popBackStack() },
                        onViewTicketClick = {
                            navController.navigate(Screen.MyEvents.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.Saved.route) {
                    val savedViewModel: SavedEventsViewModel = viewModel(factory = SimpleViewModelFactory { SavedEventsViewModel(eventRepository) })
                    SavedEventsScreen(
                        savedEventsViewModel = savedViewModel,
                        onEventClick = { eventId ->
                            navController.navigate(Screen.EventDetail.createRoute(eventId))
                        },
                        onExploreClick = {
                            navController.navigate(Screen.Explore.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.MyEvents.route) {
                    val myEventsViewModel: MyEventsViewModel = viewModel(factory = SimpleViewModelFactory { MyEventsViewModel(eventRepository, userRepository) })
                    MyEventsScreen(
                        myEventsViewModel = myEventsViewModel,
                        onEventClick = { eventId ->
                            navController.navigate(Screen.EventDetail.createRoute(eventId))
                        },
                        onExploreClick = {
                            navController.navigate(Screen.Explore.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.Profile.route) {
                    val profileViewModel: ProfileViewModel = viewModel(factory = SimpleViewModelFactory { ProfileViewModel(userRepository, eventRepository, userPreferences, cloudSyncEngine) })
                    ProfileScreen(
                        profileViewModel = profileViewModel,
                        onOpenOrganizerDashboard = {
                            navController.navigate(Screen.OrganizerDashboard.route)
                        },
                        onSignOut = {
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        userRepository = userRepository,
                        onBackClick = { navController.popBackStack() },
                        onEventClick = { eventId ->
                            navController.navigate(Screen.EventDetail.createRoute(eventId))
                        }
                    )
                }

                composable(Screen.OrganizerDashboard.route) {
                    OrganizerDashboardScreen(
                        eventRepository = eventRepository,
                        userRepository = userRepository,
                        onBackClick = { navController.popBackStack() },
                        onCreateEventClick = {
                            navController.navigate(Screen.CreateEvent.route)
                        },
                        onViewAttendeesClick = { eventId ->
                            navController.navigate(Screen.AttendeeList.createRoute(eventId))
                        }
                    )
                }

                composable(Screen.CreateEvent.route) {
                    CreateEventScreen(
                        eventRepository = eventRepository,
                        userRepository = userRepository,
                        onBackClick = { navController.popBackStack() },
                        onEventCreated = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = Screen.AttendeeList.route,
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                    AttendeeListScreen(
                        eventId = eventId,
                        eventRepository = eventRepository,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
