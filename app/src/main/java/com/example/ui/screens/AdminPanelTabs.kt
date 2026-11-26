package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GetApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AccountStatus
import com.example.model.AdminTab
import com.example.model.EsportsUiState
import com.example.model.LeaderboardEntry
import com.example.model.MatchLifecycle
import com.example.model.PlayerAccount
import com.example.model.SupportRequest
import com.example.model.SupportStatus
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EsportsTheme

@Composable
fun AdminOverviewTab(
    uiState: EsportsUiState,
    onCreateTournamentClick: () -> Unit,
    onNavigateTab: (AdminTab) -> Unit,
    onRotatePasscodeClick: () -> Unit
) {
    val colors = EsportsTheme.colors
    val openSupportCount = uiState.supportRequests.count { it.status != SupportStatus.RESOLVED }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "overview_header") {
            SectionHeader(title = "ADMIN DASHBOARD")
        }

        // KPI Row 1: Downloads/Installs & Total Player Money
        item(key = "kpi_row_1") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdminKpiCard(
                    title = "DOWNLOADS / USERS",
                    value = uiState.totalDownloadsCount.toString(),
                    subtitle = "${uiState.totalPlayersCount} registered • ${uiState.playerAccounts.count { it.status == AccountStatus.ACTIVE }} active",
                    icon = Icons.Filled.GetApp,
                    accent = colors.cyberCyan,
                    onClick = { onNavigateTab(AdminTab.PLAYERS) },
                    modifier = Modifier.weight(1f).testTag("kpi_total_players")
                )
                AdminKpiCard(
                    title = "ALL PLAYER ₹ HELD",
                    value = "₹${uiState.totalWalletMoneyHeld}",
                    subtitle = "Across ${uiState.totalPlayersCount} wallets",
                    icon = Icons.Filled.AccountBalanceWallet,
                    accent = colors.victoryGold,
                    onClick = { onNavigateTab(AdminTab.PLAYERS) },
                    modifier = Modifier.weight(1f).testTag("kpi_total_wallet_held")
                )
            }
        }

        // KPI Row 1B: First-Match Players, Total Kills & Tournaments
        item(key = "kpi_row_1b") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdminKpiCard(
                    title = "FIRST MATCH",
                    value = uiState.firstMatchPlayersCount.toString(),
                    subtitle = "Debut players",
                    icon = Icons.Filled.Star,
                    accent = colors.victoryGold,
                    onClick = { onNavigateTab(AdminTab.PLAYERS) },
                    modifier = Modifier.weight(1f).testTag("kpi_first_match")
                )
                AdminKpiCard(
                    title = "TOTAL KILLS",
                    value = uiState.totalKillsRecorded.toString(),
                    subtitle = "Auto-tracked",
                    icon = Icons.Filled.Whatshot,
                    accent = colors.hotRose,
                    onClick = { onNavigateTab(AdminTab.LEADERBOARD) },
                    modifier = Modifier.weight(1f).testTag("kpi_total_kills")
                )
                AdminKpiCard(
                    title = "TOURNAMENTS",
                    value = uiState.tournaments.size.toString(),
                    subtitle = "${uiState.totalJoinedPlayersCount} joined",
                    icon = Icons.Filled.EmojiEvents,
                    accent = colors.cyberCyan,
                    onClick = { onNavigateTab(AdminTab.TOURNAMENTS) },
                    modifier = Modifier.weight(1f).testTag("kpi_total_tournaments")
                )
            }
        }

        // KPI Row 2: Upcoming, Ongoing, Completed Matches
        item(key = "kpi_row_2") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdminKpiCard(
                    title = "UPCOMING",
                    value = uiState.upcomingMatchesCount.toString(),
                    subtitle = "Scheduled",
                    icon = Icons.Filled.Schedule,
                    accent = colors.electricBlue,
                    onClick = { onNavigateTab(AdminTab.TOURNAMENTS) },
                    modifier = Modifier.weight(1f).testTag("kpi_upcoming_matches")
                )
                AdminKpiCard(
                    title = "ONGOING",
                    value = uiState.ongoingMatchesCount.toString(),
                    subtitle = "Live now",
                    icon = Icons.Filled.PlayArrow,
                    accent = colors.liveEmerald,
                    onClick = { onNavigateTab(AdminTab.TOURNAMENTS) },
                    modifier = Modifier.weight(1f).testTag("kpi_ongoing_matches")
                )
                AdminKpiCard(
                    title = "COMPLETED",
                    value = uiState.completedMatchesCount.toString(),
                    subtitle = "Finished",
                    icon = Icons.Filled.CheckCircle,
                    accent = colors.neonPurple,
                    onClick = { onNavigateTab(AdminTab.LEADERBOARD) },
                    modifier = Modifier.weight(1f).testTag("kpi_completed_matches")
                )
            }
        }

        // Who is Playing Their First Match (Live Debut Tracker)
        item(key = "first_match_header") {
            SectionHeader(title = "WHO IS PLAYING FIRST MATCH (${uiState.firstMatchRegistrations.size})")
        }

        if (uiState.firstMatchRegistrations.isEmpty()) {
            item(key = "first_match_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No first-match debut players joined yet. Players joining their very first lobby appear here automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.firstMatchRegistrations.take(5),
                key = { "fm_${it.id}" }
            ) { reg ->
                val account = uiState.playerAccounts.firstOrNull { it.id == reg.playerId }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.victoryGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${reg.gamerTag} • ${reg.tournamentTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "UID: ${reg.freeFireUid} • ${reg.category.label} Slot #${reg.slotNumber} • Kills: ${reg.killsCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.cyberCyan
                            )
                        }
                        Text(
                            text = "₹${account?.coinBalance ?: 0}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.victoryGold
                        )
                    }
                }
            }
        }

        // Live Player Wallet & Kill Breakdown (Who Has How Much ₹)
        item(key = "wallet_breakdown_header") {
            SectionHeader(
                title = "PLAYER MONEY & KILLS (₹${uiState.totalWalletMoneyHeld})",
                actionLabel = "All Players",
                onActionClick = { onNavigateTab(AdminTab.PLAYERS) }
            )
        }

        if (uiState.playersSortedByBalance.isEmpty()) {
            item(key = "wallet_breakdown_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No registered players yet. Registered users, wallet balances (₹), and kills sync here automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.playersSortedByBalance.take(6),
                key = { "wb_${it.id}" }
            ) { account ->
                val isDebutActive = uiState.firstMatchRegistrations.any { it.playerId == account.id }
                Surface(
                    onClick = { onNavigateTab(AdminTab.PLAYERS) },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.gamerTag.ifBlank { account.email.substringBefore("@").uppercase() } +
                                    if (isDebutActive) " • 1ST MATCH" else "",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "UID: ${account.freeFireUid.ifBlank { "Unset" }} • Matches: ${account.matchesPlayed} • Kills: ${account.totalKills} (K/D ${account.kdRatio})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "₹${account.coinBalance}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.liveEmerald
                        )
                    }
                }
            }
        }

        item(key = "quick_actions_header") {
            SectionHeader(title = "QUICK COMMANDS")
        }

        item(key = "quick_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onCreateTournamentClick,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("admin_quick_create_tournament")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Match", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onNavigateTab(AdminTab.ALERTS_SUPPORT) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.neonPurple),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(
                            Icons.Filled.SupportAgent,
                            contentDescription = null,
                            tint = colors.cyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Support ($openSupportCount)", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { onNavigateTab(AdminTab.PAYOUTS_UPI) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.cyberCyan),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("admin_quick_payouts_upi")
                    ) {
                        Icon(
                            Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = colors.cyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val totalPending = uiState.pendingDepositsCount + uiState.pendingWithdrawalsCount
                        Text("Payouts ($totalPending)", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onRotatePasscodeClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Filled.Password,
                            contentDescription = null,
                            tint = colors.victoryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Passcode", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item(key = "firebase_readiness") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = colors.cyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Auto-Calculated Results & Owner Vault",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Downloads/users, debut match tracking, player wallet ₹ totals, kills, K/D ratios, per-kill rewards, and leaderboard points calculate automatically on this device in Room SQLite with PBKDF2-HMAC owner lock.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTournamentsTab(
    uiState: EsportsUiState,
    onCreateClick: () -> Unit,
    onEditClick: (Tournament) -> Unit,
    onDeleteClick: (Tournament) -> Unit,
    onSetRoomClick: (Tournament) -> Unit,
    onManageRegistrationsClick: (Tournament) -> Unit,
    onPublishResultsClick: (Tournament) -> Unit
) {
    val colors = EsportsTheme.colors
    var categoryFilter by remember { mutableStateOf(TournamentCategory.ALL) }
    var lifecycleFilter by remember { mutableStateOf<MatchLifecycle?>(null) }

    val filtered = remember(uiState.tournaments, categoryFilter, lifecycleFilter) {
        uiState.tournaments.filter { t ->
            val catOk = categoryFilter == TournamentCategory.ALL || t.category == categoryFilter
            val lifeOk = lifecycleFilter == null || t.lifecycle == lifecycleFilter
            catOk && lifeOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "tourney_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "MANAGE TOURNAMENTS",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onCreateClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_create_tournament_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item(key = "mode_filters") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                TournamentCategory.entries.forEach { mode ->
                    FilterChip(
                        selected = categoryFilter == mode,
                        onClick = { categoryFilter = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        item(key = "lifecycle_filters") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = lifecycleFilter == null,
                    onClick = { lifecycleFilter = null },
                    label = { Text("ALL STATES", style = MaterialTheme.typography.labelSmall) }
                )
                MatchLifecycle.entries.forEach { state ->
                    FilterChip(
                        selected = lifecycleFilter == state,
                        onClick = { lifecycleFilter = if (lifecycleFilter == state) null else state },
                        label = { Text(state.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "admin_tourneys_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No tournaments found. Tap New to create Solo (48/16), Duo, Squad, Lone Wolf, Custom, or 1v1 matches.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = filtered, key = { it.id }) { tournament ->
            val regCount = uiState.registrations.count { it.tournamentId == tournament.id }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tournament.category.label} • ${tournament.map.displayName} • ${tournament.lifecycle.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyberCyan
                        )
                        Row {
                            IconButton(onClick = { onEditClick(tournament) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Tournament", tint = colors.cyberCyan)
                            }
                            IconButton(onClick = { onDeleteClick(tournament) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Tournament", tint = colors.hotRose)
                            }
                        }
                    }

                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Joined: ${tournament.filledSlots}/${tournament.maxSlots} (${tournament.spotsLeft} left)  •  Prize: ₹${tournament.prizeCoins}  •  Entry: ${if (tournament.entryCoins == 0) "FREE" else "₹${tournament.entryCoins}"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.liveEmerald
                    )

                    if (tournament.roomId.isNotBlank()) {
                        Text(
                            text = "Room ID: ${tournament.roomId} | Pass: ${tournament.roomPassword} (${if (tournament.isRoomPublished) "Published" else "Draft"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tournament.isRoomPublished) colors.liveEmerald else colors.victoryGold
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { onSetRoomClick(tournament) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Room", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onManageRegistrationsClick(tournament) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Regs ($regCount)", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onPublishResultsClick(tournament) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.neonPurple),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Result", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun AdminLeaderboardTab(
    uiState: EsportsUiState,
    onAddOrEditEntry: (LeaderboardEntry?) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    val colors = EsportsTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "lb_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "LEADERBOARD RANKINGS", modifier = Modifier.weight(1f))
                Button(
                    onClick = { onAddOrEditEntry(null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (uiState.leaderboard.isEmpty()) {
            item(key = "admin_lb_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Leaderboard is empty. Rankings populate automatically when match results are published or added above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            itemsIndexed(items = uiState.leaderboard, key = { _, item -> item.id }) { index, entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(
                        1.dp,
                        if (index == 0) colors.victoryGold.copy(alpha = 0.7f) else colors.navyBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == 0) colors.victoryGold.copy(alpha = 0.22f)
                                    else colors.navyElevated
                                )
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (index == 0) colors.victoryGold else colors.cyberCyan
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.gamerTag,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${entry.booyahs} Booyahs • ${entry.totalKills} Kills • ${entry.points} PTS",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onAddOrEditEntry(entry) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit entry", tint = colors.cyberCyan)
                        }
                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete entry", tint = colors.hotRose)
                        }
                    }
                }
            }
        }

        item(key = "results_header") {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(title = "PUBLISHED MATCH RESULTS")
        }

        if (uiState.matchResults.isEmpty()) {
            item(key = "admin_results_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No match results published yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(items = uiState.matchResults, key = { it.id }) { result ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(result.tournamentTitle, style = MaterialTheme.typography.titleSmall, color = colors.cyberCyan)
                            Text(result.publishedAtLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Booyah: ${result.winnerTag} • Runner-up: ${result.runnerUpTag}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Top Fragger: ${result.topFraggerTag} (${result.topFraggerKills} kills) • Prize Pool: ₹${result.prizeCoinsAwarded}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.victoryGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPlayersCoinsTab(
    uiState: EsportsUiState,
    onBanPlayerClick: (PlayerAccount) -> Unit,
    onUnbanPlayer: (String) -> Unit,
    onToggleVerified: (String) -> Unit,
    onManageCoinsClick: (PlayerAccount) -> Unit
) {
    val colors = EsportsTheme.colors
    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }
    val firstMatchPlayerIds = remember(uiState.firstMatchRegistrations) {
        uiState.firstMatchRegistrations.map { it.playerId }.toSet()
    }
    val filteredPlayers = remember(uiState.playerAccounts, search, filterMode, firstMatchPlayerIds) {
        uiState.playerAccounts.filter { acc ->
            val matchQuery = search.isBlank() ||
                acc.gamerTag.contains(search, ignoreCase = true) ||
                acc.freeFireUid.contains(search, ignoreCase = true) ||
                acc.phoneNumber.contains(search, ignoreCase = true) ||
                acc.email.contains(search, ignoreCase = true)
            val matchFilter = when (filterMode) {
                "HAS_MONEY" -> acc.coinBalance > 0
                "FIRST_MATCH" -> acc.id in firstMatchPlayerIds
                "HAS_KILLS" -> acc.totalKills > 0
                else -> true
            }
            matchQuery && matchFilter
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "players_header") {
            SectionHeader(title = "PLAYERS, BALANCES (₹${uiState.totalWalletMoneyHeld}) & KILLS")
        }

        item(key = "player_summary_strip") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Downloads: ${uiState.totalDownloadsCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberCyan
                    )
                    Text(
                        text = "1st Match: ${uiState.firstMatchPlayersCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.victoryGold
                    )
                    Text(
                        text = "Total Kills: ${uiState.totalKillsRecorded}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.hotRose
                    )
                }
            }
        }

        item(key = "player_filter_chips") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf(
                    "ALL" to "All (${uiState.playerAccounts.size})",
                    "HAS_MONEY" to "Has ₹ (${uiState.playerAccounts.count { it.coinBalance > 0 }})",
                    "FIRST_MATCH" to "First Match (${firstMatchPlayerIds.size})",
                    "HAS_KILLS" to "Has Kills (${uiState.playerAccounts.count { it.totalKills > 0 }})"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterMode == key,
                        onClick = { filterMode = key },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        item(key = "player_search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search IGN, FF UID, Email, or Phone...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.cyberCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.navySurface,
                    unfocusedContainerColor = colors.navySurface,
                    focusedBorderColor = colors.cyberCyan,
                    unfocusedBorderColor = colors.navyBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(items = filteredPlayers, key = { it.id }) { account ->
            val isDebutPlayer = account.id in firstMatchPlayerIds
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(
                    1.dp,
                    if (account.status == AccountStatus.BANNED) colors.hotRose.copy(alpha = 0.6f)
                    else colors.navyBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = account.gamerTag.ifBlank { account.email.substringBefore("@").uppercase() },
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (account.isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified Player",
                                    tint = colors.cyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isDebutPlayer) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "1ST MATCH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.victoryGold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (account.status) {
                                AccountStatus.ACTIVE -> colors.liveEmerald.copy(alpha = 0.2f)
                                AccountStatus.SUSPENDED -> colors.victoryGold.copy(alpha = 0.2f)
                                AccountStatus.BANNED -> colors.hotRose.copy(alpha = 0.2f)
                            }
                        ) {
                            Text(
                                text = account.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (account.status) {
                                    AccountStatus.ACTIVE -> colors.liveEmerald
                                    AccountStatus.SUSPENDED -> colors.victoryGold
                                    AccountStatus.BANNED -> colors.hotRose
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "${account.email.ifBlank { "No Email" }} • ${account.phoneNumber.ifBlank { "No Phone" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.cyberCyan
                    )
                    Text(
                        text = "UID: ${account.freeFireUid.ifBlank { "Unset" }} • Wallet: ₹${account.coinBalance} • Kills: ${account.totalKills} • Matches: ${account.matchesPlayed} • Booyahs: ${account.booyahs}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (account.referralCode.isNotBlank()) {
                        Text(
                            text = "Ref Code: ${account.referralCode} • Invites: ${account.referralCount} (Earned ₹${account.referralEarningsCoins})${if (account.referredByCode.isNotBlank()) " • By: ${account.referredByCode}" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.victoryGold
                        )
                    }

                    if (account.status == AccountStatus.BANNED && account.banReason.isNotBlank()) {
                        Text(
                            text = "Ban Reason: ${account.banReason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.hotRose
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onManageCoinsClick(account) },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Wallet ₹", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onToggleVerified(account.id) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (account.isVerified) "Unverify" else "Verify", style = MaterialTheme.typography.labelSmall)
                        }
                        if (account.status == AccountStatus.BANNED || account.status == AccountStatus.SUSPENDED) {
                            Button(
                                onClick = { onUnbanPlayer(account.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.liveEmerald),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Unban", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onBanPlayerClick(account) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Block, contentDescription = null, tint = colors.hotRose, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Ban", style = MaterialTheme.typography.labelSmall, color = colors.hotRose)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAlertsSupportTab(
    uiState: EsportsUiState,
    onSendNotification: (title: String, message: String, audience: String, isImportant: Boolean) -> Unit,
    onReplySupportClick: (SupportRequest) -> Unit
) {
    val colors = EsportsTheme.colors
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("All Players") }
    var isImportant by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "notif_composer_header") {
            SectionHeader(title = "SEND NOTIFICATIONS")
        }

        item(key = "notif_composer") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Announcement Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Notification Message") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "All Players",
                            "SOLO Lobby",
                            "DUO Lobby",
                            "SQUAD Lobby",
                            "LONE WOLF",
                            "CUSTOM",
                            "1V1"
                        ).forEach { target ->
                            FilterChip(
                                selected = audience == target,
                                onClick = { audience = target },
                                label = { Text(target, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Priority Highlight", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = isImportant, onCheckedChange = { isImportant = it })
                    }
                    Button(
                        onClick = {
                            onSendNotification(title, message, audience, isImportant)
                            title = ""
                            message = ""
                        },
                        enabled = title.trim().length >= 3 && message.trim().length >= 5,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("BROADCAST NOTIFICATION", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item(key = "support_header") {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "SUPPORT REQUESTS (${uiState.supportRequests.size})")
        }

        item(key = "admin_helpline_info") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "OFFICIAL HELPLINE & SOCIAL CHANNELS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberCyan
                    )
                    Text(
                        text = "WhatsApp: +91 9732066695  •  Email: sanjaymandi290@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "YouTube: @HIT444.live9  •  Instagram: @hit444.live",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.victoryGold
                    )
                }
            }
        }

        items(items = uiState.supportRequests, key = { it.id }) { req ->
            Surface(
                onClick = { onReplySupportClick(req) },
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${req.gamerTag} • ${req.category}", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                        Text(
                            text = req.status.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = when (req.status) {
                                SupportStatus.OPEN -> colors.hotRose
                                SupportStatus.IN_PROGRESS -> colors.victoryGold
                                SupportStatus.RESOLVED -> colors.liveEmerald
                            }
                        )
                    }
                    Text(req.subject, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(req.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (req.adminReply.isNotBlank()) {
                        Text(
                            text = "Admin Reply: ${req.adminReply}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.liveEmerald
                        )
                    }
                }
            }
        }

        item(key = "sent_notifs_header") {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "RECENT SENT ALERTS")
        }

        items(items = uiState.notifications, key = { it.id }) { notif ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.cyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(notif.title, style = MaterialTheme.typography.titleSmall)
                        Text("${notif.audienceLabel} • ${notif.timestampLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.navyBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
