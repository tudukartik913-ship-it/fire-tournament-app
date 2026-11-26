package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.DepositRequest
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
import com.example.model.TournamentRegistration
import com.example.model.UpiSettings
import com.example.model.WithdrawalLimitSettings
import com.example.model.WithdrawalRequest
import com.example.ui.theme.EsportsTheme

@Composable
fun TournamentEditorDialog(
    initial: Tournament?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val colors = EsportsTheme.colors
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: TournamentCategory.SQUAD) }
    var map by remember { mutableStateOf(initial?.map ?: GameMap.BERMUDA) }
    var entryCoins by remember { mutableStateOf((initial?.entryCoins ?: 0).toString()) }
    var prizeCoins by remember { mutableStateOf((initial?.prizeCoins ?: 5000).toString()) }
    var perKillCoins by remember { mutableStateOf((initial?.perKillCoins ?: 25).toString()) }
    var maxSlots by remember { mutableStateOf((initial?.maxSlots ?: 48).toString()) }
    var startTime by remember { mutableStateOf(initial?.startTimeLabel ?: "Tonight, 9:00 PM") }
    var lifecycle by remember { mutableStateOf(initial?.lifecycle ?: MatchLifecycle.UPCOMING) }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text(
                text = if (initial == null) "Create Tournament" else "Edit Tournament",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Format") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Battle Mode", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(
                        TournamentCategory.SOLO,
                        TournamentCategory.DUO,
                        TournamentCategory.SQUAD,
                        TournamentCategory.LONE_WOLF,
                        TournamentCategory.CUSTOM,
                        TournamentCategory.ONE_VS_ONE
                    ).forEach { mode ->
                        FilterChip(
                            selected = category == mode,
                            onClick = {
                                category = mode
                                if (initial == null) {
                                    maxSlots = when (mode) {
                                        TournamentCategory.SOLO -> "48"
                                        TournamentCategory.DUO -> "24"
                                        TournamentCategory.SQUAD -> "12"
                                        TournamentCategory.LONE_WOLF -> "2"
                                        TournamentCategory.CUSTOM -> "16"
                                        TournamentCategory.ONE_VS_ONE -> "2"
                                        TournamentCategory.ALL -> "48"
                                    }
                                    map = when (mode) {
                                        TournamentCategory.LONE_WOLF -> GameMap.IRON_CAGE
                                        TournamentCategory.CUSTOM, TournamentCategory.ONE_VS_ONE -> GameMap.CUSTOM_ROOM
                                        else -> map
                                    }
                                }
                            },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Arena Map", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    GameMap.entries.forEach { m ->
                        FilterChip(
                            selected = map == m,
                            onClick = { map = m },
                            label = { Text(m.displayName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Match Status", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    MatchLifecycle.entries.forEach { state ->
                        FilterChip(
                            selected = lifecycle == state,
                            onClick = { lifecycle = state },
                            label = { Text(state.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryCoins,
                        onValueChange = { entryCoins = it.filter(Char::isDigit) },
                        label = { Text("Entry Fee (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizeCoins,
                        onValueChange = { prizeCoins = it.filter(Char::isDigit) },
                        label = { Text("Prize Pool (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKillCoins,
                        onValueChange = { perKillCoins = it.filter(Char::isDigit) },
                        label = { Text("Per Kill (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSlots,
                        onValueChange = { maxSlots = it.filter(Char::isDigit) },
                        label = { Text("Max Slots") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = if (category.isSinglePlayerMode) {
                        "Quick Slots (Single-Single: 48 or 16 Players)"
                    } else {
                        "Quick Slot Presets"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.victoryGold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(48, 16, 24, 12, 8, 2).forEach { preset ->
                        FilterChip(
                            selected = maxSlots == preset.toString(),
                            onClick = { maxSlots = preset.toString() },
                            label = {
                                Text(
                                    text = if (preset == 2) "2 (1v1)" else "$preset Slots",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Schedule Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Feature on Home Banner", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial?.id,
                        title,
                        subtitle,
                        category,
                        map,
                        entryCoins.toIntOrNull() ?: 0,
                        prizeCoins.toIntOrNull() ?: 1000,
                        perKillCoins.toIntOrNull() ?: 20,
                        maxSlots.toIntOrNull() ?: 48,
                        startTime,
                        lifecycle,
                        isFeatured
                    )
                },
                enabled = title.trim().length >= 3
            ) {
                Text(if (initial == null) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RoomCredentialsDialog(
    tournament: Tournament,
    onDismiss: () -> Unit,
    onSave: (roomId: String, password: String, publishNow: Boolean) -> Unit
) {
    val colors = EsportsTheme.colors
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPassword by remember { mutableStateOf(tournament.roomPassword) }
    var publishNow by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Room ID & Password", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.cyberCyan
                )
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Custom Room ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomPassword,
                    onValueChange = { roomPassword = it },
                    label = { Text("Room Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publish to Joined Players", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = publishNow, onCheckedChange = { publishNow = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(roomId, roomPassword, publishNow) },
                enabled = roomId.trim().length >= 4 && roomPassword.trim().length >= 3
            ) {
                Text(if (publishNow) "Publish Room" else "Save Draft")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PublishResultDialog(
    tournament: Tournament,
    registrations: List<TournamentRegistration> = emptyList(),
    onDismiss: () -> Unit,
    onPublish: (
        winner: String,
        runnerUp: String,
        topFragger: String,
        kills: Int,
        participantInputs: List<PlayerKillResultInput>
    ) -> Unit
) {
    val colors = EsportsTheme.colors
    val lobbyRegs = remember(tournament.id, registrations) {
        registrations.filter { it.tournamentId == tournament.id && it.status != RegistrationStatus.REJECTED }
    }
    val killsByRegId = remember(tournament.id, lobbyRegs) {
        mutableStateMapOf<String, Int>().apply {
            lobbyRegs.forEach { put(it.id, it.killsCount) }
        }
    }
    var winnerRegId by remember(tournament.id) {
        mutableStateOf(
            lobbyRegs.firstOrNull {
                it.placementRank == 1 || (tournament.winnerTag.isNotBlank() && it.gamerTag.equals(tournament.winnerTag, true))
            }?.id
        )
    }
    var runnerUpRegId by remember(tournament.id) {
        mutableStateOf(
            lobbyRegs.firstOrNull {
                it.placementRank == 2 || (tournament.runnerUpTag.isNotBlank() && it.gamerTag.equals(tournament.runnerUpTag, true))
            }?.id
        )
    }
    var winner by remember { mutableStateOf(tournament.winnerTag) }
    var runnerUp by remember { mutableStateOf(tournament.runnerUpTag) }
    var topFragger by remember { mutableStateOf(tournament.topFraggerTag) }
    var kills by remember { mutableStateOf("") }

    val highestKillReg = lobbyRegs.maxByOrNull { killsByRegId[it.id] ?: 0 }
    val highestKillValue = highestKillReg?.let { killsByRegId[it.id] ?: 0 } ?: 0
    val totalKillCoinsPreview = lobbyRegs.sumOf { (killsByRegId[it.id] ?: 0) * tournament.perKillCoins }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Publish Auto Results & Kills", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "${tournament.title} • Pool ₹${tournament.prizeCoins} • Per Kill ₹${tournament.perKillCoins}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.victoryGold
                )

                if (lobbyRegs.isNotEmpty()) {
                    Text(
                        text = "PLAYERS (${lobbyRegs.size}) — Set Kills & #1/#2 (Auto-Credits ₹)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberCyan
                    )
                    lobbyRegs.forEach { reg ->
                        val regKills = killsByRegId[reg.id] ?: 0
                        val isWinnerSel = winnerRegId == reg.id
                        val isRunnerSel = runnerUpRegId == reg.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.navySurface,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isWinnerSel -> colors.victoryGold
                                    isRunnerSel -> colors.cyberCyan
                                    else -> colors.navyBorder
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "#${reg.slotNumber} ${reg.gamerTag}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "Est. Kill ₹${regKills * tournament.perKillCoins}" +
                                                if (reg.isFirstMatch) " • FIRST MATCH" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.liveEmerald
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(
                                            onClick = {
                                                killsByRegId[reg.id] = (regKills - 1).coerceAtLeast(0)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.width(40.dp)
                                        ) { Text("-") }
                                        Text(
                                            text = "$regKills",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.victoryGold,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                killsByRegId[reg.id] = (regKills + 1).coerceAtMost(99)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.width(40.dp)
                                        ) { Text("+") }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = isWinnerSel,
                                        onClick = {
                                            winnerRegId = if (isWinnerSel) null else reg.id
                                            if (runnerUpRegId == reg.id) runnerUpRegId = null
                                            if (!isWinnerSel) winner = reg.gamerTag
                                        },
                                        label = { Text("#1 Booyah", style = MaterialTheme.typography.labelSmall) }
                                    )
                                    FilterChip(
                                        selected = isRunnerSel,
                                        onClick = {
                                            runnerUpRegId = if (isRunnerSel) null else reg.id
                                            if (winnerRegId == reg.id) winnerRegId = null
                                            if (!isRunnerSel) runnerUp = reg.gamerTag
                                        },
                                        label = { Text("#2 Runner", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "Auto Top Fragger: ${highestKillReg?.gamerTag ?: "—"} ($highestKillValue kills) • Total Kill ₹$totalKillCoinsPreview",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.liveEmerald
                    )
                }

                OutlinedTextField(
                    value = winner,
                    onValueChange = { winner = it },
                    label = { Text("Booyah Winner Tag / Team") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = runnerUp,
                    onValueChange = { runnerUp = it },
                    label = { Text("Runner-up Tag / Team") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = topFragger.ifBlank {
                            if (highestKillValue > 0) highestKillReg?.gamerTag.orEmpty() else ""
                        },
                        onValueChange = { topFragger = it },
                        label = { Text("Top Fragger") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = kills.ifBlank {
                            if (highestKillValue > 0) highestKillValue.toString() else ""
                        },
                        onValueChange = { kills = it.filter(Char::isDigit) },
                        label = { Text("Kills") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val inputs = lobbyRegs.map { reg ->
                        PlayerKillResultInput(
                            registrationId = reg.id,
                            kills = killsByRegId[reg.id] ?: 0,
                            placementRank = when (reg.id) {
                                winnerRegId -> 1
                                runnerUpRegId -> 2
                                else -> 0
                            }
                        )
                    }
                    val resolvedWinner = winner.ifBlank {
                        lobbyRegs.firstOrNull { it.id == winnerRegId }?.gamerTag.orEmpty()
                    }
                    val resolvedRunner = runnerUp.ifBlank {
                        lobbyRegs.firstOrNull { it.id == runnerUpRegId }?.gamerTag.orEmpty()
                    }
                    val resolvedFragger = topFragger.ifBlank {
                        if (highestKillValue > 0) highestKillReg?.gamerTag.orEmpty() else resolvedWinner
                    }
                    val resolvedKills = maxOf(kills.toIntOrNull() ?: 0, highestKillValue)
                    onPublish(resolvedWinner, resolvedRunner, resolvedFragger, resolvedKills, inputs)
                },
                enabled = winner.trim().isNotEmpty() || winnerRegId != null
            ) {
                Text("Publish & Auto Credit ₹")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RegistrationsDialog(
    tournament: Tournament,
    registrations: List<TournamentRegistration>,
    onUpdateStatus: (registrationId: String, status: RegistrationStatus) -> Unit,
    onRecordKills: (registrationId: String, kills: Int) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val colors = EsportsTheme.colors
    val matching = registrations.filter { it.tournamentId == tournament.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Registrations (${matching.size})", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            if (matching.isEmpty()) {
                Text(
                    text = "No individual registration logs yet for ${tournament.title}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(310.dp)
                ) {
                    items(items = matching, key = { it.id }) { reg ->
                        var localKills by remember(reg.id, reg.killsCount) { mutableStateOf(reg.killsCount) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.navySurface,
                            border = BorderStroke(1.dp, colors.navyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${reg.slotNumber} ${reg.gamerTag}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (reg.isFirstMatch) {
                                        Text(
                                            text = "FIRST MATCH • ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.victoryGold
                                        )
                                    }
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
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Kills: $localKills (Est. ₹${localKills * tournament.perKillCoins})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.liveEmerald
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(
                                            onClick = { localKills = (localKills - 1).coerceAtLeast(0) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            modifier = Modifier.width(34.dp)
                                        ) { Text("-") }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        OutlinedButton(
                                            onClick = { localKills = (localKills + 1).coerceAtMost(99) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            modifier = Modifier.width(34.dp)
                                        ) { Text("+") }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Button(
                                            onClick = { onRecordKills(reg.id, localKills) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("Save", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(reg.id, RegistrationStatus.APPROVED) },
                                        enabled = reg.status != RegistrationStatus.APPROVED,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Approve", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(reg.id, RegistrationStatus.REJECTED) },
                                        enabled = reg.status != RegistrationStatus.REJECTED,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Reject", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun LeaderboardEditorDialog(
    initial: LeaderboardEntry?,
    onDismiss: () -> Unit,
    onSave: (entryId: String?, tag: String, uid: String, clan: String, booyahs: Int, kills: Int, points: Int) -> Unit
) {
    val colors = EsportsTheme.colors
    var gamerTag by remember { mutableStateOf(initial?.gamerTag ?: "") }
    var uid by remember { mutableStateOf(initial?.freeFireUid ?: "") }
    var clan by remember { mutableStateOf(initial?.clanName ?: "") }
    var booyahs by remember { mutableStateOf((initial?.booyahs ?: 0).toString()) }
    var kills by remember { mutableStateOf((initial?.totalKills ?: 0).toString()) }
    var points by remember { mutableStateOf((initial?.points ?: 1000).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text(
                text = if (initial == null) "Add Leaderboard Entry" else "Edit Leaderboard Entry",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = gamerTag,
                    onValueChange = { gamerTag = it },
                    label = { Text("Gamer Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uid,
                        onValueChange = { uid = it.filter(Char::isDigit) },
                        label = { Text("FF UID") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = clan,
                        onValueChange = { clan = it },
                        label = { Text("Clan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = booyahs,
                        onValueChange = { booyahs = it.filter(Char::isDigit) },
                        label = { Text("Booyahs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kills,
                        onValueChange = { kills = it.filter(Char::isDigit) },
                        label = { Text("Kills") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = points,
                        onValueChange = { points = it.filter(Char::isDigit) },
                        label = { Text("Points") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial?.id,
                        gamerTag,
                        uid,
                        clan,
                        booyahs.toIntOrNull() ?: 0,
                        kills.toIntOrNull() ?: 0,
                        points.toIntOrNull() ?: 0
                    )
                },
                enabled = gamerTag.trim().length >= 2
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
fun ManageCoinsDialog(
    player: PlayerAccount,
    onDismiss: () -> Unit,
    onApply: (deltaCoins: Int, reason: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var amountText by remember { mutableStateOf("250") }
    var isGrant by remember { mutableStateOf(true) }
    var reason by remember { mutableStateOf("Tournament Milestone Bonus") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Manage Wallet Balance (₹)", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${player.gamerTag.ifBlank { player.email }} • Current: ₹${player.coinBalance}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.victoryGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isGrant,
                        onClick = { isGrant = true },
                        label = { Text("Credit ₹") }
                    )
                    FilterChip(
                        selected = !isGrant,
                        onClick = { isGrant = false },
                        label = { Text("Deduct ₹") }
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason / Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val raw = amountText.toIntOrNull() ?: 0
            Button(
                onClick = { onApply(if (isGrant) raw else -raw, reason) },
                enabled = raw > 0
            ) {
                Text(if (isGrant) "Credit +₹$raw" else "Deduct -₹$raw")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReplySupportDialog(
    request: SupportRequest,
    onDismiss: () -> Unit,
    onSubmit: (reply: String, status: SupportStatus) -> Unit
) {
    val colors = EsportsTheme.colors
    var reply by remember { mutableStateOf(request.adminReply) }
    var status by remember { mutableStateOf(SupportStatus.RESOLVED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = {
            Text("Support Ticket • ${request.gamerTag}", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(request.subject, style = MaterialTheme.typography.titleSmall, color = colors.cyberCyan)
                Text(request.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    SupportStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it },
                    label = { Text("Admin Reply") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(reply, status) }) {
                Text("Update Ticket")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RotatePasscodeDialog(
    onDismiss: () -> Unit,
    onSave: (current: String, next: String, confirm: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Rotate Admin Passcode", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current Passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it },
                    label = { Text("New Passcode (8+ chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm New Passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(current, next, confirm) },
                enabled = current.isNotEmpty() && next.length >= 8 && next == confirm
            ) {
                Text("Update Passcode")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConfirmDeleteTournamentDialog(
    tournament: Tournament,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = EsportsTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Delete Tournament?", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text("Remove \"${tournament.title}\" and its lobby registrations? This action cannot be undone.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.hotRose)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun UpiSettingsDialog(
    initial: UpiSettings,
    onDismiss: () -> Unit,
    onSave: (upiId: String, displayName: String, showOnWallet: Boolean) -> Unit
) {
    val colors = EsportsTheme.colors
    var upiId by remember { mutableStateOf(initial.adminUpiId) }
    var displayName by remember { mutableStateOf(initial.displayName) }
    var showOnWallet by remember { mutableStateOf(initial.showOnWalletScreen) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Admin UPI Settings", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = initial.complianceNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.victoryGold
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("Admin UPI ID (e.g. sanjayesports@upi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display / Arena Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Display UPI ID on Wallet Screen", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = showOnWallet, onCheckedChange = { showOnWallet = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(upiId, displayName, showOnWallet) },
                enabled = upiId.contains("@") && upiId.trim().length >= 5
            ) {
                Text("Save UPI ID")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WithdrawalLimitsDialog(
    initial: WithdrawalLimitSettings,
    onDismiss: () -> Unit,
    onSave: (
        minWithdraw: Int,
        maxWithdraw: Int,
        dailyLimit: Int,
        minDeposit: Int,
        maxDeposit: Int,
        referralBonus: Int
    ) -> Unit
) {
    val colors = EsportsTheme.colors
    var minDepositText by remember { mutableStateOf(initial.minDepositCoins.toString()) }
    var maxDepositText by remember { mutableStateOf(initial.maxDepositCoins.toString()) }
    var minText by remember { mutableStateOf(initial.minCoins.toString()) }
    var maxText by remember { mutableStateOf(initial.maxCoins.toString()) }
    var dailyText by remember { mutableStateOf(initial.dailyRequestLimit.toString()) }
    var referralBonusText by remember { mutableStateOf(initial.referralBonusCoins.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Deposit, Withdraw & Referral", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Add Money (Deposit) Range", style = MaterialTheme.typography.labelMedium, color = colors.liveEmerald)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minDepositText,
                        onValueChange = { minDepositText = it.filter(Char::isDigit) },
                        label = { Text("Min ₹ (10+)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxDepositText,
                        onValueChange = { maxDepositText = it.filter(Char::isDigit) },
                        label = { Text("Max ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Withdraw Range", style = MaterialTheme.typography.labelMedium, color = colors.cyberCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minText,
                        onValueChange = { minText = it.filter(Char::isDigit) },
                        label = { Text("Min ₹ (10+)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxText,
                        onValueChange = { maxText = it.filter(Char::isDigit) },
                        label = { Text("Max ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = dailyText,
                    onValueChange = { dailyText = it.filter(Char::isDigit) },
                    label = { Text("Daily Withdrawal Request Limit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = referralBonusText,
                    onValueChange = { referralBonusText = it.filter(Char::isDigit) },
                    label = { Text("Referral Bonus (₹ per Verified Invite)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val minDepVal = minDepositText.toIntOrNull() ?: 0
            val maxDepVal = maxDepositText.toIntOrNull() ?: 0
            val minVal = minText.toIntOrNull() ?: 0
            val maxVal = maxText.toIntOrNull() ?: 0
            val dailyVal = dailyText.toIntOrNull() ?: 0
            val refBonusVal = referralBonusText.toIntOrNull() ?: -1
            Button(
                onClick = { onSave(minVal, maxVal, dailyVal, minDepVal, maxDepVal, refBonusVal) },
                enabled = minVal >= 10 && maxVal >= minVal && minDepVal >= 10 && maxDepVal >= minDepVal && dailyVal >= 1 && refBonusVal >= 0
            ) {
                Text("Save Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BanPlayerDialog(
    player: PlayerAccount,
    onDismiss: () -> Unit,
    onBan: (reason: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var reason by remember { mutableStateOf(player.banReason.ifBlank { "Fair-play / emulator rule violation" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Ban Player • ${player.gamerTag}", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "FF UID: ${player.freeFireUid}. Banned players cannot register for tournaments.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Ban Reason") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onBan(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.hotRose)
            ) {
                Text("Confirm Ban")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ProcessWithdrawalDialog(
    request: WithdrawalRequest,
    onDismiss: () -> Unit,
    onProcess: (approve: Boolean, note: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var note by remember { mutableStateOf(request.adminNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Review Request • ${request.gamerTag}", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "₹${request.coinsRequested} -> ${request.destinationUpiId}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.cyberCyan
                )
                Text(
                    text = "FF UID: ${request.freeFireUid}. Rejecting automatically refunds ₹${request.coinsRequested} to the player's wallet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Admin Review Note") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onProcess(false, note) }) {
                    Text("Reject & Refund", color = colors.hotRose)
                }
                Button(
                    onClick = { onProcess(true, note) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.liveEmerald)
                ) {
                    Text("Approve")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ProcessDepositDialog(
    request: DepositRequest,
    onDismiss: () -> Unit,
    onProcess: (approve: Boolean, note: String) -> Unit
) {
    val colors = EsportsTheme.colors
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.navyDeep,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text("Verify PhonePe UTR • ${request.gamerTag}", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Amount: ₹${request.coinsRequested}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.victoryGold
                )
                Text(
                    text = "UTR Number: ${request.utrNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.cyberCyan
                )
                Text(
                    text = "Paid To: ${request.upiIdPaidTo} • FF UID: ${request.freeFireUid}. Check your PhonePe app for this UTR before crediting.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Verification Note (Optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onProcess(false, note) }) {
                    Text("Reject", color = colors.hotRose)
                }
                Button(
                    onClick = { onProcess(true, note) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.liveEmerald,
                        contentColor = androidx.compose.ui.graphics.Color.Black
                    )
                ) {
                    Text("Credit +₹${request.coinsRequested}")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
