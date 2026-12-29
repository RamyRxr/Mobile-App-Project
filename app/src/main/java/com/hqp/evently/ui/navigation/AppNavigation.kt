package com.hqp.evently.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hqp.evently.EventlyApplication
import com.hqp.evently.data.model.Role
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.ui.admin.AdminViewModel
import com.hqp.evently.ui.admin.UsersScreen
import com.hqp.evently.ui.auth.AuthViewModel
import com.hqp.evently.ui.auth.LoginScreen
import com.hqp.evently.ui.auth.RegisterScreen
import com.hqp.evently.ui.auth.SessionViewModel
import com.hqp.evently.ui.auth.SplashScreen
import com.hqp.evently.ui.bookings.BookingsScreen
import com.hqp.evently.ui.bookings.BookingsViewModel
import com.hqp.evently.ui.events.EventDetailScreen
import com.hqp.evently.ui.events.EventDetailViewModel
import com.hqp.evently.ui.events.EventFormScreen
import com.hqp.evently.ui.events.EventFormViewModel
import com.hqp.evently.ui.events.EventListScreen
import com.hqp.evently.ui.events.EventListViewModel
import com.hqp.evently.ui.home.HomeScreen
import com.hqp.evently.ui.home.HomeViewModel
import com.hqp.evently.ui.profile.ProfileScreen
import com.hqp.evently.ui.profile.ProfileViewModel
import com.hqp.evently.ui.rememberViewModel

private object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val EVENTS = "events"
    const val BOOKINGS = "bookings"
    const val PROFILE = "profile"
    const val ADMIN_USERS = "admin_users"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val EVENT_FORM = "event_form"
    const val EVENT_FORM_EDIT = "event_form/{eventId}"

    fun eventDetail(id: Long) = "event_detail/$id"
    fun eventFormEdit(id: Long) = "event_form/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun EventlyApp(session: SessionViewModel, messageBus: MessageBus) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val container = (LocalContext.current.applicationContext as EventlyApplication).container
    val user by session.currentUser.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        messageBus.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    // Route guards: unauthenticated users and non-admin users cannot reach protected screens.
    LaunchedEffect(user?.id, user?.role, currentRoute) {
        val currentUser = user
        val isAuthRoute = currentRoute in setOf(Routes.SPLASH, Routes.LOGIN, Routes.REGISTER)
        if (currentUser == null && !isAuthRoute) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        } else if (currentUser != null && currentUser.role != Role.ADMIN && currentRoute == Routes.ADMIN_USERS) {
            navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } }
        } else if (currentUser != null && currentUser.role == Role.CLIENT && currentRoute?.startsWith("event_form") == true) {
            navController.popBackStack()
        }
    }

    val tabs = remember(user?.role) {
        buildList {
            add(Tab(Routes.HOME, "Accueil", Icons.Default.Home))
            add(Tab(Routes.EVENTS, "Événements", Icons.Default.Event))
            add(Tab(Routes.BOOKINGS, "Réservations", Icons.Default.ConfirmationNumber))
            add(Tab(Routes.PROFILE, "Profil", Icons.Default.Person))
            if (user?.role == Role.ADMIN) {
                add(Tab(Routes.ADMIN_USERS, "Utilisateurs", Icons.Default.AdminPanelSettings))
            }
        }
    }
    val showBottomBar = currentRoute in tabs.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            NavHost(navController = navController, startDestination = Routes.SPLASH) {
                composable(Routes.SPLASH) {
                    SplashScreen(isAuthenticated = user != null) { destination ->
                        navController.navigate(destination) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    }
                }

                composable(Routes.LOGIN) {
                    val authVm = rememberViewModel { AuthViewModel(container, session, messageBus) }
                    LoginScreen(
                        viewModel = authVm,
                        onLoggedIn = {
                            navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                        },
                        onRegisterClick = { navController.navigate(Routes.REGISTER) }
                    )
                }

                composable(Routes.REGISTER) {
                    val authVm = rememberViewModel { AuthViewModel(container, session, messageBus) }
                    RegisterScreen(
                        viewModel = authVm,
                        onRegistered = { navController.popBackStack() },
                        onLoginClick = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.HOME) {
                    user?.let { current ->
                        val homeVm = rememberViewModel { HomeViewModel(container, current) }
                        HomeScreen(
                            viewModel = homeVm,
                            user = current,
                            onOpenEvents = { navController.navigate(Routes.EVENTS) },
                            onOpenEvent = { navController.navigate(Routes.eventDetail(it)) },
                            onCreateEvent = { navController.navigate(Routes.EVENT_FORM) },
                            onOpenBookings = { navController.navigate(Routes.BOOKINGS) },
                            onOpenUsers = { navController.navigate(Routes.ADMIN_USERS) }
                        )
                    }
                }

                composable(Routes.EVENTS) {
                    user?.let { current ->
                        val listVm = rememberViewModel { EventListViewModel(container, current) }
                        EventListScreen(
                            viewModel = listVm,
                            user = current,
                            onOpenEvent = { navController.navigate(Routes.eventDetail(it)) },
                            onCreateEvent = { navController.navigate(Routes.EVENT_FORM) }
                        )
                    }
                }

                composable(Routes.EVENT_DETAIL) { entry ->
                    user?.let { current ->
                        val eventId = entry.arguments?.getString("eventId")?.toLongOrNull() ?: return@composable
                        val detailVm = rememberViewModel {
                            EventDetailViewModel(container, current, messageBus, eventId)
                        }
                        EventDetailScreen(
                            viewModel = detailVm,
                            onBack = { navController.popBackStack() },
                            onEdit = { navController.navigate(Routes.eventFormEdit(it)) },
                            onDeleted = { navController.popBackStack() }
                        )
                    }
                }

                composable(Routes.EVENT_FORM) {
                    user?.let { current ->
                        val formVm = rememberViewModel {
                            EventFormViewModel(container, current, messageBus, eventId = null)
                        }
                        EventFormScreen(
                            viewModel = formVm,
                            onBack = { navController.popBackStack() },
                            onSaved = { navController.popBackStack() }
                        )
                    }
                }

                composable(Routes.EVENT_FORM_EDIT) { entry ->
                    user?.let { current ->
                        val eventId = entry.arguments?.getString("eventId")?.toLongOrNull() ?: return@composable
                        val formVm = rememberViewModel {
                            EventFormViewModel(container, current, messageBus, eventId = eventId)
                        }
                        EventFormScreen(
                            viewModel = formVm,
                            onBack = { navController.popBackStack() },
                            onSaved = { navController.popBackStack() }
                        )
                    }
                }

                composable(Routes.BOOKINGS) {
                    user?.let { current ->
                        val bookingsVm = rememberViewModel {
                            BookingsViewModel(container, current, messageBus)
                        }
                        BookingsScreen(
                            viewModel = bookingsVm,
                            onOpenEvent = { navController.navigate(Routes.eventDetail(it)) },
                            onExploreEvents = { navController.navigate(Routes.EVENTS) }
                        )
                    }
                }

                composable(Routes.PROFILE) {
                    user?.let { current ->
                        val profileVm = rememberViewModel {
                            ProfileViewModel(container, current, session, messageBus)
                        }
                        ProfileScreen(
                            viewModel = profileVm,
                            user = current,
                            onLogout = {
                                session.logout()
                                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                            },
                            onAccountDeleted = {
                                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                            }
                        )
                    }
                }

                composable(Routes.ADMIN_USERS) {
                    user?.let { current ->
                        if (current.role == Role.ADMIN) {
                            val adminVm = rememberViewModel {
                                AdminViewModel(container, current, session, messageBus)
                            }
                            UsersScreen(viewModel = adminVm, currentUser = current)
                        }
                    }
                }
            }
        }
    }
}
