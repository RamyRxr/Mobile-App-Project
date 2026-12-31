package com.hqp.evently.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
import com.hqp.evently.ui.bookings.TicketScreen
import com.hqp.evently.ui.bookings.TicketViewModel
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
    const val EVENTS = "events?category={category}"
    const val BOOKINGS = "bookings"
    const val TICKET = "ticket/{bookingId}"
    const val PROFILE = "profile"
    const val ADMIN_USERS = "admin_users"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val EVENT_FORM = "event_form"
    const val EVENT_FORM_EDIT = "event_form/{eventId}"

    fun events(category: String? = null) =
        if (category == null) "events" else "events?category=${Uri.encode(category)}"
    fun ticket(bookingId: Long) = "ticket/$bookingId"
    fun eventDetail(id: Long) = "event_detail/$id"
    fun eventFormEdit(id: Long) = "event_form/$id"
}

/** [route] is the declared pattern used to highlight the tab; [target] is the address to open. */
private data class Tab(val route: String, val label: String, val icon: ImageVector, val target: String = route)

/** Room kept free above the detail screen's booking bar so a message never hides it. */
private val BookingBarClearance = 84.dp

/** Five tabs share the width, so their labels stop growing before they get cut off. */
private const val MAX_TAB_FONT_SCALE = 1.3f

@Composable
private fun TabLabel(text: String) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(MAX_TAB_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped) { Text(text, maxLines = 1) }
}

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

    // Route guards: signing in leaves the login screen, and protected screens stay out of reach
    // of signed-out and non-admin users.
    LaunchedEffect(user?.id, user?.role, currentRoute) {
        // Null until NavHost has set its graph; navigating before that crashes.
        if (currentRoute == null) return@LaunchedEffect
        val currentUser = user
        val isAuthRoute = currentRoute in setOf(Routes.SPLASH, Routes.LOGIN, Routes.REGISTER)
        if (currentUser == null && !isAuthRoute) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        } else if (currentUser != null && currentRoute == Routes.LOGIN) {
            navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
        } else if (currentUser != null && currentUser.role != Role.ADMIN && currentRoute == Routes.ADMIN_USERS) {
            navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } }
        } else if (currentUser != null && currentUser.role == Role.CLIENT && currentRoute.startsWith("event_form")) {
            navController.popBackStack()
        }
    }

    val tabs = remember(user?.role) {
        buildList {
            add(Tab(Routes.HOME, "Accueil", Icons.Default.Home))
            add(Tab(Routes.EVENTS, "Explorer", Icons.Default.Search, Routes.events()))
            add(Tab(Routes.BOOKINGS, "Billets", Icons.Default.ConfirmationNumber))
            add(Tab(Routes.PROFILE, "Profil", Icons.Default.Person))
            if (user?.role == Role.ADMIN) {
                add(Tab(Routes.ADMIN_USERS, "Comptes", Icons.Default.Groups))
            }
        }
    }
    val showBottomBar = currentRoute in tabs.map { it.route }

    fun openTab(target: String) {
        navController.navigate(target) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    Scaffold(
        // Screens draw behind the system bars themselves (posters run up to the top edge).
        contentWindowInsets = WindowInsets(0),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            val clearance = if (currentRoute == Routes.EVENT_DETAIL) BookingBarClearance else 0.dp
            val insets = if (showBottomBar) Modifier else Modifier.navigationBarsPadding().imePadding()
            SnackbarHost(snackbarHostState, insets.padding(bottom = clearance))
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { openTab(tab.target) },
                            // The visible label already names the tab.
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { TabLabel(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                // In landscape the camera cutout and the 3-button bar sit on the sides.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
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
                        onRegisterClick = { navController.navigate(Routes.REGISTER) }
                    )
                }

                composable(Routes.REGISTER) {
                    val authVm = rememberViewModel { AuthViewModel(container, session, messageBus) }
                    RegisterScreen(
                        viewModel = authVm,
                        onRegistered = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.HOME) {
                    user?.let { current ->
                        val homeVm = rememberViewModel { HomeViewModel(container, current) }
                        HomeScreen(
                            viewModel = homeVm,
                            user = current,
                            onOpenEvents = { category -> openTab(Routes.events(category)) },
                            onOpenEvent = { navController.navigate(Routes.eventDetail(it)) },
                            onCreateEvent = { navController.navigate(Routes.EVENT_FORM) },
                            onOpenTicket = { navController.navigate(Routes.ticket(it)) }
                        )
                    }
                }

                composable(
                    Routes.EVENTS,
                    arguments = listOf(navArgument("category") { nullable = true; defaultValue = null })
                ) { entry ->
                    user?.let { current ->
                        val category = entry.arguments?.getString("category")
                        val listVm = rememberViewModel { EventListViewModel(container, current, category) }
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
                            onDeleted = { navController.popBackStack() },
                            onOpenTicket = { navController.navigate(Routes.ticket(it)) }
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
                            onOpenTicket = { navController.navigate(Routes.ticket(it)) },
                            onExploreEvents = { openTab(Routes.events()) }
                        )
                    }
                }

                composable(Routes.TICKET) { entry ->
                    user?.let { current ->
                        val bookingId = entry.arguments?.getString("bookingId")?.toLongOrNull() ?: return@composable
                        val ticketVm = rememberViewModel {
                            TicketViewModel(container.bookingRepository, current, bookingId)
                        }
                        TicketScreen(
                            viewModel = ticketVm,
                            onBack = { navController.popBackStack() },
                            onOpenEvent = { navController.navigate(Routes.eventDetail(it)) { launchSingleTop = true } }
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
