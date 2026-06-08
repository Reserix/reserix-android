package com.athenialabs.reserix.app

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.athenialabs.reserix.core.design.EmptyView
import com.athenialabs.reserix.core.design.ErrorView
import com.athenialabs.reserix.core.design.LiveDot
import com.athenialabs.reserix.core.design.LoadingView
import com.athenialabs.reserix.core.storage.AppPreferences
import com.athenialabs.reserix.ui.auth.AuthViewModel
import com.athenialabs.reserix.ui.auth.LoginScreen
import com.athenialabs.reserix.ui.auth.RegisterScreen
import com.athenialabs.reserix.ui.home.HomeScreen
import com.athenialabs.reserix.ui.movies.MovieDetailScreen
import com.athenialabs.reserix.ui.movies.MovieViewModel
import com.athenialabs.reserix.ui.movies.MoviesScreen
import com.athenialabs.reserix.ui.payment.PaymentFailedScreen
import com.athenialabs.reserix.ui.payment.PaymentScreen
import com.athenialabs.reserix.ui.payment.PaymentSuccessScreen
import com.athenialabs.reserix.ui.profile.ProfileScreen
import com.athenialabs.reserix.ui.reservation.ReservationPendingScreen
import com.athenialabs.reserix.ui.reservation.ReservationViewModel
import com.athenialabs.reserix.ui.reservation.ReservationsScreen
import com.athenialabs.reserix.ui.seat.SeatSelectionScreen
import com.athenialabs.reserix.ui.splash.SplashScreen
import com.athenialabs.reserix.ui.theme.BackgroundDark
import com.athenialabs.reserix.ui.theme.BackgroundDarkElevated
import com.athenialabs.reserix.ui.theme.BorderDark
import com.athenialabs.reserix.ui.theme.BorderStrongDark
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.SurfaceDark
import com.athenialabs.reserix.ui.theme.SurfaceMutedDark
import com.athenialabs.reserix.ui.theme.SurfaceVariantDark
import com.athenialabs.reserix.ui.theme.TextMutedDark
import com.athenialabs.reserix.ui.theme.TextSecondaryDark
import com.athenialabs.reserix.ui.ticket.TicketScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    appState: AppState,
    preferences: AppPreferences
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val reservationViewModel: ReservationViewModel = hiltViewModel()
    val movieViewModel: MovieViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()

    val movieUiState = movieViewModel.uiState
    val reservationUiState = reservationViewModel.uiState

    fun continuePendingReservationIfExists(
        fallbackRoute: String
    ): Boolean {
        val pendingScreeningId = appState.pendingScreeningId
        val pendingSeatLabels = appState.pendingSeatLabels
        val pendingTotalPrice = appState.pendingTotalPrice

        if (
            pendingScreeningId == null ||
            pendingSeatLabels == null ||
            pendingTotalPrice == null
        ) {
            return false
        }

        val screening = movieViewModel.getScreeningById(pendingScreeningId)
            ?: return false

        val movie = movieViewModel.getMovieById(screening.movieId)
            ?: return false

        reservationViewModel.createDraft(
            movie = movie,
            screening = screening,
            seatLabels = pendingSeatLabels.split(","),
            totalPrice = pendingTotalPrice
        )

        appState.clearPendingReservationIntent()

        navController.navigate(
            Route.ReservationPending.create(
                screeningId = pendingScreeningId,
                movieTitle = movie.title,
                theaterName = screening.theaterName,
                roomName = screening.roomName,
                startTime = screening.startTime,
                seatLabels = pendingSeatLabels,
                totalPrice = pendingTotalPrice
            )
        ) {
            popUpTo(fallbackRoute) {
                inclusive = true
            }
        }

        return true
    }

    fun continueProtectedRouteIfExists(
        fallbackRoute: String
    ): Boolean {
        val pendingRoute = appState.pendingProtectedRoute ?: return false
        appState.clearPendingProtectedRoute()

        navController.navigate(pendingRoute) {
            popUpTo(fallbackRoute) {
                inclusive = true
            }
            launchSingleTop = true
        }

        return true
    }

    fun continueAfterAuth(fallbackRoute: String): Boolean {
        return continuePendingReservationIfExists(fallbackRoute) ||
                continueProtectedRouteIfExists(fallbackRoute)
    }

    fun navigateToLoginForRoute(route: String) {
        appState.savePendingProtectedRoute(route)
        navController.navigate(Route.Login.route) {
            launchSingleTop = true
        }
    }

    val bottomItems = listOf(
        Route.Home,
        Route.Movies,
        Route.Reservations,
        Route.Profile
    )

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    fun navigateToTopLevel(route: Route) {
        if (route == Route.Reservations && !authViewModel.isSignedIn) {
            navigateToLoginForRoute(Route.Reservations.route)
            return
        }

        if (currentRoute == route.route) return

        if (route == Route.Home) {
            val poppedToHome = navController.popBackStack(
                route = Route.Home.route,
                inclusive = false
            )

            if (!poppedToHome) {
                navController.navigate(Route.Home.route) {
                    launchSingleTop = true
                }
            }

            return
        }

        navController.popBackStack(
            route = Route.Home.route,
            inclusive = false
        )

        navController.navigate(route.route) {
            launchSingleTop = true
        }
    }

    val title = when (currentRoute) {
        Route.Home.route -> "Reserix"
        Route.Movies.route -> "Movies"
        Route.Reservations.route -> "Tickets"
        Route.Profile.route -> "Profile"
        Route.MovieDetail.route -> "Movie Detail"
        Route.SeatSelection.route -> "Select Seats"
        Route.ReservationPending.route -> "Reservation Pending"
        Route.Payment.route -> "Payment"
        Route.PaymentSuccess.route -> "Payment Success"
        Route.PaymentFailed.route -> "Payment Failed"
        Route.Ticket.route -> "Ticket"
        Route.Login.route -> "Sign In"
        Route.Register.route -> "Create Account"
        else -> "Reserix"
    }

    val showBottomBar = currentRoute in listOf(
        Route.Home.route,
        Route.Movies.route,
        Route.Reservations.route,
        Route.Profile.route
    )

    val showTopBar = currentRoute !in listOf(
        Route.Splash.route,
        Route.Login.route,
        Route.Register.route
    )
    val showBackButton = showTopBar && !showBottomBar

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            if (showTopBar) {
                ReserixTopBar(
                    title = title,
                    showBottomBar = showBottomBar,
                    showBackButton = showBackButton,
                    onBack = { navController.popBackStack() },
                    onProfile = {
                        navigateToTopLevel(Route.Profile)
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                ReserixBottomBar(
                    currentRoute = currentRoute,
                    items = bottomItems,
                    onClick = { route ->
                        navigateToTopLevel(route)
                    }
                )
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Route.Splash.route,
            modifier = Modifier.padding(padding),

            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeIn(
                    animationSpec = tween(300)
                )
            },

            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeOut(
                    animationSpec = tween(300)
                )
            },

            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeIn(
                    animationSpec = tween(300)
                )
            },

            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeOut(
                    animationSpec = tween(300)
                )
            }
        ) {
            composable(Route.Splash.route) {
                LaunchedEffect(Unit) {
                    delay(1200)
                    navController.navigate(Route.Home.route) {
                        popUpTo(Route.Splash.route) {
                            inclusive = true
                        }
                    }
                }

                SplashScreen()
            }

            composable(Route.Home.route) {
                LaunchedEffect(Unit) {
                    movieViewModel.requestMoviesIfNeeded()
                }

                HomeScreen(
                    movies = movieUiState.movies,
                    isLoading = movieUiState.isInitialLoading,
                    errorMessage = movieUiState.errorMessage,
                    onRetry = { movieViewModel.refreshMovies() },
                    onBrowseMovies = {
                        navigateToTopLevel(Route.Movies)
                    },
                    onMovieClick = { movieId ->
                        navController.navigate(Route.MovieDetail.create(movieId))
                    },
                    onReservationsClick = {
                        navigateToTopLevel(Route.Reservations)
                    }
                )
            }

            composable(Route.Movies.route) {
                LaunchedEffect(Unit) {
                    movieViewModel.requestMoviesIfNeeded()
                }

                MoviesScreen(
                    movies = movieUiState.movies,
                    isLoading = movieUiState.isInitialLoading,
                    isRefreshing = movieUiState.isRefreshing,
                    errorMessage = movieUiState.errorMessage,
                    onRetry = { movieViewModel.refreshMovies() },
                    onMovieClick = { movieId ->
                        navController.navigate(Route.MovieDetail.create(movieId))
                    }
                )
            }

            composable(Route.MovieDetail.route) { backStackEntry ->
                val movieId = backStackEntry.arguments
                    ?.getString("movieId")
                    ?.toLongOrNull()
                    ?: return@composable

                LaunchedEffect(movieId) {
                    movieViewModel.requestMovie(movieId)
                    movieViewModel.requestScreeningsByMovieId(movieId)
                }

                val movie = movieViewModel.getMovieById(movieId)

                if (movie == null) {
                    PageLoading(message = "Loading movie details...")
                    return@composable
                }

                val screenings = movieViewModel.getScreeningsByMovieId(movieId)

                MovieDetailScreen(
                    movie = movie,
                    screenings = screenings,
                    onSelectSeats = { screeningId ->
                        val seatRoute = Route.SeatSelection.create(screeningId)
                        if (!authViewModel.isSignedIn) {
                            navigateToLoginForRoute(seatRoute)
                        } else {
                            navController.navigate(seatRoute)
                        }
                    }
                )
            }

            composable(Route.SeatSelection.route) { backStackEntry ->
                val screeningId = backStackEntry.arguments
                    ?.getString("screeningId")
                    ?.toLongOrNull()
                    ?: return@composable

                if (!authViewModel.isSignedIn) {
                    LaunchedEffect(screeningId) {
                        navigateToLoginForRoute(Route.SeatSelection.create(screeningId))
                    }
                    PageLoading(message = "Sign in required...")
                    return@composable
                }

                LaunchedEffect(screeningId) {
                    movieViewModel.requestScreeningById(screeningId)
                    reservationViewModel.requestSeats(screeningId)
                }

                val screening = movieViewModel.getScreeningById(screeningId)
                val movie = screening?.let { movieViewModel.getMovieById(it.movieId) }
                val seats = reservationViewModel.getSeats(screeningId)
                val seatError = reservationViewModel.getSeatError(screeningId)

                when {
                    screening == null || movie == null || seats.isEmpty() && reservationViewModel.isSeatLoading(screeningId) -> {
                        PageLoading(message = "Loading seats...")
                        return@composable
                    }

                    seats.isEmpty() && seatError != null -> {
                        PageError(
                            message = seatError,
                            onRetry = { reservationViewModel.requestSeats(screeningId, force = true) }
                        )
                        return@composable
                    }

                    seats.isEmpty() -> {
                        PageEmpty(
                            title = "No seats available",
                            message = "This screening has no seat map yet."
                        )
                        return@composable
                    }
                }

                val readyScreening = screening ?: return@composable
                val readyMovie = movie ?: return@composable

                SeatSelectionScreen(
                    screening = readyScreening,
                    movieTitle = readyMovie.title,
                    seats = seats,
                    onReserveClick = { selectedScreeningId, seatLabels, totalPrice ->

                        if (!authViewModel.isSignedIn) {
                            appState.savePendingReservationIntent(
                                screeningId = selectedScreeningId,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )

                            navController.navigate(Route.Login.route)
                            return@SeatSelectionScreen
                        }

                        val screening = movieViewModel.getScreeningById(selectedScreeningId)
                            ?: return@SeatSelectionScreen

                        val movie = movieViewModel.getMovieById(screening.movieId)
                            ?: return@SeatSelectionScreen

                        reservationViewModel.createDraft(
                            movie = movie,
                            screening = screening,
                            seatLabels = seatLabels.split(","),
                            totalPrice = totalPrice
                        )

                        navController.navigate(
                            Route.ReservationPending.create(
                                screeningId = selectedScreeningId,
                                movieTitle = movie.title,
                                theaterName = screening.theaterName,
                                roomName = screening.roomName,
                                startTime = screening.startTime,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )
                        )
                    }
                )
            }

            composable(Route.ReservationPending.route) { backStackEntry ->
                if (!authViewModel.isSignedIn) {
                    LaunchedEffect(Unit) {
                        navigateToLoginForRoute(currentRoute ?: Route.Reservations.route)
                    }
                    PageLoading(message = "Sign in required...")
                    return@composable
                }

                val screeningId = backStackEntry.arguments
                    ?.getString("screeningId")
                    ?.toLongOrNull()
                    ?: return@composable

                val movieTitle = Uri.decode(backStackEntry.arguments?.getString("movieTitle").orEmpty())
                val theaterName = Uri.decode(backStackEntry.arguments?.getString("theaterName").orEmpty())
                val roomName = Uri.decode(backStackEntry.arguments?.getString("roomName").orEmpty())
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime").orEmpty())
                val seatLabels = Uri.decode(backStackEntry.arguments?.getString("seatLabels").orEmpty())

                val totalPrice = backStackEntry.arguments
                    ?.getString("totalPrice")
                    ?.toIntOrNull()
                    ?: 0

                ReservationPendingScreen(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    onExpired = {
                        reservationViewModel.cancel()
                    },
                    onCancel = {
                        reservationViewModel.cancel()
                        navController.popBackStack()
                    },
                    onChooseSeatsAgain = {
                        navController.popBackStack()
                    },
                    onPayClick = {
                        navController.navigate(
                            Route.Payment.create(
                                screeningId = screeningId,
                                movieTitle = movieTitle,
                                theaterName = theaterName,
                                roomName = roomName,
                                startTime = startTime,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )
                        )
                    }
                )
            }

            composable(Route.Payment.route) { backStackEntry ->
                if (!authViewModel.isSignedIn) {
                    LaunchedEffect(Unit) {
                        navigateToLoginForRoute(currentRoute ?: Route.Reservations.route)
                    }
                    PageLoading(message = "Sign in required...")
                    return@composable
                }

                val screeningId = backStackEntry.arguments
                    ?.getString("screeningId")
                    ?.toLongOrNull()
                    ?: return@composable

                val movieTitle = Uri.decode(backStackEntry.arguments?.getString("movieTitle").orEmpty())
                val theaterName = Uri.decode(backStackEntry.arguments?.getString("theaterName").orEmpty())
                val roomName = Uri.decode(backStackEntry.arguments?.getString("roomName").orEmpty())
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime").orEmpty())
                val seatLabels = Uri.decode(backStackEntry.arguments?.getString("seatLabels").orEmpty())

                val totalPrice = backStackEntry.arguments
                    ?.getString("totalPrice")
                    ?.toIntOrNull()
                    ?: 0

                PaymentScreen(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    onCancel = {
                        reservationViewModel.cancel()
                        navigateToTopLevel(Route.Movies)
                    },
                    onPaymentSuccess = {
                        reservationViewModel.confirm()

                        navController.navigate(
                            Route.PaymentSuccess.create(
                                movieTitle = movieTitle,
                                theaterName = theaterName,
                                roomName = roomName,
                                startTime = startTime,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )
                        ) {
                            popUpTo(Route.Payment.route) {
                                inclusive = true
                            }
                        }
                    },
                    onPaymentFailed = {
                        reservationViewModel.fail()

                        navController.navigate(
                            Route.PaymentFailed.create(
                                screeningId = screeningId,
                                movieTitle = movieTitle,
                                theaterName = theaterName,
                                roomName = roomName,
                                startTime = startTime,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )
                        ) {
                            popUpTo(Route.Payment.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Route.PaymentSuccess.route) { backStackEntry ->
                val movieTitle = Uri.decode(backStackEntry.arguments?.getString("movieTitle").orEmpty())
                val theaterName = Uri.decode(backStackEntry.arguments?.getString("theaterName").orEmpty())
                val roomName = Uri.decode(backStackEntry.arguments?.getString("roomName").orEmpty())
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime").orEmpty())
                val seatLabels = Uri.decode(backStackEntry.arguments?.getString("seatLabels").orEmpty())

                val totalPrice = backStackEntry.arguments
                    ?.getString("totalPrice")
                    ?.toIntOrNull()
                    ?: 0

                PaymentSuccessScreen(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    onViewTicket = {
                        navController.navigate(
                            Route.Ticket.create(
                                movieTitle = movieTitle,
                                theaterName = theaterName,
                                roomName = roomName,
                                startTime = startTime,
                                seatLabels = seatLabels,
                                totalPrice = totalPrice
                            )
                        ) {
                            popUpTo(Route.PaymentSuccess.route) {
                                inclusive = true
                            }
                        }
                    },
                    onBackHome = {
                        navigateToTopLevel(Route.Home)
                    }
                )
            }

            composable(Route.PaymentFailed.route) { backStackEntry ->
                val screeningId = backStackEntry.arguments
                    ?.getString("screeningId")
                    ?.toLongOrNull()
                    ?: return@composable

                val movieTitle = Uri.decode(backStackEntry.arguments?.getString("movieTitle").orEmpty())
                val theaterName = Uri.decode(backStackEntry.arguments?.getString("theaterName").orEmpty())
                val roomName = Uri.decode(backStackEntry.arguments?.getString("roomName").orEmpty())
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime").orEmpty())
                val seatLabels = Uri.decode(backStackEntry.arguments?.getString("seatLabels").orEmpty())

                val totalPrice = backStackEntry.arguments
                    ?.getString("totalPrice")
                    ?.toIntOrNull()
                    ?: 0

                PaymentFailedScreen(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    onChooseSeatsAgain = {
                        navController.navigate(Route.SeatSelection.create(screeningId)) {
                            popUpTo(Route.Home.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    onBackHome = {
                        navigateToTopLevel(Route.Home)
                    }
                )
            }

            composable(Route.Ticket.route) { backStackEntry ->
                val movieTitle = Uri.decode(backStackEntry.arguments?.getString("movieTitle").orEmpty())
                val theaterName = Uri.decode(backStackEntry.arguments?.getString("theaterName").orEmpty())
                val roomName = Uri.decode(backStackEntry.arguments?.getString("roomName").orEmpty())
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime").orEmpty())
                val seatLabels = Uri.decode(backStackEntry.arguments?.getString("seatLabels").orEmpty())

                val totalPrice = backStackEntry.arguments
                    ?.getString("totalPrice")
                    ?.toIntOrNull()
                    ?: 0

                TicketScreen(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    onBackReservations = {
                        navigateToTopLevel(Route.Reservations)
                    },
                    onBackHome = {
                        navigateToTopLevel(Route.Home)
                    }
                )
            }

            composable(Route.Reservations.route) {
                if (!authViewModel.isSignedIn) {
                    LaunchedEffect(Unit) {
                        navigateToLoginForRoute(Route.Reservations.route)
                    }
                    PageLoading(message = "Sign in required...")
                    return@composable
                }

                LaunchedEffect(Unit) {
                    reservationViewModel.requestReservationsIfNeeded()
                }

                ReservationsScreen(
                    reservations = reservationUiState.reservations,
                    isLoading = reservationUiState.isInitialLoading,
                    isRefreshing = reservationUiState.isRefreshing,
                    errorMessage = reservationUiState.errorMessage,
                    onRetry = { reservationViewModel.refreshReservations() },
                    onBrowseMovies = {
                        navigateToTopLevel(Route.Movies)
                    },
                    onViewTicket = { reservation ->
                        navController.navigate(
                            Route.Ticket.create(
                                movieTitle = reservation.movieTitle,
                                theaterName = reservation.theaterName,
                                roomName = reservation.roomName,
                                startTime = reservation.startTime,
                                seatLabels = reservation.seats.joinToString(","),
                                totalPrice = reservation.totalPrice
                            )
                        )
                    }
                )
            }

            composable(Route.Profile.route) {
                LaunchedEffect(authViewModel.isSignedIn) {
                    if (authViewModel.isSignedIn) {
                        reservationViewModel.requestReservationsIfNeeded()
                    }
                }

                ProfileScreen(
                    username = authViewModel.username,
                    email = authViewModel.email,
                    isSignedIn = authViewModel.isSignedIn,
                    isDarkMode = appState.themeMode == AppThemeMode.DARK,
                    reservations = reservationUiState.reservations,
                    onThemeToggle = {
                        appState.toggleTheme()

                        scope.launch {
                            preferences.saveThemeMode(appState.themeMode.name)
                        }
                    },
                    onLoginClick = {
                        navController.navigate(Route.Login.route)
                    },
                    onRegisterClick = {
                        navController.navigate(Route.Register.route)
                    },
                    onReservationsClick = {
                        navigateToTopLevel(Route.Reservations)
                    },
                    onSignOut = {
                        authViewModel.signOut()
                        reservationViewModel.clearUserData()
                        appState.clearAuthIntents()
                    }
                )
            }

            composable(Route.Login.route) {
                LoginScreen(
                    onBack = { navController.popBackStack() },
                    isSubmitting = authViewModel.isBusy,
                    errorMessage = authViewModel.errorMessage,
                    onLoginSuccess = { email, password ->
                        authViewModel.signIn(
                            email = email,
                            password = password
                        ) {
                            val continued = continueAfterAuth(
                                fallbackRoute = Route.Login.route
                            )

                            if (!continued) {
                                navController.navigate(Route.Home.route) {
                                    popUpTo(Route.Login.route) {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    },
                    onRegisterClick = {
                        authViewModel.clearError()
                        navController.navigate(Route.Register.route)
                    }
                )
            }

            composable(Route.Register.route) {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    isSubmitting = authViewModel.isBusy,
                    errorMessage = authViewModel.errorMessage,
                    onRegisterSuccess = { username, email, password ->
                        authViewModel.register(
                            username = username,
                            email = email,
                            password = password
                        ) {
                            val continued = continueAfterAuth(
                                fallbackRoute = Route.Register.route
                            )

                            if (!continued) {
                                navController.navigate(Route.Home.route) {
                                    popUpTo(Route.Register.route) {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    },
                    onLoginClick = {
                        authViewModel.clearError()
                        navController.navigate(Route.Login.route)
                    }
                )
            }
        }
    }
}

@Composable
private fun PageLoading(
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        LoadingView(message = message)
    }
}

@Composable
private fun PageError(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        ErrorView(
            message = message,
            onRetry = onRetry
        )
    }
}

@Composable
private fun PageEmpty(
    title: String,
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        EmptyView(
            title = title,
            message = message
        )
    }
}

@Composable
private fun ReserixTopBar(
    title: String,
    showBottomBar: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundDarkElevated,
                            BackgroundDark
                        )
                    )
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMutedDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                    onClick = onBack
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(19.dp),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))
            }

            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    PrimaryBlue.copy(alpha = 0.17f),
                                    Color(0xFF6D28D9).copy(alpha = 0.17f)
                                )
                            )
                        )
                        .border(1.dp, PrimaryBlue.copy(alpha = 0.18f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = PrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = "Reserix",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            } else {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (showBottomBar) {
                LiveDot()

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMutedDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                        .clickable(onClick = onProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(17.dp),
                        tint = TextSecondaryDark
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderDark)
        )
    }
}

@Composable
private fun ReserixBottomBar(
    currentRoute: String?,
    items: List<Route>,
    onClick: (Route) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundDark)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderDark)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .background(BackgroundDark.copy(alpha = 0.98f))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items.forEach { route ->
                val selected = currentRoute == route.route

                ReserixBottomItem(
                    modifier = Modifier.weight(1f),
                    label = route.label,
                    icon = when (route) {
                        Route.Home -> Icons.Default.Home
                        Route.Movies -> Icons.Default.LocalMovies
                        Route.Reservations -> Icons.Default.EventSeat
                        Route.Profile -> Icons.Default.Person
                        else -> Icons.Default.Home
                    },
                    selected = selected,
                    onClick = { onClick(route) }
                )
            }
        }
    }
}

@Composable
private fun ReserixBottomItem(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val foreground = if (selected) PrimaryBlue else TextMutedDark.copy(alpha = 0.72f)
    val iconWeight = if (selected) 1f else 0.92f

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
                    .width(32.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(PrimaryBlue)
            )
        }

        Column(
            modifier = Modifier
                .padding(top = 6.dp)
                .scale(iconWeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(21.dp),
                tint = foreground
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = label,
                color = foreground,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
                    .width(32.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PrimaryBlue.copy(alpha = 0.35f),
                                PrimaryBlue,
                                PrimaryBlue.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
        }
    }
}
