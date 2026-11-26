package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AdminTab
import com.example.model.DepositRequest
import com.example.model.EsportsUiState
import com.example.model.GameMap
import com.example.model.LeaderboardEntry
import com.example.model.MatchLifecycle
import com.example.model.PlayerAccount
import com.example.model.PlayerKillResultInput
import com.example.model.RegistrationStatus
import com.example.model.SupportRequest
import com.example.model.SupportStatus
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.model.WithdrawalRequest
import com.example.ui.theme.EsportsTheme

@Composable
fun AdminPanelScreen(
    uiState: EsportsUiState,
    onSelectTab: (AdminTab) -> Unit,
    onExitToPlayerApp: () -> Unit,
    onSignOutAdmin: () -> Unit,
    onRotatePasscode: (String, String, String) -> Unit,
    onSaveTournament: (
        editingId: String?,
        title: String,
        subtitle: String,
        category: TournamentCategory,
        map: GameMap,
        entryCoins: Int,
        prizeCoins: Int,
        perKillCoins: Int,
        maxSlots: Int,
        startTimeLabel: String,
        lifecycle: MatchLifecycle,
        isFeatured: Boolean
    ) -> Unit,
    onDeleteTournament: (String) -> Unit,
    onSetRoomCredentials: (String, String, String, Boolean) -> Unit,
    onUpdateRegistrationStatus: (String, RegistrationStatus) -> Unit,
    onRecordRegistrationKills: (String, String, Int) -> Unit,
    onPublishMatchResult: (String, String, String, String, Int, List<PlayerKillResultInput>) -> Unit,
    onSaveLeaderboardEntry: (String?, String, String, String, Int, Int, Int) -> Unit,
    onDeleteLeaderboardEntry: (String) -> Unit,
    onBanPlayer: (String, String) -> Unit,
    onUnbanPlayer: (String) -> Unit,
    onTogglePlayerVerified: (String) -> Unit,
    onAdjustVirtualCoins: (String, Int, String) -> Unit,
    onSaveUpiSettings: (String, String, Boolean) -> Unit,
    onSaveWithdrawalLimits: (Int, Int, Int, Int, Int, Int) -> Unit,
    onProcessDepositRequest: (String, Boolean, String) -> Unit,
    onProcessWithdrawalRequest: (String, Boolean, String) -> Unit,
    onSendNotification: (String, String, String, Boolean) -> Unit,
    onReplySupportRequest: (String, String, SupportStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors

    var showTournamentEditor by remember { mutableStateOf(false) }
    var editingTournament by remember { mutableStateOf<Tournament?>(null) }
    var deletingTournament by remember { mutableStateOf<Tournament?>(null) }
    var roomTournament by remember { mutableStateOf<Tournament?>(null) }
    var registrationsTournament by remember { mutableStateOf<Tournament?>(null) }
    var publishResultTournament by remember { mutableStateOf<Tournament?>(null) }
    var editingLeaderboardPair by remember { mutableStateOf<Pair<Boolean, LeaderboardEntry?>>(false to null) }
    var coinPlayer by remember { mutableStateOf<PlayerAccount?>(null) }
    var banningPlayer by remember { mutableStateOf<PlayerAccount?>(null) }
    var showUpiDialog by remember { mutableStateOf(false) }
    var showLimitsDialog by remember { mutableStateOf(false) }
    var reviewingDeposit by remember { mutableStateOf<DepositRequest?>(null) }
    var reviewingWithdrawal by remember { mutableStateOf<WithdrawalRequest?>(null) }
    var replyingSupport by remember { mutableStateOf<SupportRequest?>(null) }
    var showRotatePasscode by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(colors.navyVoid.copy(alpha = 0.72f))
            .testTag("admin_panel_screen")
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Admin Console Header Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.navyDeep)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onExitToPlayerApp,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.navySurface)
                            .testTag("admin_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to App",
                            tint = colors.cyberCyan
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = colors.neonPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "ADMIN CONSOLE",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = uiState.adminSession.authorizedAdminEmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.liveEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onSignOutAdmin,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.hotRose.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_signout_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Lock Admin",
                            tint = colors.hotRose,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lock", style = MaterialTheme.typography.labelMedium, color = colors.hotRose)
                    }
                }
            }

            // Admin Tab Bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.navyDeep)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = uiState.selectedAdminTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.electricBlue else colors.navySurface,
                        border = BorderStroke(1.dp, if (selected) colors.cyberCyan else colors.navyBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_tab_${tab.name.lowercase()}")
                    ) {
                        Box(
                            modifier = if (selected) {
                                Modifier.background(Brush.horizontalGradient(listOf(colors.electricBlue, colors.neonPurple)))
                            } else {
                                Modifier
                            }
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.navyBorder)

            // Active Admin Tab Content
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.selectedAdminTab) {
                    AdminTab.OVERVIEW -> AdminOverviewTab(
                        uiState = uiState,
                        onCreateTournamentClick = {
                            editingTournament = null
                            showTournamentEditor = true
                        },
                        onNavigateTab = onSelectTab,
                        onRotatePasscodeClick = { showRotatePasscode = true }
                    )

                    AdminTab.TOURNAMENTS -> AdminTournamentsTab(
                        uiState = uiState,
                        onCreateClick = {
                            editingTournament = null
                            showTournamentEditor = true
                        },
                        onEditClick = {
                            editingTournament = it
                            showTournamentEditor = true
                        },
                        onDeleteClick = { deletingTournament = it },
                        onSetRoomClick = { roomTournament = it },
                        onManageRegistrationsClick = { registrationsTournament = it },
                        onPublishResultsClick = { publishResultTournament = it }
                    )

                    AdminTab.LEADERBOARD -> AdminLeaderboardTab(
                        uiState = uiState,
                        onAddOrEditEntry = { entry -> editingLeaderboardPair = true to entry },
                        onDeleteEntry = onDeleteLeaderboardEntry
                    )

                    AdminTab.PLAYERS -> AdminPlayersCoinsTab(
                        uiState = uiState,
                        onBanPlayerClick = { banningPlayer = it },
                        onUnbanPlayer = onUnbanPlayer,
                        onToggleVerified = onTogglePlayerVerified,
                        onManageCoinsClick = { coinPlayer = it }
                    )

                    AdminTab.PAYOUTS_UPI -> AdminPayoutsUpiTab(
                        uiState = uiState,
                        onEditUpiClick = { showUpiDialog = true },
                        onEditLimitsClick = { showLimitsDialog = true },
                        onReviewDepositClick = { reviewingDeposit = it },
                        onReviewWithdrawalClick = { reviewingWithdrawal = it }
                    )

                    AdminTab.ALERTS_SUPPORT -> AdminAlertsSupportTab(
                        uiState = uiState,
                        onSendNotification = onSendNotification,
                        onReplySupportClick = { replyingSupport = it }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (showTournamentEditor) {
        TournamentEditorDialog(
            initial = editingTournament,
            onDismiss = { showTournamentEditor = false },
            onSave = { id, title, subtitle, category, map, entry, prize, perKill, maxSlots, startTime, lifecycle, featured ->
                onSaveTournament(id, title, subtitle, category, map, entry, prize, perKill, maxSlots, startTime, lifecycle, featured)
                showTournamentEditor = false
            }
        )
    }

    deletingTournament?.let { t ->
        ConfirmDeleteTournamentDialog(
            tournament = t,
            onDismiss = { deletingTournament = null },
            onConfirm = {
                onDeleteTournament(t.id)
                deletingTournament = null
            }
        )
    }

    roomTournament?.let { t ->
        RoomCredentialsDialog(
            tournament = t,
            onDismiss = { roomTournament = null },
            onSave = { roomId, pass, publish ->
                onSetRoomCredentials(t.id, roomId, pass, publish)
                roomTournament = null
            }
        )
    }

    registrationsTournament?.let { t ->
        RegistrationsDialog(
            tournament = t,
            registrations = uiState.registrations,
            onUpdateStatus = onUpdateRegistrationStatus,
            onRecordKills = { regId, kills -> onRecordRegistrationKills(t.id, regId, kills) },
            onDismiss = { registrationsTournament = null }
        )
    }

    publishResultTournament?.let { t ->
        PublishResultDialog(
            tournament = t,
            registrations = uiState.registrations,
            onDismiss = { publishResultTournament = null },
            onPublish = { winner, runnerUp, fragger, kills, inputs ->
                onPublishMatchResult(t.id, winner, runnerUp, fragger, kills, inputs)
                publishResultTournament = null
            }
        )
    }

    if (editingLeaderboardPair.first) {
        LeaderboardEditorDialog(
            initial = editingLeaderboardPair.second,
            onDismiss = { editingLeaderboardPair = false to null },
            onSave = { id, tag, uid, clan, booyahs, kills, points ->
                onSaveLeaderboardEntry(id, tag, uid, clan, booyahs, kills, points)
                editingLeaderboardPair = false to null
            }
        )
    }

    coinPlayer?.let { player ->
        ManageCoinsDialog(
            player = player,
            onDismiss = { coinPlayer = null },
            onApply = { delta, reason ->
                onAdjustVirtualCoins(player.id, delta, reason)
                coinPlayer = null
            }
        )
    }

    banningPlayer?.let { player ->
        BanPlayerDialog(
            player = player,
            onDismiss = { banningPlayer = null },
            onBan = { reason ->
                onBanPlayer(player.id, reason)
                banningPlayer = null
            }
        )
    }

    if (showUpiDialog) {
        UpiSettingsDialog(
            initial = uiState.upiSettings,
            onDismiss = { showUpiDialog = false },
            onSave = { upiId, displayName, showOnWallet ->
                onSaveUpiSettings(upiId, displayName, showOnWallet)
                showUpiDialog = false
            }
        )
    }

    if (showLimitsDialog) {
        WithdrawalLimitsDialog(
            initial = uiState.withdrawalLimits,
            onDismiss = { showLimitsDialog = false },
            onSave = { minCoins, maxCoins, dailyLimit, minDeposit, maxDeposit, referralBonus ->
                onSaveWithdrawalLimits(minCoins, maxCoins, dailyLimit, minDeposit, maxDeposit, referralBonus)
                showLimitsDialog = false
            }
        )
    }

    reviewingDeposit?.let { dep ->
        ProcessDepositDialog(
            request = dep,
            onDismiss = { reviewingDeposit = null },
            onProcess = { approve, note ->
                onProcessDepositRequest(dep.id, approve, note)
                reviewingDeposit = null
            }
        )
    }

    reviewingWithdrawal?.let { req ->
        ProcessWithdrawalDialog(
            request = req,
            onDismiss = { reviewingWithdrawal = null },
            onProcess = { approve, note ->
                onProcessWithdrawalRequest(req.id, approve, note)
                reviewingWithdrawal = null
            }
        )
    }

    replyingSupport?.let { req ->
        ReplySupportDialog(
            request = req,
            onDismiss = { replyingSupport = null },
            onSubmit = { reply, status ->
                onReplySupportRequest(req.id, reply, status)
                replyingSupport = null
            }
        )
    }

    if (showRotatePasscode) {
        RotatePasscodeDialog(
            onDismiss = { showRotatePasscode = false },
            onSave = { cur, next, confirm ->
                onRotatePasscode(cur, next, confirm)
                showRotatePasscode = false
            }
        )
    }
}
