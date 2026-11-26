package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EsportsNotification
import com.example.model.MatchLifecycle
import com.example.model.PlayerProfile
import com.example.model.RegistrationStatus
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.model.TournamentRegistration
import com.example.model.TournamentStatus
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.EsportsTheme

@Composable
fun UchihaAkatsukiBackdrop(
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.navyVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_uchiha_akatsuki_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.34f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.navyVoid.copy(alpha = 0.58f),
                            colors.navyVoid.copy(alpha = 0.72f),
                            colors.navyVoid.copy(alpha = 0.90f)
                        )
                    )
                )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SanjayEsportsBrandHeader(
    coinBalance: Int,
    notificationsEnabled: Boolean,
    notificationCount: Int,
    onWalletClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onLogoLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Gaming Logo Area + SANJAY ESPORTS Branding (Owner can long-press privately)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onLogoLongPress != null) {
                        Modifier.combinedClickable(
                            onClick = {},
                            onLongClick = onLogoLongPress
                        )
                    } else {
                        Modifier
                    }
                )
                .testTag("brand_logo_area")
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(colors.electricBlue, colors.neonPurple)
                        )
                    )
                    .padding(1.8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_uchiha_akatsuki_logo),
                    contentDescription = stringResource(id = R.string.cd_brand_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SANJAY",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "ESPORTS",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = colors.cyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.liveEmerald)
                    )
                    Text(
                        text = stringResource(id = R.string.brand_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.3.sp
                        ),
                        color = colors.neonPurple
                    )
                }
            }
        }

        // Virtual Coins Pill + Notifications Bell
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onWalletClick,
                shape = RoundedCornerShape(14.dp),
                color = colors.navySurface,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            colors.electricBlue.copy(alpha = 0.6f),
                            colors.neonPurple.copy(alpha = 0.6f)
                        )
                    )
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_wallet_chip")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = colors.victoryGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "₹$coinBalance",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Box {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.navySurface)
                        .border(1.dp, colors.navyBorder, RoundedCornerShape(14.dp))
                        .testTag("header_notification_button")
                ) {
                    Icon(
                        imageVector = if (notificationsEnabled) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                        contentDescription = stringResource(id = R.string.cd_notifications),
                        tint = if (notificationsEnabled) colors.cyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (notificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.hotRose)
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerProfileSection(
    player: PlayerProfile,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors

    Surface(
        onClick = onProfileClick,
        shape = RoundedCornerShape(18.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.navyBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_profile_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.electricBlue.copy(alpha = 0.14f),
                            colors.navySurface,
                            colors.neonPurple.copy(alpha = 0.16f)
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    colors.electricBlue,
                                    colors.neonPurple,
                                    colors.cyberCyan,
                                    colors.electricBlue
                                )
                            )
                        )
                        .padding(2.5.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_player_avatar),
                        contentDescription = stringResource(id = R.string.cd_player_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = player.gamerTag.ifBlank { "SET PLAYER IGN" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.neonPurple.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, colors.neonPurple.copy(alpha = 0.55f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = colors.vividViolet,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = player.rankTier,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = if (player.freeFireUid.isBlank()) {
                            "Tap to configure Free Fire UID & profile"
                        } else {
                            "UID: ${player.freeFireUid}  •  LVL ${player.level}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = colors.victoryGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${player.booyahs}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.victoryGold
                        )
                    }
                    Text(
                        text = "K/D ${player.kdRatio}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberCyan
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedTournamentBanner(
    tournament: Tournament,
    onJoinClick: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors

    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(colors.electricBlue.copy(alpha = 0.85f), colors.neonPurple.copy(alpha = 0.85f))
            )
        ),
        color = colors.navySurface,
        modifier = modifier
            .fillMaxWidth()
            .height(226.dp)
            .testTag("featured_tournament_banner")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = tournament.artworkRes),
                contentDescription = stringResource(id = R.string.cd_featured_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colors.navyVoid.copy(alpha = 0.94f),
                                colors.navyDeep.copy(alpha = 0.78f),
                                colors.neonPurple.copy(alpha = 0.25f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                colors.navyVoid.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.electricBlue.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, colors.cyberCyan.copy(alpha = 0.7f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = colors.victoryGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "FEATURED • ${tournament.category.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.navyVoid.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, colors.neonPurple.copy(alpha = 0.7f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = colors.cyberCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tournament.countdownLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyberCyan
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${tournament.map.displayName} • ${tournament.subtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column {
                            Text(
                                text = "PRIZE POOL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹${tournament.prizeCoins}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.victoryGold
                            )
                        }
                        Column {
                            Text(
                                text = "ENTRY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (tournament.entryCoins == 0) "FREE" else "₹${tournament.entryCoins}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.cyberCyan
                            )
                        }
                        Column {
                            Text(
                                text = "JOINED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${tournament.filledSlots}/${tournament.maxSlots}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.liveEmerald
                            )
                        }
                    }

                    Button(
                        onClick = onJoinClick,
                        enabled = tournament.lifecycle != MatchLifecycle.COMPLETED,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tournament.isJoined) colors.liveEmerald else colors.electricBlue,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("featured_join_button")
                    ) {
                        Icon(
                            imageVector = if (tournament.isJoined) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (tournament.isJoined) {
                                stringResource(id = R.string.action_joined)
                            } else {
                                stringResource(id = R.string.action_join_now)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterRow(
    selectedCategory: TournamentCategory,
    counts: Map<TournamentCategory, Int>,
    onCategorySelected: (TournamentCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TournamentCategory.entries.forEach { category ->
            val isSelected = category == selectedCategory
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) colors.electricBlue else colors.navySurface,
                animationSpec = tween(durationMillis = 200),
                label = "categoryBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) colors.cyberCyan else colors.navyBorder,
                animationSpec = tween(durationMillis = 200),
                label = "categoryBorder"
            )
            val icon = when (category) {
                TournamentCategory.ALL -> Icons.Filled.Apps
                TournamentCategory.SOLO -> Icons.Filled.Person
                TournamentCategory.DUO -> Icons.Filled.Group
                TournamentCategory.SQUAD -> Icons.Filled.Groups
                TournamentCategory.LONE_WOLF -> Icons.Filled.Whatshot
                TournamentCategory.CUSTOM -> Icons.Filled.Tune
                TournamentCategory.ONE_VS_ONE -> Icons.Filled.Bolt
            }
            val count = counts[category] ?: 0

            Surface(
                onClick = { onCategorySelected(category) },
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("category_chip_${category.name.lowercase()}")
            ) {
                Box(
                    modifier = if (isSelected) {
                        Modifier.background(
                            Brush.horizontalGradient(
                                listOf(colors.electricBlue, colors.neonPurple)
                            )
                        )
                    } else {
                        Modifier
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.cyberCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.22f) else colors.navyElevated
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    onCardClick: () -> Unit,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    val categoryAccent = when (tournament.category) {
        TournamentCategory.SOLO -> colors.cyberCyan
        TournamentCategory.DUO -> colors.neonPurple
        TournamentCategory.SQUAD -> colors.electricBlue
        TournamentCategory.LONE_WOLF -> colors.hotRose
        TournamentCategory.CUSTOM -> colors.victoryGold
        TournamentCategory.ONE_VS_ONE -> colors.liveEmerald
        TournamentCategory.ALL -> colors.electricBlue
    }
    val statusColor = when (tournament.status) {
        TournamentStatus.LIVE -> colors.liveEmerald
        TournamentStatus.FILLING_FAST -> colors.hotRose
        TournamentStatus.OPEN -> colors.cyberCyan
        TournamentStatus.COMPLETED -> colors.victoryGold
    }

    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.navyBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = tournament.artworkRes),
                    contentDescription = "${tournament.title} arena banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    colors.navyVoid.copy(alpha = 0.45f),
                                    colors.navySurface.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = categoryAccent.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, categoryAccent.copy(alpha = 0.75f))
                    ) {
                        Text(
                            text = "${tournament.category.label} • ${tournament.perspective}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.navyVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.7f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tournament.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${tournament.map.displayName.uppercase()} MAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyberCyan
                    )
                    Text(
                        text = tournament.startTimeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tournament.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.navyDeep)
                        .border(1.dp, colors.navyBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricItem(
                        label = "PRIZE POOL",
                        value = "₹${tournament.prizeCoins}",
                        valueColor = colors.victoryGold
                    )
                    MetricItem(
                        label = "PER KILL",
                        value = "₹${tournament.perKillCoins}",
                        valueColor = colors.cyberCyan
                    )
                    MetricItem(
                        label = "ENTRY",
                        value = if (tournament.entryCoins == 0) "FREE" else "₹${tournament.entryCoins}",
                        valueColor = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Joined: ${tournament.filledSlots}/${tournament.maxSlots}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.liveEmerald
                            )
                            Text(
                                text = if (tournament.spotsLeft == 0) "FULL" else "${tournament.spotsLeft} left",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (tournament.spotsLeft <= 6) colors.hotRose else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(colors.navyElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(tournament.fillProgress)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(colors.electricBlue, colors.neonPurple)
                                        )
                                    )
                            )
                        }
                    }

                    val isCompleted = tournament.lifecycle == MatchLifecycle.COMPLETED
                    Button(
                        onClick = onJoinClick,
                        enabled = !isCompleted,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isCompleted -> colors.navyElevated
                                tournament.isJoined -> colors.liveEmerald.copy(alpha = 0.22f)
                                else -> colors.neonPurple
                            },
                            contentColor = when {
                                isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
                                tournament.isJoined -> colors.liveEmerald
                                else -> MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        border = if (tournament.isJoined && !isCompleted) BorderStroke(1.dp, colors.liveEmerald) else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("join_button_${tournament.id}")
                    ) {
                        Text(
                            text = when {
                                isCompleted -> "ENDED"
                                tournament.isJoined -> "JOINED"
                                else -> "JOIN"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (!tournament.isJoined && !isCompleted) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    valueColor: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(colors.cyberCyan, colors.neonPurple))
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.cyberCyan,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("section_action_${title.lowercase().replace(" ", "_")}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailSheet(
    tournament: Tournament,
    participants: List<TournamentRegistration>,
    onDismiss: () -> Unit,
    onJoinClick: () -> Unit,
    onCopyCredential: (label: String, value: String) -> Unit = { _, _ -> }
) {
    val colors = EsportsTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.navyDeep,
        contentColor = MaterialTheme.colorScheme.onBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.navyBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.electricBlue.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, colors.electricBlue)
                ) {
                    Text(
                        text = "${tournament.category.label} • ${tournament.map.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyberCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = tournament.startTimeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = tournament.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.navySurface)
                    .border(1.dp, colors.navyBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem("PRIZE POOL", "₹${tournament.prizeCoins}", colors.victoryGold)
                MetricItem("PER KILL", "₹${tournament.perKillCoins}", colors.cyberCyan)
                MetricItem(
                    "ENTRY",
                    if (tournament.entryCoins == 0) "FREE" else "₹${tournament.entryCoins}",
                    MaterialTheme.colorScheme.onBackground
                )
                MetricItem("JOINED", "${tournament.filledSlots}/${tournament.maxSlots}", colors.liveEmerald)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Live Joining: ${tournament.filledSlots} of ${tournament.maxSlots} players",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.liveEmerald
                )
                Text(
                    text = if (tournament.spotsLeft == 0) "Lobby Full" else "${tournament.spotsLeft} spots left",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(colors.navyElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(tournament.fillProgress)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(colors.electricBlue, colors.liveEmerald)))
                )
            }

            if (tournament.isJoined && tournament.isRoomPublished && tournament.roomId.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                tint = colors.victoryGold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ROOM ID: ${tournament.roomId}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "PASSWORD: ${tournament.roomPassword}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.cyberCyan
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                onCopyCredential(
                                    "Room Credentials",
                                    "Room ID: ${tournament.roomId} | Password: ${tournament.roomPassword}"
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy Room Credentials",
                                tint = colors.cyberCyan
                            )
                        }
                    }
                }
            }

            if (tournament.winnerTag.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.victoryGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, colors.victoryGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = colors.victoryGold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "BOOYAH WINNER: ${tournament.winnerTag}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.victoryGold
                            )
                            if (tournament.topFraggerTag.isNotBlank()) {
                                Text(
                                    text = "Top Fragger: ${tournament.topFraggerTag}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TOURNAMENT RULES",
                style = MaterialTheme.typography.titleSmall,
                color = colors.cyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            tournament.rules.forEach { rule ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.neonPurple)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "JOINED PLAYERS (${participants.size}/${tournament.maxSlots})",
                style = MaterialTheme.typography.titleSmall,
                color = colors.cyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (participants.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No participants registered yet. Claim the first slot!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    participants.forEach { reg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.navySurface,
                            border = BorderStroke(1.dp, colors.navyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${reg.slotNumber} ${reg.gamerTag}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = reg.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (reg.status) {
                                            RegistrationStatus.APPROVED -> colors.liveEmerald
                                            RegistrationStatus.REJECTED -> colors.hotRose
                                            RegistrationStatus.PENDING -> colors.victoryGold
                                        }
                                    )
                                }
                                Text(
                                    text = "UID: ${reg.freeFireUid} • ${reg.teamName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (reg.teamDetails.isNotBlank()) {
                                    Text(
                                        text = "Team Roster: ${reg.teamDetails}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.cyberCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = colors.navyBorder)
            Spacer(modifier = Modifier.height(16.dp))

            val isCompleted = tournament.lifecycle == MatchLifecycle.COMPLETED
            Button(
                onClick = onJoinClick,
                enabled = !tournament.isJoined && tournament.spotsLeft > 0 && !isCompleted,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.electricBlue,
                    disabledContainerColor = if (tournament.isJoined) {
                        colors.liveEmerald.copy(alpha = 0.25f)
                    } else {
                        colors.navyElevated
                    },
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContentColor = if (tournament.isJoined) {
                        colors.liveEmerald
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_confirm_join_button")
            ) {
                Text(
                    text = when {
                        isCompleted -> "TOURNAMENT COMPLETED"
                        tournament.isJoined -> "SLOT CONFIRMED • VIEW IN MATCHES"
                        tournament.spotsLeft == 0 -> "LOBBY FULL"
                        tournament.entryCoins == 0 -> "JOIN FREE TOURNAMENT"
                        else -> "CONFIRM ENTRY • ₹${tournament.entryCoins}"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<EsportsNotification>,
    onDismiss: () -> Unit
) {
    val colors = EsportsTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.navyDeep,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            SectionHeader(title = "ARENA NOTIFICATIONS")
            Spacer(modifier = Modifier.height(12.dp))
            if (notifications.isEmpty()) {
                Text(
                    text = "No announcements yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(320.dp)
                ) {
                    items(items = notifications, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.navySurface,
                            border = BorderStroke(
                                1.dp,
                                if (item.isImportant) colors.cyberCyan.copy(alpha = 0.6f) else colors.navyBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (item.isImportant) colors.victoryGold else colors.cyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = item.timestampLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Target: ${item.audienceLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.neonPurple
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

@Composable
fun SanjayBottomNavBar(
    currentRoute: String?,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.navyBorder.copy(alpha = 0.85f))
        NavigationBar(
            containerColor = colors.navyDeep,
            contentColor = MaterialTheme.colorScheme.onBackground,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp
        ) {
            AppDestination.entries.forEach { destination ->
                val isSelected = currentRoute == destination.route
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(destination) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = stringResource(id = destination.labelRes),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(id = destination.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.cyberCyan,
                        selectedTextColor = colors.cyberCyan,
                        indicatorColor = colors.electricBlue.copy(alpha = 0.22f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(destination.testTag)
                )
            }
        }
    }
}

@Composable
fun PlayerRegistrationDialog(
    tournament: Tournament,
    player: PlayerProfile,
    onDismiss: () -> Unit,
    onConfirm: (gamerTag: String, freeFireUid: String, teamName: String, teamDetails: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var gamerTag by remember(tournament.id) { mutableStateOf(player.gamerTag) }
    var freeFireUid by remember(tournament.id) { mutableStateOf(player.freeFireUid) }
    var teamName by remember(tournament.id) {
        mutableStateOf(
            if (tournament.category.isSinglePlayerMode) tournament.category.label else player.clanName
        )
    }
    var teamDetails by remember(tournament.id) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text(
                text = "Register • ${tournament.category.label}",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.cyberCyan
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.navySurface,
                    border = BorderStroke(1.dp, colors.navyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (tournament.entryCoins == 0) "Entry: FREE" else "Entry: ₹${tournament.entryCoins}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.liveEmerald
                        )
                        Text(
                            text = "Joined: ${tournament.filledSlots}/${tournament.maxSlots}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.cyberCyan
                        )
                        Text(
                            text = "Prize: ₹${tournament.prizeCoins}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.victoryGold
                        )
                    }
                }
                OutlinedTextField(
                    value = gamerTag,
                    onValueChange = { gamerTag = it },
                    label = { Text("Free Fire Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_ign_input")
                )
                OutlinedTextField(
                    value = freeFireUid,
                    onValueChange = { freeFireUid = it.filter(Char::isDigit) },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_uid_input")
                )
                if (!tournament.category.isSinglePlayerMode) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = {
                            Text(
                                if (tournament.category == TournamentCategory.CUSTOM || tournament.category == TournamentCategory.LONE_WOLF) {
                                    "Team / Player Label (Optional)"
                                } else {
                                    "${tournament.category.label} Team / Squad Name"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_team_input")
                    )
                    OutlinedTextField(
                        value = teamDetails,
                        onValueChange = { teamDetails = it },
                        label = {
                            Text(
                                when (tournament.category) {
                                    TournamentCategory.DUO -> "Partner IGN & Free Fire UID"
                                    TournamentCategory.LONE_WOLF, TournamentCategory.CUSTOM -> "Teammate IGNs / Match Note (Optional)"
                                    else -> "Squad Members IGNs & UIDs"
                                }
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_team_details_input")
                    )
                } else {
                    OutlinedTextField(
                        value = teamDetails,
                        onValueChange = { teamDetails = it },
                        label = { Text("Single-Single Match Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_team_details_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(gamerTag, freeFireUid, teamName, teamDetails) },
                enabled = gamerTag.trim().length >= 2 && freeFireUid.trim().length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                modifier = Modifier.testTag("reg_confirm_button")
            ) {
                Text("Confirm Slot")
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
fun OfficialSocialChannelsCard(
    onYouTubeClick: () -> Unit,
    onInstagramClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.navySurface,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(colors.hotRose.copy(alpha = 0.6f), colors.neonPurple.copy(alpha = 0.6f)))
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("official_social_channels_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "OFFICIAL LIVE & HIGHLIGHTS",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.cyberCyan
                )
                Text(
                    text = "HIT444.live",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.victoryGold
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = onYouTubeClick,
                    shape = RoundedCornerShape(14.dp),
                    color = colors.hotRose.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("youtube_channel_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircle,
                            contentDescription = "YouTube Channel",
                            tint = colors.hotRose,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "YouTube",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "@HIT444.live9",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.hotRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    onClick = onInstagramClick,
                    shape = RoundedCornerShape(14.dp),
                    color = colors.neonPurple.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.neonPurple.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("instagram_channel_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = "Instagram Profile",
                            tint = colors.neonPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Instagram",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "@hit444.live",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
