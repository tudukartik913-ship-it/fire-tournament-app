package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PlayerRegistrationDialog
import com.example.ui.components.SanjayBottomNavBar
import com.example.ui.components.TournamentDetailSheet
import com.example.ui.components.UchihaAkatsukiBackdrop
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.PlayerAuthScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.EsportsTheme
import com.example.ui.theme.SanjayEsportsTheme
import com.example.ui.viewmodel.EsportsViewModel

private const val ROUTE_ADMIN = "admin_portal"
private const val ROUTE_PLAYER_AUTH = "player_auth"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SanjayEsportsTheme {
                SanjayEsportsApp()
            }
        }
    }
}

@Composable
fun SanjayEsportsApp(
    viewModel: EsportsViewModel = viewModel(factory = EsportsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val colors = EsportsTheme.colors

    val copyCredential: (String, String) -> Unit = { label, value ->
        clipboardManager.setText(AnnotatedString(value))
        scope.launch {
            snackbarHostState.showSnackbar("$label copied to clipboard")
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    LaunchedEffect(uiState.playerSession.isAuthenticated, currentRoute) {
        if (uiState.playerSession.isAuthenticated && currentRoute == ROUTE_PLAYER_AUTH) {
            navController.navigate(AppDestination.HOME.route) {
                popUpTo(ROUTE_PLAYER_AUTH) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!uiState.playerSession.isAuthenticated &&
            currentRoute != null &&
            currentRoute != ROUTE_PLAYER_AUTH &&
            currentRoute != ROUTE_ADMIN
        ) {
            navController.navigate(ROUTE_PLAYER_AUTH) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navigateToTab: (AppDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = uiState.playerSession.isAuthenticated &&
        currentRoute != ROUTE_ADMIN &&
        currentRoute != ROUTE_PLAYER_AUTH

    Box(modifier = Modifier.fillMaxSize()) {
        UchihaAkatsukiBackdrop(modifier = Modifier.fillMaxSize())
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.navyElevated,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    actionColor = colors.cyberCyan
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                SanjayBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_PLAYER_AUTH,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(ROUTE_PLAYER_AUTH) {
                PlayerAuthScreen(
                    playerSession = uiState.playerSession,
                    referralBonusInr = uiState.withdrawalLimits.referralBonusCoins,
                    onRequestLoginOtp = viewModel::requestLoginOtp,
                    onRequestRegisterOtp = viewModel::requestRegisterOtp,
                    onVerifyOtp = viewModel::verifyOtpAndCompleteAuth,
                    onResendOtp = viewModel::resendOtp,
                    onCancelOtp = viewModel::cancelOtpChallenge,
                    onClearError = viewModel::clearPlayerAuthError,
                    onOpenAdminPortal = {
                        navController.navigate(ROUTE_ADMIN) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppDestination.HOME.route) {
                HomeScreen(
                    uiState = uiState,
                    onCategorySelected = viewModel::selectCategory,
                    onTournamentClick = viewModel::openTournamentDetails,
                    onJoinTournament = viewModel::startTournamentRegistration,
                    onViewAllTournaments = { navigateToTab(AppDestination.TOURNAMENT) },
                    onWalletClick = { navigateToTab(AppDestination.WALLET) },
                    onProfileClick = { navigateToTab(AppDestination.PROFILE) },
                    onNotificationsClick = viewModel::openNotificationsSheet,
                    onOpenAdminPortal = {
                        navController.navigate(ROUTE_ADMIN) {
                            launchSingleTop = true
                        }
                    },
                    onShowMessage = { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                )
            }

            composable(AppDestination.TOURNAMENT.route) {
                TournamentsScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategorySelected = viewModel::selectCategory,
                    onMapFilterSelected = viewModel::selectMapFilter,
                    onTournamentClick = viewModel::openTournamentDetails,
                    onJoinTournament = viewModel::startTournamentRegistration
                )
            }

            composable(AppDestination.MATCHES.route) {
                MatchesScreen(
                    uiState = uiState,
                    onBrowseTournaments = { navigateToTab(AppDestination.TOURNAMENT) },
                    onTournamentClick = viewModel::openTournamentDetails,
                    onCopyCredential = copyCredential
                )
            }

            composable(AppDestination.WALLET.route) {
                WalletScreen(
                    uiState = uiState,
                    onSubmitDepositRequest = viewModel::submitDepositRequest,
                    onSubmitWithdrawalRequest = viewModel::submitWithdrawalRequest,
                    onShowMessage = { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                )
            }

            composable(AppDestination.PROFILE.route) {
                ProfileScreen(
                    uiState = uiState,
                    onToggleNotifications = viewModel::toggleNotifications,
                    onUpdateProfileDetails = viewModel::updatePlayerProfileDetails,
                    onSubmitSupportRequest = viewModel::submitSupportRequest,
                    onOpenAdminPortal = {
                        navController.navigate(ROUTE_ADMIN) {
                            launchSingleTop = true
                        }
                    },
                    onLogout = viewModel::logoutPlayer,
                    onShowMessage = { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                )
            }

            composable(ROUTE_ADMIN) {
                if (!uiState.adminSession.isAuthenticated) {
                    AdminAuthScreen(
                        adminSession = uiState.adminSession,
                        onSetupAdmin = viewModel::setupInitialAdmin,
                        onLoginAdmin = viewModel::authenticateAdmin,
                        onClearError = viewModel::clearAdminAuthError,
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    AdminPanelScreen(
                        uiState = uiState,
                        onSelectTab = viewModel::selectAdminTab,
                        onExitToPlayerApp = { navController.popBackStack() },
                        onSignOutAdmin = viewModel::signOutAdmin,
                        onRotatePasscode = viewModel::rotateAdminPasscode,
                        onSaveTournament = viewModel::adminSaveTournament,
                        onDeleteTournament = viewModel::adminDeleteTournament,
                        onSetRoomCredentials = viewModel::adminSetRoomCredentials,
                        onUpdateRegistrationStatus = viewModel::adminUpdateRegistrationStatus,
                        onRecordRegistrationKills = viewModel::adminRecordRegistrationKills,
                        onPublishMatchResult = viewModel::adminPublishMatchResult,
                        onSaveLeaderboardEntry = viewModel::adminSaveLeaderboardEntry,
                        onDeleteLeaderboardEntry = viewModel::adminDeleteLeaderboardEntry,
                        onBanPlayer = viewModel::adminBanPlayer,
                        onUnbanPlayer = viewModel::adminUnbanPlayer,
                        onTogglePlayerVerified = viewModel::adminTogglePlayerVerified,
                        onAdjustVirtualCoins = viewModel::adminAdjustVirtualCoins,
                        onSaveUpiSettings = viewModel::adminSaveUpiSettings,
                        onSaveWithdrawalLimits = viewModel::adminSaveWithdrawalLimits,
                        onProcessDepositRequest = viewModel::adminProcessDepositRequest,
                        onProcessWithdrawalRequest = viewModel::adminProcessWithdrawalRequest,
                        onSendNotification = viewModel::adminSendNotification,
                        onReplySupportRequest = viewModel::adminReplySupportRequest
                    )
                }
            }
        }
    }
    }

    uiState.selectedTournamentForSheet?.let { tournament ->
        TournamentDetailSheet(
            tournament = tournament,
            participants = uiState.registrations.filter { it.tournamentId == tournament.id },
            onDismiss = viewModel::dismissTournamentDetails,
            onJoinClick = { viewModel.startTournamentRegistration(tournament.id) },
            onCopyCredential = copyCredential
        )
    }

    uiState.pendingRegistrationTournament?.let { tournament ->
        PlayerRegistrationDialog(
            tournament = tournament,
            player = uiState.player,
            onDismiss = viewModel::dismissTournamentRegistration,
            onConfirm = { gamerTag, freeFireUid, teamName, teamDetails ->
                viewModel.confirmTournamentRegistration(
                    tournamentId = tournament.id,
                    gamerTag = gamerTag,
                    freeFireUid = freeFireUid,
                    teamName = teamName,
                    teamDetails = teamDetails
                )
            }
        )
    }

    if (uiState.showNotificationsSheet) {
        NotificationsSheet(
            notifications = uiState.notifications,
            onDismiss = viewModel::dismissNotificationsSheet
        )
    }
}
