package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DepositRequest
import com.example.model.DepositStatus
import com.example.model.EsportsUiState
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EsportsTheme

@Composable
fun AdminPayoutsUpiTab(
    uiState: EsportsUiState,
    onEditUpiClick: () -> Unit,
    onEditLimitsClick: () -> Unit,
    onReviewDepositClick: (DepositRequest) -> Unit,
    onReviewWithdrawalClick: (WithdrawalRequest) -> Unit
) {
    val colors = EsportsTheme.colors
    val upi = uiState.upiSettings
    val limits = uiState.withdrawalLimits

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "payout_compliance_lock") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.victoryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = colors.victoryGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "PhonePe / UPI UTR Verification Queue",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.victoryGold
                        )
                        Text(
                            text = upi.complianceNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item(key = "upi_settings_header") {
            SectionHeader(title = "ADMIN UPI SETTINGS")
        }

        item(key = "upi_settings_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = colors.cyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = upi.adminUpiId,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        OutlinedButton(
                            onClick = onEditUpiClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_edit_upi_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit UPI", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(
                        text = "Display Name: ${upi.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (upi.showOnWalletScreen) {
                            "Visible on Player Wallet screen with PhonePe QR"
                        } else {
                            "Hidden from Player Wallet screen"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (upi.showOnWalletScreen) colors.liveEmerald else colors.victoryGold
                    )
                }
            }
        }

        item(key = "limits_header") {
            SectionHeader(title = "DEPOSIT & WITHDRAWAL LIMITS")
        }

        item(key = "limits_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.navySurface,
                border = BorderStroke(1.dp, colors.navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = colors.neonPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Deposit: ₹${limits.minDepositCoins}–₹${limits.maxDepositCoins}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.liveEmerald
                            )
                        }
                        OutlinedButton(
                            onClick = onEditLimitsClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_edit_limits_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limits", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(
                        text = "Withdraw: ₹${limits.minCoins}–₹${limits.maxCoins} • Daily limit: ${limits.dailyRequestLimit} req/day • Refer Bonus: ₹${limits.referralBonusCoins}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "deposits_header") {
            SectionHeader(
                title = "DEPOSIT UTR VERIFICATION (${uiState.pendingDepositsCount} PENDING)"
            )
        }

        if (uiState.depositRequests.isEmpty()) {
            item(key = "deposits_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No PhonePe UTR deposit requests submitted yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = uiState.depositRequests, key = { it.id }) { dep ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${dep.gamerTag} • ₹${dep.coinsRequested}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (dep.status) {
                                    DepositStatus.PENDING -> colors.victoryGold.copy(alpha = 0.2f)
                                    DepositStatus.APPROVED -> colors.liveEmerald.copy(alpha = 0.2f)
                                    DepositStatus.REJECTED -> colors.hotRose.copy(alpha = 0.2f)
                                }
                            ) {
                                Text(
                                    text = dep.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (dep.status) {
                                        DepositStatus.PENDING -> colors.victoryGold
                                        DepositStatus.APPROVED -> colors.liveEmerald
                                        DepositStatus.REJECTED -> colors.hotRose
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "UTR: ${dep.utrNumber} • To: ${dep.upiIdPaidTo} • UID: ${dep.freeFireUid}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.cyberCyan
                        )
                        if (dep.adminNote.isNotBlank()) {
                            Text(
                                text = "${dep.requestedAtLabel} • ${dep.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (dep.status == DepositStatus.PENDING) {
                            Button(
                                onClick = { onReviewDepositClick(dep) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.liveEmerald),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_verify_deposit_${dep.id}")
                            ) {
                                Text(
                                    text = "Verify UTR & Credit +₹${dep.coinsRequested}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = androidx.compose.ui.graphics.Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "withdrawals_header") {
            SectionHeader(
                title = "WITHDRAWAL REQUESTS (${uiState.pendingWithdrawalsCount} PENDING)"
            )
        }

        if (uiState.withdrawalRequests.isEmpty()) {
            item(key = "withdrawals_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No withdrawal requests submitted yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = uiState.withdrawalRequests, key = { it.id }) { req ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${req.gamerTag} • ₹${req.coinsRequested}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (req.status) {
                                    WithdrawalStatus.PENDING -> colors.victoryGold.copy(alpha = 0.2f)
                                    WithdrawalStatus.APPROVED -> colors.liveEmerald.copy(alpha = 0.2f)
                                    WithdrawalStatus.REJECTED -> colors.hotRose.copy(alpha = 0.2f)
                                }
                            ) {
                                Text(
                                    text = req.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (req.status) {
                                        WithdrawalStatus.PENDING -> colors.victoryGold
                                        WithdrawalStatus.APPROVED -> colors.liveEmerald
                                        WithdrawalStatus.REJECTED -> colors.hotRose
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "UID: ${req.freeFireUid} • UPI: ${req.destinationUpiId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.cyberCyan
                        )
                        if (req.adminNote.isNotBlank()) {
                            Text(
                                text = "${req.requestedAtLabel} • ${req.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (req.status == WithdrawalStatus.PENDING) {
                            Button(
                                onClick = { onReviewWithdrawalClick(req) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Review & Approve / Reject", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
