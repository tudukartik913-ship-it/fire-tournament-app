package com.example.ui.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.QrCode2
import com.example.R
import com.example.model.DepositRequest
import com.example.model.DepositStatus
import com.example.model.EsportsUiState
import com.example.model.GameMap
import com.example.model.PlayerProfile
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.model.WithdrawalLimitSettings
import com.example.model.WithdrawalStatus
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.OfficialSocialChannelsCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentCard
import com.example.ui.theme.EsportsTheme
import com.example.util.SupportContactHelper

@Composable
fun TournamentsScreen(
    uiState: EsportsUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (TournamentCategory) -> Unit,
    onMapFilterSelected: (GameMap?) -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onJoinTournament: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val categoryCounts = remember(uiState.tournaments) {
        TournamentCategory.entries.associateWith { category ->
            if (category == TournamentCategory.ALL) {
                uiState.tournaments.size
            } else {
                uiState.tournaments.count { it.category == category }
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .testTag("tournaments_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "title") {
                SectionHeader(title = "ALL TOURNAMENTS")
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search Free Fire tournaments or maps...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colors.cyberCyan
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.navySurface,
                        unfocusedContainerColor = colors.navySurface,
                        focusedBorderColor = colors.cyberCyan,
                        unfocusedBorderColor = colors.navyBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tournament_search_input")
                )
            }

            item(key = "categories") {
                CategoryFilterRow(
                    selectedCategory = uiState.selectedCategory,
                    counts = categoryCounts,
                    onCategorySelected = onCategorySelected
                )
            }

            item(key = "map_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameMap.entries.forEach { map ->
                        val selected = uiState.selectedMapFilter == map
                        FilterChip(
                            selected = selected,
                            onClick = { onMapFilterSelected(map) },
                            label = {
                                Text(
                                    text = map.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.navySurface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = colors.neonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = colors.cyberCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = colors.navyBorder,
                                selectedBorderColor = colors.neonPurple
                            )
                        )
                    }
                }
            }

            val filtered = uiState.filteredUpcomingTournaments
            if (filtered.isEmpty()) {
                item(key = "empty_filtered") {
                    Surface(
                        color = colors.navySurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = colors.neonPurple,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No tournaments match your filter.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing the map filter or search query.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(items = filtered, key = { it.id }) { tournament ->
                    TournamentCard(
                        tournament = tournament,
                        onCardClick = { onTournamentClick(tournament) },
                        onJoinClick = { onJoinTournament(tournament.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun WalletScreen(
    uiState: EsportsUiState,
    onSubmitDepositRequest: (Int, String) -> Unit,
    onSubmitWithdrawalRequest: (Int, String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val context = LocalContext.current
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showWithdrawalDialog by remember { mutableStateOf(false) }
    val playerDeposits = remember(uiState.depositRequests, uiState.player.id) {
        uiState.depositRequests.filter { it.playerId == uiState.player.id }
    }
    val playerRequests = remember(uiState.withdrawalRequests, uiState.player.id) {
        uiState.withdrawalRequests.filter { it.playerId == uiState.player.id }
    }
    val limits = uiState.withdrawalLimits
    val upi = uiState.upiSettings

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .testTag("wallet_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "wallet_header") {
                SectionHeader(title = "ARENA WALLET (₹1 = ₹1)")
            }

            item(key = "balance_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(colors.electricBlue, colors.neonPurple))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colors.electricBlue.copy(alpha = 0.28f),
                                        colors.navySurface,
                                        colors.neonPurple.copy(alpha = 0.30f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "WALLET BALANCE (₹1 = ₹1)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = colors.victoryGold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "₹${uiState.player.coinBalance}",
                                style = MaterialTheme.typography.displaySmall,
                                color = colors.victoryGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Add Money: ₹${limits.minDepositCoins}–₹${limits.maxDepositCoins} via PhonePe/UPI • Withdraw: ₹${limits.minCoins}–₹${limits.maxCoins}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { showAddMoneyDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.liveEmerald,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_buy_coins_dialog_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCode2,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ADD MONEY (₹)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showWithdrawalDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_withdrawal_dialog_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = colors.cyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "WITHDRAW (₹)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.cyberCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (upi.showOnWalletScreen) {
                item(key = "admin_upi_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.neonPurple.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_admin_upi_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "OFFICIAL PHONEPE / UPI QR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.cyberCyan
                                )
                                Text(
                                    text = "₹${limits.minDepositCoins}–₹${limits.maxDepositCoins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.victoryGold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clickable { showAddMoneyDialog = true }
                                        .testTag("wallet_phonepe_qr_preview")
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_phonepe_qr),
                                        contentDescription = stringResource(id = R.string.cd_phonepe_qr),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = upi.adminUpiId.ifBlank { SupportContactHelper.OFFICIAL_UPI_ID },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = upi.displayName.ifBlank { SupportContactHelper.OFFICIAL_UPI_NAME },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.liveEmerald
                                    )
                                    Text(
                                        text = "Scan QR or pay via PhonePe, then submit your 12-digit UTR number.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val targetUpi = upi.adminUpiId.ifBlank { SupportContactHelper.OFFICIAL_UPI_ID }
                                        SupportContactHelper.copyToClipboard(context, "PhonePe UPI ID", targetUpi)
                                        onShowMessage("UPI ID $targetUpi copied")
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, colors.navyBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_upi_id_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        tint = colors.cyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy UPI", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = { showAddMoneyDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("enter_utr_button")
                                ) {
                                    Text("Pay & Submit UTR", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "wallet_refer_card") {
                ReferAndEarnCard(
                    player = uiState.player,
                    bonusInr = limits.referralBonusCoins,
                    onCopyCode = { code ->
                        SupportContactHelper.copyToClipboard(context, "Referral Code", code)
                        onShowMessage("Referral code $code copied!")
                    },
                    onShareInvite = { code ->
                        SupportContactHelper.shareReferralInvite(
                            context = context,
                            referralCode = code,
                            bonusInr = limits.referralBonusCoins,
                            onFeedback = onShowMessage
                        )
                    }
                )
            }

            item(key = "compliance_notice") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.victoryGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = colors.victoryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "UTR Verification & Limits",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.victoryGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = upi.complianceNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (playerDeposits.isNotEmpty()) {
                item(key = "deposit_requests_header") {
                    SectionHeader(title = "MY DEPOSIT REQUESTS (${playerDeposits.size})")
                }
                items(items = playerDeposits, key = { it.id }) { dep ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "₹${dep.coinsRequested}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = dep.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (dep.status) {
                                        DepositStatus.PENDING -> colors.victoryGold
                                        DepositStatus.APPROVED -> colors.liveEmerald
                                        DepositStatus.REJECTED -> colors.hotRose
                                    }
                                )
                            }
                            Text(
                                text = "UTR: ${dep.utrNumber} • To ${dep.upiIdPaidTo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.cyberCyan
                            )
                            Text(
                                text = "${dep.requestedAtLabel} • ${dep.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (playerRequests.isNotEmpty()) {
                item(key = "withdrawal_requests_header") {
                    SectionHeader(title = "MY WITHDRAWAL REQUESTS (${playerRequests.size})")
                }
                items(items = playerRequests, key = { it.id }) { req ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "₹${req.coinsRequested} -> ${req.destinationUpiId}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = req.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (req.status) {
                                        WithdrawalStatus.PENDING -> colors.victoryGold
                                        WithdrawalStatus.APPROVED -> colors.liveEmerald
                                        WithdrawalStatus.REJECTED -> colors.hotRose
                                    }
                                )
                            }
                            Text(
                                text = "${req.requestedAtLabel} • ${req.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "tx_header") {
                SectionHeader(title = "WALLET TRANSACTIONS (₹)")
            }

            if (uiState.coinTransactions.isEmpty()) {
                item(key = "tx_empty") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No transactions yet. Add money via PhonePe or join a tournament!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(items = uiState.coinTransactions, key = { it.id }) { tx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (tx.isCredit) colors.liveEmerald.copy(alpha = 0.16f)
                                        else colors.hotRose.copy(alpha = 0.16f)
                                    )
                            ) {
                                Icon(
                                    imageVector = if (tx.isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                    contentDescription = null,
                                    tint = if (tx.isCredit) colors.liveEmerald else colors.hotRose,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = tx.timestamp,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (tx.isCredit) "+₹${tx.coins}" else "-₹${tx.coins}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (tx.isCredit) colors.liveEmerald else colors.hotRose
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddMoneyDialog) {
        AddMoneyDepositDialog(
            upiId = upi.adminUpiId.ifBlank { SupportContactHelper.OFFICIAL_UPI_ID },
            payeeName = upi.displayName.ifBlank { SupportContactHelper.OFFICIAL_UPI_NAME },
            limits = limits,
            onDismiss = { showAddMoneyDialog = false },
            onCopyUpi = { copiedUpi ->
                SupportContactHelper.copyToClipboard(context, "PhonePe UPI ID", copiedUpi)
                onShowMessage("UPI ID $copiedUpi copied")
            },
            onSubmitUtr = { amount, utr ->
                onSubmitDepositRequest(amount, utr)
                showAddMoneyDialog = false
            },
            onFeedback = onShowMessage
        )
    }

    if (showWithdrawalDialog) {
        SubmitWithdrawalDialog(
            limits = uiState.withdrawalLimits,
            currentBalance = uiState.player.coinBalance,
            onDismiss = { showWithdrawalDialog = false },
            onSubmit = { amount, destUpi ->
                onSubmitWithdrawalRequest(amount, destUpi)
                showWithdrawalDialog = false
            }
        )
    }
}

@Composable
fun ProfileScreen(
    uiState: EsportsUiState,
    onToggleNotifications: () -> Unit,
    onUpdateProfileDetails: (String, String, String) -> Unit,
    onSubmitSupportRequest: (String, String, String) -> Unit,
    onOpenAdminPortal: () -> Unit,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val context = LocalContext.current
    val player = uiState.player
    var showSupportDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_banner") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.electricBlue.copy(alpha = 0.2f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(colors.electricBlue, colors.neonPurple, colors.cyberCyan, colors.electricBlue)
                                    )
                                )
                                .padding(3.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_player_avatar),
                                contentDescription = "Player Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = player.gamerTag.ifBlank { "SET PLAYER IGN" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.neonPurple.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, colors.neonPurple)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = colors.vividViolet,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = player.rankTier,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            if (player.clanName.isNotBlank()) {
                                Text(
                                    text = player.clanName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.cyberCyan
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (player.freeFireUid.isBlank()) {
                                "Tap Edit IGN & Free Fire UID below to configure your profile"
                            } else {
                                "Free Fire UID: ${player.freeFireUid}  •  Level ${player.level}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (player.email.isNotBlank() || player.phoneNumber.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${player.email} • +91 ${player.phoneNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyberCyan
                            )
                        }
                    }
                }
            }

            item(key = "stats_header") {
                SectionHeader(title = "CAREER STATS")
            }

            item(key = "stats_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProfileStatCard(
                            label = "BOOYAHS",
                            value = player.booyahs.toString(),
                            accent = colors.victoryGold,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            label = "K/D RATIO",
                            value = player.kdRatio,
                            accent = colors.cyberCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProfileStatCard(
                            label = "TOTAL KILLS",
                            value = player.totalKills.toString(),
                            accent = colors.neonPurple,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            label = "MATCHES",
                            value = player.matchesPlayed.toString(),
                            accent = colors.electricBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "profile_refer_card") {
                ReferAndEarnCard(
                    player = player,
                    bonusInr = uiState.withdrawalLimits.referralBonusCoins,
                    onCopyCode = { code ->
                        SupportContactHelper.copyToClipboard(context, "Referral Code", code)
                        onShowMessage("Referral code $code copied!")
                    },
                    onShareInvite = { code ->
                        SupportContactHelper.shareReferralInvite(
                            context = context,
                            referralCode = code,
                            bonusInr = uiState.withdrawalLimits.referralBonusCoins,
                            onFeedback = onShowMessage
                        )
                    }
                )
            }

            item(key = "settings_header") {
                SectionHeader(title = "PREFERENCES & PORTALS")
            }

            item(key = "alerts_toggle") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = colors.cyberCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Room ID & Match Alerts",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Notify 15 mins before lobby starts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = { onToggleNotifications() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = colors.electricBlue,
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                uncheckedTrackColor = colors.navyDeep
                            )
                        )
                    }
                }
            }

            item(key = "edit_profile_entry") {
                Surface(
                    onClick = { showEditProfileDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("edit_profile_uid_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = colors.cyberCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Edit IGN & Free Fire UID",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (player.freeFireUid.isBlank()) {
                                    "Not set yet — enter your IGN and Free Fire UID"
                                } else {
                                    "UID: ${player.freeFireUid}${if (player.clanName.isNotBlank()) " • Clan: ${player.clanName}" else ""}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "support_entry") {
                Surface(
                    onClick = { showSupportDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_support_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            tint = colors.cyberCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Help & Support Desk",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Submit ticket or contact helpline directly",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "helpline_card") {
                OfficialHelplineCard(
                    onWhatsAppClick = {
                        SupportContactHelper.openWhatsAppSupport(
                            context = context,
                            player = player,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyWhatsApp = {
                        SupportContactHelper.copyToClipboard(
                            context,
                            "WhatsApp Helpline",
                            SupportContactHelper.HELPLINE_WHATSAPP_DISPLAY
                        )
                        onShowMessage("WhatsApp helpline ${SupportContactHelper.HELPLINE_WHATSAPP_DISPLAY} copied")
                    },
                    onEmailClick = {
                        SupportContactHelper.openEmailSupport(
                            context = context,
                            player = player,
                            onFeedback = onShowMessage
                        )
                    },
                    onCopyEmail = {
                        SupportContactHelper.copyToClipboard(
                            context,
                            "Support Email",
                            SupportContactHelper.SUPPORT_EMAIL
                        )
                        onShowMessage("Support email ${SupportContactHelper.SUPPORT_EMAIL} copied")
                    }
                )
            }

            item(key = "profile_social_channels") {
                OfficialSocialChannelsCard(
                    onYouTubeClick = {
                        SupportContactHelper.openYouTubeChannel(context, onFeedback = onShowMessage)
                    },
                    onInstagramClick = {
                        SupportContactHelper.openInstagramProfile(context, onFeedback = onShowMessage)
                    }
                )
            }

            if (uiState.isOwnerAccount) {
                item(key = "admin_portal_entry") {
                    Surface(
                        onClick = onOpenAdminPortal,
                        shape = RoundedCornerShape(18.dp),
                        color = colors.navySurface,
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(listOf(colors.electricBlue, colors.neonPurple))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_admin_portal_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            colors.electricBlue.copy(alpha = 0.16f),
                                            colors.neonPurple.copy(alpha = 0.18f)
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.neonPurple.copy(alpha = 0.24f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = colors.cyberCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.admin_portal_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (uiState.adminSession.isAuthenticated) {
                                        "Session active • ${uiState.adminSession.authorizedAdminEmail}"
                                    } else {
                                        stringResource(id = R.string.admin_portal_subtitle)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.adminSession.isAuthenticated) {
                                        colors.liveEmerald
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.cyberCyan
                            )
                        }
                    }
                }
            }

            item(key = "logout_entry") {
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("player_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = colors.hotRose,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LOGOUT PLAYER ACCOUNT",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.hotRose
                    )
                }
            }

            item(key = "match_history_header") {
                SectionHeader(title = "MATCH HISTORY")
            }

            val myHistory = uiState.registrations.filter { it.playerId == player.id }
            if (myHistory.isEmpty()) {
                item(key = "match_history_empty") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No tournament match history yet. Join a Solo, Duo, or Squad match to track your record!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(items = myHistory, key = { it.id }) { reg ->
                    val linkedTournament = uiState.tournaments.firstOrNull { it.id == reg.tournamentId }
                    val linkedResult = uiState.matchResults.firstOrNull { it.tournamentId == reg.tournamentId }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.navySurface,
                        border = BorderStroke(1.dp, colors.navyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${reg.category.label} • ${reg.tournamentTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = linkedTournament?.lifecycle?.label ?: reg.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.cyberCyan
                                )
                            }
                            Text(
                                text = "Slot #${reg.slotNumber} • ${reg.gamerTag} (${reg.teamName})" +
                                    (if (reg.killsCount > 0) " • ${reg.killsCount} Kills" else "") +
                                    (if (reg.killRewardCoins > 0) " • Won ₹${reg.killRewardCoins}" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (linkedResult != null) {
                                Text(
                                    text = "Winner: ${linkedResult.winnerTag} • Top Fragger: ${linkedResult.topFraggerTag} (${linkedResult.topFraggerKills} kills)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.victoryGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditPlayerProfileDialog(
            player = player,
            onDismiss = { showEditProfileDialog = false },
            onSave = { tag, uid, clan ->
                onUpdateProfileDetails(tag, uid, clan)
                showEditProfileDialog = false
            }
        )
    }

    if (showSupportDialog) {
        SubmitSupportDialog(
            player = player,
            onDismiss = { showSupportDialog = false },
            onWhatsAppClick = { subject, message ->
                val topic = listOf(subject.trim(), message.trim()).filter { it.isNotBlank() }.joinToString(" - ")
                SupportContactHelper.openWhatsAppSupport(
                    context = context,
                    player = player,
                    customTopic = topic,
                    onFeedback = onShowMessage
                )
            },
            onEmailClick = { category, subject, message ->
                SupportContactHelper.openEmailSupport(
                    context = context,
                    player = player,
                    subjectPrefix = subject.trim().ifBlank { "SANJAY ESPORTS Support • $category" },
                    bodyDetails = message.trim(),
                    onFeedback = onShowMessage
                )
            },
            onSubmit = { category, subject, message ->
                onSubmitSupportRequest(category, subject, message)
                showSupportDialog = false
            }
        )
    }
}

@Composable
private fun AddMoneyDepositDialog(
    upiId: String,
    payeeName: String,
    limits: WithdrawalLimitSettings,
    onDismiss: () -> Unit,
    onCopyUpi: (String) -> Unit,
    onSubmitUtr: (coinsRequested: Int, utrNumber: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val colors = EsportsTheme.colors
    var amountText by remember { mutableStateOf("100") }
    var utrText by remember { mutableStateOf("") }
    var upiReturnStatus by remember { mutableStateOf<String?>(null) }
    val parsedAmount = amountText.toIntOrNull() ?: 0
    val cleanUtr = utrText.filter(Char::isDigit).take(12)
    val amountValid = parsedAmount in limits.minDepositCoins..limits.maxDepositCoins
    val quickAmounts = remember(limits.minDepositCoins, limits.maxDepositCoins) {
        listOf(10, 50, 100, 500, 1000, 5000, 10000)
            .filter { it in limits.minDepositCoins..limits.maxDepositCoins }
    }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val rawResponse = result.data?.getStringExtra("response")
        val (status, capturedUtr) = SupportContactHelper.parseUpiIntentResponse(rawResponse)
        if (capturedUtr.length == 12) {
            utrText = capturedUtr
            if (status == "SUCCESS" || status == "SUBMITTED") {
                onSubmitUtr(parsedAmount, capturedUtr)
                onFeedback("PhonePe payment detected! UTR $capturedUtr auto-submitted for ₹$parsedAmount.")
            } else {
                upiReturnStatus = "UTR $capturedUtr auto-filled from UPI app ($status). Confirm below."
            }
        } else if (status == "SUCCESS") {
            upiReturnStatus = "Payment returned SUCCESS. Enter the 12-digit UTR from PhonePe receipt below."
        } else if (status == "FAILURE" || status == "FAILED") {
            upiReturnStatus = "UPI payment was canceled or failed. Retry or scan the PhonePe QR."
        } else {
            upiReturnStatus = "Returned from UPI app. Enter your 12-digit PhonePe UTR number below."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Add Money • PhonePe / UPI", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, colors.cyberCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_phonepe_qr),
                        contentDescription = stringResource(id = R.string.cd_phonepe_qr),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PhonePe / UPI ID ($payeeName)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyberCyan
                            )
                            Text(
                                text = upiId,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(onClick = { onCopyUpi(upiId) }) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = colors.cyberCyan
                            )
                        }
                    }
                }

                Text(
                    text = "Select Amount (₹${limits.minDepositCoins} – ₹${limits.maxDepositCoins} • ₹1 = ₹1)",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.victoryGold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    quickAmounts.forEach { preset ->
                        FilterChip(
                            selected = parsedAmount == preset,
                            onClick = { amountText = preset.toString() },
                            label = { Text("₹$preset", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Amount Paid (₹${limits.minDepositCoins} – ₹${limits.maxDepositCoins})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_input")
                )

                OutlinedButton(
                    onClick = {
                        val intent = SupportContactHelper.buildUpiPaymentIntent(
                            upiId = upiId,
                            payeeName = payeeName,
                            amountInr = parsedAmount.coerceIn(limits.minDepositCoins, limits.maxDepositCoins)
                        )
                        try {
                            upiLauncher.launch(intent)
                        } catch (_: ActivityNotFoundException) {
                            onCopyUpi(upiId)
                            upiReturnStatus = "No UPI app detected — UPI ID $upiId copied. Scan PhonePe QR above."
                        }
                    },
                    enabled = amountValid,
                    border = BorderStroke(1.dp, colors.neonPurple),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("launch_phonepe_upi_button")
                ) {
                    Text(
                        text = if (amountValid) "Pay via PhonePe / UPI App (₹$parsedAmount)" else "Enter ₹${limits.minDepositCoins}–₹${limits.maxDepositCoins} First",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyberCyan
                    )
                }

                if (!upiReturnStatus.isNullOrBlank()) {
                    Text(
                        text = upiReturnStatus!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.liveEmerald
                    )
                }

                OutlinedTextField(
                    value = cleanUtr,
                    onValueChange = { utrText = it.filter(Char::isDigit).take(12) },
                    label = { Text("12-Digit UTR / Ref Number (${cleanUtr.length}/12)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_utr_input")
                )

                Text(
                    text = "Pay ₹$parsedAmount to $upiId via PhonePe / UPI. Returning from PhonePe auto-captures UTR when supported, and Admin verifies to credit ₹$parsedAmount.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitUtr(parsedAmount, cleanUtr) },
                enabled = amountValid && cleanUtr.length == 12,
                modifier = Modifier.testTag("submit_deposit_utr_button")
            ) {
                Text("Submit UTR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SubmitWithdrawalDialog(
    limits: WithdrawalLimitSettings,
    currentBalance: Int,
    onDismiss: () -> Unit,
    onSubmit: (coinsRequested: Int, destinationUpiId: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var amountText by remember { mutableStateOf(limits.minCoins.toString()) }
    var upiId by remember { mutableStateOf("") }
    val amount = amountText.toIntOrNull() ?: 0
    val upiValid = upiId.trim().contains("@") && upiId.trim().length >= 5
    val amountInRange = amount in limits.minCoins..limits.maxCoins
    val hasEnoughBalance = amount <= currentBalance

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Withdraw Money to UPI", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available: ₹$currentBalance • Limits: ₹${limits.minCoins}–₹${limits.maxCoins} (₹1 = ₹1)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.victoryGold
                )
                Text(
                    text = "Enter withdrawal amount (₹${limits.minCoins}–₹${limits.maxCoins}) and your PhonePe / UPI ID.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Amount (₹${limits.minCoins}–₹${limits.maxCoins})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input")
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("Your UPI ID (e.g. name@ibl / name@ybl)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_upi_input")
                )
                if (amount > 0 && !amountInRange) {
                    Text(
                        text = "Enter an amount between ₹${limits.minCoins} and ₹${limits.maxCoins}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.hotRose
                    )
                } else if (amount > 0 && !hasEnoughBalance) {
                    Text(
                        text = "Insufficient wallet balance (Available: ₹$currentBalance).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.hotRose
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount, upiId) },
                enabled = amountInRange && hasEnoughBalance && upiValid,
                modifier = Modifier.testTag("submit_withdraw_button")
            ) {
                Text("Withdraw ₹$amount")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditPlayerProfileDialog(
    player: PlayerProfile,
    onDismiss: () -> Unit,
    onSave: (gamerTag: String, freeFireUid: String, clanName: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var gamerTag by remember { mutableStateOf(player.gamerTag) }
    var freeFireUid by remember { mutableStateOf(player.freeFireUid) }
    var clanName by remember { mutableStateOf(player.clanName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Edit Player Profile", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = gamerTag,
                    onValueChange = { gamerTag = it },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = freeFireUid,
                    onValueChange = { freeFireUid = it.filter(Char::isDigit) },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clanName,
                    onValueChange = { clanName = it },
                    label = { Text("Clan / Guild Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(gamerTag, freeFireUid, clanName) },
                enabled = gamerTag.trim().length >= 2 && freeFireUid.trim().length >= 6
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun OfficialHelplineCard(
    onWhatsAppClick: () -> Unit,
    onCopyWhatsApp: () -> Unit,
    onEmailClick: () -> Unit,
    onCopyEmail: () -> Unit
) {
    val colors = EsportsTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("official_helpline_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = null,
                    tint = colors.cyberCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.support_helpline_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.cyberCyan
                )
            }

            // WhatsApp Helpline Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.liveEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = colors.liveEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WhatsApp Helpline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "+91 ${SupportContactHelper.HELPLINE_WHATSAPP_DISPLAY}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = onCopyWhatsApp) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy WhatsApp Helpline",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Button(
                        onClick = onWhatsAppClick,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.liveEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("helpline_whatsapp_button")
                    ) {
                        Text("WhatsApp", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Email Support Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.electricBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        tint = colors.cyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official Support Email",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = SupportContactHelper.SUPPORT_EMAIL,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = onCopyEmail) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Support Email",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Button(
                        onClick = onEmailClick,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("helpline_email_button")
                    ) {
                        Text("Email", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmitSupportDialog(
    player: PlayerProfile,
    onDismiss: () -> Unit,
    onWhatsAppClick: (subject: String, message: String) -> Unit,
    onEmailClick: (category: String, subject: String, message: String) -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val colors = EsportsTheme.colors
    var category by remember { mutableStateOf("Room Access") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Helpline & Support Desk", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Direct Helpline: +91 ${SupportContactHelper.HELPLINE_WHATSAPP_DISPLAY} • ${SupportContactHelper.SUPPORT_EMAIL}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.cyberCyan
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { onWhatsAppClick(subject, message) },
                        border = BorderStroke(1.dp, colors.liveEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("WhatsApp", style = MaterialTheme.typography.labelSmall, color = colors.liveEmerald)
                    }
                    OutlinedButton(
                        onClick = { onEmailClick(category, subject, message) },
                        border = BorderStroke(1.dp, colors.cyberCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Send Email", style = MaterialTheme.typography.labelSmall, color = colors.cyberCyan)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("Room Access", "Wallet & UPI", "Fair Play", "Account Help").forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Describe your issue") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                if (player.gamerTag.isNotBlank()) {
                    Text(
                        text = "Ticket attached as: ${player.gamerTag} (${player.freeFireUid.ifBlank { "No UID" }})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(category, subject, message) },
                enabled = subject.trim().length >= 3 && message.trim().length >= 6
            ) {
                Text("Submit Ticket")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ReferAndEarnCard(
    player: PlayerProfile,
    bonusInr: Int,
    onCopyCode: (String) -> Unit,
    onShareInvite: (String) -> Unit
) {
    val colors = EsportsTheme.colors
    val code = player.referralCode.ifBlank { "PENDING" }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.navySurface,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(colors.victoryGold.copy(alpha = 0.7f), colors.cyberCyan.copy(alpha = 0.7f)))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("refer_and_earn_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.victoryGold.copy(alpha = 0.08f),
                            colors.neonPurple.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = colors.victoryGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "REFER & EARN ₹$bonusInr",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.victoryGold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.liveEmerald.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.liveEmerald.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "${player.referralCount} Joined • ₹${player.referralEarningsCoins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.liveEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Share your referral code with friends. When they register & verify their Phone OTP using your code, you earn ₹$bonusInr bonus in your wallet!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.navyDeep,
                border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = "YOUR REFERRAL CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = code,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.cyberCyan,
                            modifier = Modifier.testTag("player_referral_code_text")
                        )
                    }
                    OutlinedButton(
                        onClick = { onCopyCode(code) },
                        enabled = player.referralCode.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.cyberCyan),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_referral_code_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            tint = colors.cyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                    }
                }
            }

            Button(
                onClick = { onShareInvite(code) },
                enabled = player.referralCode.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.victoryGold,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("share_referral_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "REFER FRIEND NOW (+₹$bonusInr)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.navyBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
        }
    }
}
