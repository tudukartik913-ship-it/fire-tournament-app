package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EsportsUiState
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.FeaturedTournamentBanner
import com.example.ui.components.OfficialSocialChannelsCard
import com.example.ui.components.PlayerProfileSection
import com.example.ui.components.SanjayEsportsBrandHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentCard
import com.example.ui.theme.EsportsTheme
import com.example.util.SupportContactHelper

@Composable
fun HomeScreen(
    uiState: EsportsUiState,
    onCategorySelected: (TournamentCategory) -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onJoinTournament: (String) -> Unit,
    onViewAllTournaments: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val context = LocalContext.current

    val categoryCounts = remember(uiState.tournaments) {
        TournamentCategory.entries.associateWith { category ->
            if (category == TournamentCategory.ALL) {
                uiState.tournaments.size
            } else {
                uiState.tournaments.count { it.category == category }
            }
        }
    }

    val upcomingList = remember(uiState.tournaments, uiState.selectedCategory) {
        uiState.tournaments.filter { item ->
            !item.isFeatured && (uiState.selectedCategory == TournamentCategory.ALL || item.category == uiState.selectedCategory)
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.hotRose.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.15f, 0f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.15f, 0f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.neonPurple.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.15f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.9f, size.height * 0.15f)
                )
            }
            .testTag("home_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "brand_header") {
                SanjayEsportsBrandHeader(
                    coinBalance = uiState.player.coinBalance,
                    notificationsEnabled = uiState.notificationsEnabled,
                    notificationCount = uiState.notifications.size,
                    onWalletClick = onWalletClick,
                    onNotificationsClick = onNotificationsClick,
                    onLogoLongPress = onOpenAdminPortal
                )
            }

            item(key = "player_profile") {
                PlayerProfileSection(
                    player = uiState.player,
                    onProfileClick = onProfileClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            uiState.featuredTournament?.let { featured ->
                item(key = "featured_section") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeader(
                            title = stringResource(id = R.string.section_featured)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FeaturedTournamentBanner(
                            tournament = featured,
                            onJoinClick = { onJoinTournament(featured.id) },
                            onCardClick = { onTournamentClick(featured) }
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            item(key = "categories_section") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = stringResource(id = R.string.section_categories)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CategoryFilterRow(
                        selectedCategory = uiState.selectedCategory,
                        counts = categoryCounts,
                        onCategorySelected = onCategorySelected
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item(key = "upcoming_header") {
                SectionHeader(
                    title = stringResource(id = R.string.section_upcoming),
                    actionLabel = stringResource(id = R.string.action_view_all),
                    onActionClick = onViewAllTournaments,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (upcomingList.isEmpty()) {
                item(key = "empty_state") {
                    Surface(
                        color = colors.navySurface,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = colors.cyberCyan
                            )
                            Text(
                                text = if (uiState.tournaments.isEmpty()) {
                                    "No live tournaments scheduled yet. Solo, Duo, Squad, Lone Wolf, Custom & 1v1 lobbies appear here once published."
                                } else {
                                    "No ${uiState.selectedCategory.label} tournaments scheduled right now."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (uiState.tournaments.isEmpty() && uiState.isOwnerAccount) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onOpenAdminPortal,
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_open_admin_button")
                                ) {
                                    Text("OPEN ADMIN PORTAL", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = upcomingList,
                    key = { it.id }
                ) { tournament ->
                    TournamentCard(
                        tournament = tournament,
                        onCardClick = { onTournamentClick(tournament) },
                        onJoinClick = { onJoinTournament(tournament.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            item(key = "home_social_channels") {
                Spacer(modifier = Modifier.height(14.dp))
                OfficialSocialChannelsCard(
                    onYouTubeClick = {
                        SupportContactHelper.openYouTubeChannel(context, onFeedback = onShowMessage)
                    },
                    onInstagramClick = {
                        SupportContactHelper.openInstagramProfile(context, onFeedback = onShowMessage)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
