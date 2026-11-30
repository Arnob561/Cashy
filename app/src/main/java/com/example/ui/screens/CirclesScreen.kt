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
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.SavingsCircle
import com.example.ui.components.CashyProgressBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CashyWarningAmber
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter

@Composable
fun CirclesScreen(
    circles: List<SavingsCircle>,
    currency: String,
    onBack: () -> Unit,
    onCreateCircle: (String, Double, Double) -> Unit,
    onContribute: (SavingsCircle, Double) -> Unit,
    onSendNudge: (SavingsCircle, String) -> Unit,
    onDeleteCircle: (String) -> Unit
) {
    BackHandler { onBack() }

    val extended = LocalCashyColors.current
    var showCreate by remember { mutableStateOf(false) }
    var contributeTarget by remember { mutableStateOf<SavingsCircle?>(null) }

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
                    Text("Shared Savings Circles", style = MaterialTheme.typography.titleLarge)
                    PillIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Create circle",
                        onClick = { showCreate = true },
                        testTag = "create_circle_btn"
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CashyGradLavender.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CashyGradLavender.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = CashyGradLavender)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Demo Mode: Peer circle members (Maya, Leo) are simulated locally while your circles persist to your Firestore account.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (circles.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Groups,
                        title = "No shared circles yet",
                        subtitle = "Create a demo savings circle to track group progress and send friendly nudges.",
                        actionLabel = "Create Demo Circle",
                        onAction = { showCreate = true }
                    )
                }
            } else {
                items(circles, key = { it.id }) { circle ->
                    val progress = if (circle.targetAmount > 0) (circle.savedAmount / circle.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                    val members = circle.parsedMembers()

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
                                    Text(circle.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${CurrencyFormatter.format(circle.savedAmount, currency)} of ${CurrencyFormatter.format(circle.targetAmount, currency)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CashyGradYellow
                                    )
                                }
                                Surface(shape = RoundedCornerShape(50), color = CashyWarningAmber.copy(alpha = 0.18f)) {
                                    Text(
                                        "DEMO",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CashyWarningAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteCircle(circle.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete circle", modifier = Modifier.size(18.dp))
                                }
                            }

                            CashyProgressBar(progress = progress, showPercentageLabels = true)

                            Text("Member leaderboard", style = MaterialTheme.typography.labelLarge)
                            members.forEach { member ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(CashyGradLavender.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = member.name.take(1).uppercase(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(member.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            CurrencyFormatter.format(member.contributed, currency),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CashyIncomeGreen
                                        )
                                        if (!member.name.startsWith("You")) {
                                            Spacer(Modifier.width(6.dp))
                                            OutlinedButton(
                                                onClick = { onSendNudge(circle, member.name) },
                                                shape = RoundedCornerShape(50),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Nudge", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }

                            if (circle.nudges.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = extended.innerSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = circle.nudges.first(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { contributeTarget = circle },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text("Add Your Contribution", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("2000") }
        var initialStr by remember { mutableStateOf("200") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create Shared Circle (Demo)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Circle name") }, singleLine = true)
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it },
                        label = { Text("Shared target ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = initialStr,
                        onValueChange = { initialStr = it },
                        label = { Text("Your initial share") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = targetStr.toDoubleOrNull() ?: 0.0
                    val init = initialStr.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && t > 0) {
                        onCreateCircle(name.trim(), t, init)
                        showCreate = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }

    if (contributeTarget != null) {
        var amtStr by remember { mutableStateOf("50") }
        AlertDialog(
            onDismissRequest = { contributeTarget = null },
            title = { Text("Contribute to ${contributeTarget!!.name}") },
            text = {
                OutlinedTextField(
                    value = amtStr,
                    onValueChange = { amtStr = it },
                    label = { Text("Amount ($currency)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amtStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        onContribute(contributeTarget!!, amt)
                        contributeTarget = null
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { contributeTarget = null }) { Text("Cancel") } }
        )
    }
}
