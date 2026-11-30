package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ImpulseWishItem
import com.example.data.model.SavingsGoal
import com.example.data.model.WishStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WishlistScreen(
    items: List<ImpulseWishItem>,
    goals: List<SavingsGoal>,
    currency: String,
    onBack: () -> Unit,
    onAddWishItem: (String, Double, Int, String) -> Unit,
    onResolveWishItem: (ImpulseWishItem, Boolean, SavingsGoal?) -> Unit,
    onDeleteWishItem: (String) -> Unit
) {
    BackHandler { onBack() }

    val extended = LocalCashyColors.current
    var showAddDialog by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val totalSavedBySkipping = items.filter { it.parsedStatus == WishStatus.SKIPPED }.sumOf { it.price }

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
                    Text("Impulse Buy Delay", style = MaterialTheme.typography.titleLarge)
                    PillIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Add wish item",
                        onClick = { showAddDialog = true },
                        testTag = "add_wish_btn"
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("24–72h cooling-off vault", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Park tempting buys here. Skip them later to fund your goals.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Saved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(totalSavedBySkipping, currency),
                                style = MaterialTheme.typography.titleMedium,
                                color = CashyIncomeGreen
                            )
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Timer,
                        title = "No impulse items waiting",
                        subtitle = "Before buying something on impulse, put it on a 24–72h cooling-off timer.",
                        actionLabel = "Add wish item",
                        onAction = { showAddDialog = true }
                    )
                }
            } else {
                items(items.sortedBy { it.status != WishStatus.COOLING.name }, key = { it.id }) { wish ->
                    val linkedGoal = goals.firstOrNull { it.id == wish.targetGoalId }
                    val remainingMs = (wish.unlockAtMillis - nowMillis).coerceAtLeast(0L)
                    val hoursLeft = remainingMs / 3600_000L
                    val minsLeft = (remainingMs % 3600_000L) / 60_000L
                    val isCooling = wish.parsedStatus == WishStatus.COOLING
                    val readyToDecide = isCooling && remainingMs == 0L

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(wish.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${CurrencyFormatter.format(wish.price, currency)} · Goal: ${linkedGoal?.name ?: "General savings"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteWishItem(wish.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                }
                            }

                            when (wish.parsedStatus) {
                                WishStatus.COOLING -> {
                                    Text(
                                        text = if (readyToDecide) {
                                            "Cooling-off complete! Still want it?"
                                        } else {
                                            "Cooling off: ${hoursLeft}h ${minsLeft}m left (${wish.coolingHours}h timer)"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = if (readyToDecide) CashyGradYellow else CashyGradLavender
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onResolveWishItem(wish, true, linkedGoal) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = CashyIncomeGreen, contentColor = Color(0xFF121212)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Skip & Save", style = MaterialTheme.typography.labelLarge)
                                        }
                                        OutlinedButton(
                                            onClick = { onResolveWishItem(wish, false, linkedGoal) },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Bought It", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                                WishStatus.SKIPPED -> {
                                    Text(
                                        text = "Skipped! Added ${CurrencyFormatter.format(wish.price, currency)} to savings.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CashyIncomeGreen
                                    )
                                }
                                WishStatus.BOUGHT -> {
                                    Text(
                                        text = "Purchased after reflection.",
                                        style = MaterialTheme.typography.labelMedium,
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

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var priceStr by remember { mutableStateOf("") }
        var hours by remember { mutableIntStateOf(48) }
        var selectedGoalId by remember { mutableStateOf(goals.firstOrNull()?.id ?: "") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Delay an impulse buy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Item name") }, singleLine = true)
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Price ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text("Cooling-off timer", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24, 48, 72).forEach { h ->
                            val active = hours == h
                            Surface(
                                onClick = { hours = h },
                                shape = RoundedCornerShape(50),
                                color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    "${h}h",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    if (goals.isNotEmpty()) {
                        Text("If skipped, save to:", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            goals.forEach { g ->
                                val active = selectedGoalId == g.id
                                Surface(
                                    onClick = { selectedGoalId = g.id },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) CashyIncomeGreen else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        g.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = priceStr.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && p > 0.0) {
                        onAddWishItem(title.trim(), p, hours, selectedGoalId)
                        showAddDialog = false
                    }
                }) { Text("Start Timer") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
