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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.EsportsUiState
import com.example.model.Tournament
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EsportsTheme

private enum class MatchesSubTab(val label: String) {
    MY_MATCHES("My Matches"),
    RESULTS("Match Results"),
    LEADERBOARD("Leaderboard")
}

@Composable
fun MatchesScreen(
    uiState: EsportsUiState,
    onBrowseTournaments: () -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onCopyCredential: (label: String, value: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    var selectedTab by remember { mutableStateOf(MatchesSubTab.MY_MATCHES) }
    val joined = uiState.joinedTournaments

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .testTag("matches_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "matches_subtabs") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    MatchesSubTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        val count = when (tab) {
                            MatchesSubTab.MY_MATCHES -> joined.size
                            MatchesSubTab.RESULTS -> uiState.matchResults.size
                            MatchesSubTab.LEADERBOARD -> uiState.leaderboard.size
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            label = {
                                Text(
                                    text = "${tab.label} ($count)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.navySurface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = colors.electricBlue.copy(alpha = 0.28f),
                                selectedLabelColor = colors.cyberCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = colors.navyBorder,
                                selectedBorderColor = colors.cyberCyan
                            ),
                            modifier = Modifier.testTag("matches_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (selectedTab) {
                MatchesSubTab.MY_MATCHES -> {
                    item(key = "matches_header") {
                        SectionHeader(title = "MY REGISTERED MATCHES")
                    }

                    if (joined.isEmpty()) {
                        item(key = "matches_empty") {
                            Surface(
                                color = colors.navySurface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, colors.navyBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsEsports,
                                        contentDescription = null,
                                        tint = colors.cyberCyan,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No Upcoming Matches Joined",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Register for Solo, Duo, Squad, Lone Wolf, Custom, or 1v1 lobbies to receive Room ID & Password.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onBrowseTournaments,
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("BROWSE TOURNAMENTS", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    } else {
                        items(items = joined, key = { it.id }) { match ->
                            val myReg = uiState.registrations.firstOrNull {
                                it.tournamentId == match.id && it.playerId == uiState.player.id
                            }
                            Surface(
                                onClick = { onTournamentClick(match) },
                                shape = RoundedCornerShape(18.dp),
                                color = colors.navySurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (match.isRoomPublished) colors.cyberCyan else colors.liveEmerald.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${match.category.label} • ${match.map.displayName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.cyberCyan
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.liveEmerald.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (match.isRoomPublished) "ROOM LIVE" else "SLOT CONFIRMED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.liveEmerald,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = match.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Starts ${match.startTimeLabel} (${match.countdownLabel}) • Joined: ${match.filledSlots}/${match.maxSlots}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (myReg != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Slot #${myReg.slotNumber} • ${myReg.gamerTag} (${myReg.teamName})" +
                                                (if (myReg.isFirstMatch) " • FIRST MATCH" else "") +
                                                (if (myReg.killsCount > 0) " • ${myReg.killsCount} Kills (₹${myReg.killRewardCoins})" else ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.victoryGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (match.isRoomPublished && match.roomId.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.electricBlue.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.7f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Key,
                                                        contentDescription = null,
                                                        tint = colors.victoryGold,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            text = "ROOM ID: ${match.roomId}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onBackground
                                                        )
                                                        Text(
                                                            text = "PASSWORD: ${match.roomPassword}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = colors.cyberCyan
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onCopyCredential(
                                                            "Room Credentials",
                                                            "Room ID: ${match.roomId} | Password: ${match.roomPassword}"
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.ContentCopy,
                                                        contentDescription = "Copy Room ID and Password",
                                                        tint = colors.cyberCyan
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = colors.navyDeep,
                                            border = BorderStroke(1.dp, colors.navyBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    tint = colors.victoryGold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Room ID & Password unlock 15 mins prior to start",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                MatchesSubTab.RESULTS -> {
                    item(key = "results_header") {
                        SectionHeader(title = "OFFICIAL MATCH RESULTS")
                    }

                    if (uiState.matchResults.isEmpty()) {
                        item(key = "results_empty") {
                            Surface(
                                color = colors.navySurface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, colors.navyBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MilitaryTech,
                                        contentDescription = null,
                                        tint = colors.victoryGold,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No Match Results Published Yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Booyah winners and top fraggers appear here as soon as Admins publish results.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(items = uiState.matchResults, key = { it.id }) { result ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.navySurface,
                                border = BorderStroke(1.dp, colors.victoryGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${result.category.label} • ${result.tournamentTitle}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.cyberCyan
                                        )
                                        Text(
                                            text = result.publishedAtLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = colors.victoryGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "BOOYAH WINNER: ${result.winnerTag}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.victoryGold
                                        )
                                    }
                                    Text(
                                        text = "Runner-Up: ${result.runnerUpTag} • Top Fragger: ${result.topFraggerTag} (${result.topFraggerKills} kills)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Prize Pool Awarded: ₹${result.prizeCoinsAwarded}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.liveEmerald
                                    )
                                }
                            }
                        }
                    }
                }

                MatchesSubTab.LEADERBOARD -> {
                    item(key = "leaderboard_header") {
                        SectionHeader(title = "ARENA LEADERBOARD")
                    }

                    if (uiState.leaderboard.isEmpty()) {
                        item(key = "leaderboard_empty") {
                            Surface(
                                color = colors.navySurface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, colors.navyBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Leaderboard,
                                        contentDescription = null,
                                        tint = colors.neonPurple,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Leaderboard Waiting for Champions",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Win tournaments and score eliminations to climb the SANJAY ESPORTS rankings.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                                            .size(38.dp)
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
                                            text = "${entry.clanName} • ${entry.booyahs} Booyahs • ${entry.totalKills} Kills",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${entry.points} PTS",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (index == 0) colors.victoryGold else colors.cyberCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
