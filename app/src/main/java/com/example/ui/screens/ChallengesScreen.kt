package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ChallengeKind
import com.example.data.model.SavingChallenge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChallengesScreen(
    challenges: List<SavingChallenge>,
    currency: String,
    onBack: () -> Unit,
    onCreateChallenge: (String, ChallengeKind, Int, Double) -> Unit,
    onCheckInToday: (SavingChallenge) -> Unit,
    onDeleteChallenge: (String) -> Unit
) {
    BackHandler { onBack() }

    val extended = LocalCashyColors.current
    var showCreate by remember { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val last14Days = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("dd", Locale.US)
        (13 downTo 0).map { d ->
            val millis = System.currentTimeMillis() - d * 86400_000L
            fmt.format(Date(millis)) to dayFmt.format(Date(millis))
        }
    }

    val maxStreak = challenges.maxOfOrNull { it.streakCount } ?: 0
    val totalSaved = challenges.sumOf { it.totalSaved }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Text("Micro-Save Challenges", style = MaterialTheme.typography.titleLarge)
                    PillIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "New challenge",
                        onClick = { showCreate = true },
                        testTag = "add_challenge_btn"
                    )
                }
            }

            // Streak & Milestones Header
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = CashyGradYellow, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("$maxStreak-day best streak", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Saved ${CurrencyFormatter.format(totalSaved, currency)} via challenges",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Milestone Badges
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MilestoneBadge("First Step", maxStreak >= 1)
                            MilestoneBadge("7-Day Fire", maxStreak >= 7)
                            MilestoneBadge("30-Day Habit", maxStreak >= 30)
                        }
                    }
                }
            }

            if (challenges.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.LocalFireDepartment,
                        title = "Start a micro-save challenge",
                        subtitle = "Try the 52-week saver, No-Spend Day, or Save Fixed Daily Amount.",
                        actionLabel = "Start challenge",
                        onAction = { showCreate = true }
                    )
                }
            } else {
                items(challenges, key = { it.id }) { ch ->
                    val checkedToday = ch.completedDates.contains(todayStr)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${ch.streakCount} streak · ${CurrencyFormatter.format(ch.totalSaved, currency)} saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CashyIncomeGreen
                                    )
                                }
                                IconButton(onClick = { onDeleteChallenge(ch.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                }
                            }

                            // 14-day challenge calendar strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                last14Days.takeLast(7).forEach { (iso, dayNum) ->
                                    val done = ch.completedDates.contains(iso)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(if (done) CashyGradYellow else extended.innerSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (done) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color(0xFF121212), modifier = Modifier.size(16.dp))
                                            } else {
                                                Text(dayNum, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onCheckInToday(ch) },
                                enabled = !checkedToday,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (checkedToday) extended.innerSurface else CashyGradYellow,
                                    contentColor = if (checkedToday) CashyIncomeGreen else Color(0xFF121212)
                                ),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(
                                    text = if (checkedToday) "Checked in today!" else "Check in today (+${CurrencyFormatter.format(ch.dailyAmount, currency)})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var kind by remember { mutableStateOf(ChallengeKind.FIXED_DAILY) }
        var dailyStr by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New savings challenge") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Challenge title") }, singleLine = true)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            ChallengeKind.FIFTY_TWO_WEEK to "52-Week Saver",
                            ChallengeKind.NO_SPEND_DAY to "No-Spend Day",
                            ChallengeKind.FIXED_DAILY to "Fixed Daily Save"
                        ).forEach { (k, label) ->
                            val active = kind == k
                            Surface(
                                onClick = { kind = k; if (title.isBlank()) title = label },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = dailyStr,
                        onValueChange = { dailyStr = it },
                        label = { Text("Amount per check-in ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = dailyStr.toDoubleOrNull() ?: 5.0
                    val days = if (kind == ChallengeKind.FIFTY_TWO_WEEK) 52 else 30
                    if (title.isNotBlank()) {
                        onCreateChallenge(title.trim(), kind, days, amt.coerceAtLeast(0.0))
                        showCreate = false
                    }
                }) { Text("Start") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MilestoneBadge(label: String, unlocked: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (unlocked) CashyGradLavender.copy(alpha = 0.25f) else Color(0xFF191919),
        border = BorderStroke(1.dp, if (unlocked) CashyGradLavender else Color(0xFF2D2D2D))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = null,
                tint = if (unlocked) CashyGradYellow else Color(0xFF666666),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (unlocked) Color.White else Color(0xFF777777)
            )
        }
    }
}
