package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CashyCategories
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.ReminderType
import com.example.data.model.SavingReminder
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyErrorRed
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CashyWarningAmber
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import com.example.util.NotificationHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetsRemindersScreen(
    budgets: List<CategoryBudget>,
    reminders: List<SavingReminder>,
    transactions: List<CashyTransaction>,
    currency: String,
    onBack: () -> Unit,
    onUpsertBudget: (String, Double, String?) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onSaveReminder: (String, ReminderType, Double, Int, Boolean, String?) -> Unit,
    onToggleReminder: (SavingReminder) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onShowInAppAlert: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val extended = LocalCashyColors.current
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var inAppReminderBanner by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            NotificationHelper.sendReminderNotification(
                context,
                "Cashy Reminders Active",
                "You'll receive alerts for saving days, goal deadlines, and bills."
            )
            onShowInAppAlert("Notifications enabled!")
        } else {
            inAppReminderBanner = "Notification permission denied — Cashy will display reminders in-app."
        }
    }

    val monthCutoff = remember { System.currentTimeMillis() - 30L * 86400_000L }
    val spentByCategory = remember(transactions, monthCutoff) {
        transactions
            .filter { it.parsedType == TransactionType.EXPENSE && it.dateMillis >= monthCutoff }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Text("Budgets & Reminders", style = MaterialTheme.typography.titleLarge)
                    PillIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Add budget",
                        onClick = { showBudgetDialog = true },
                        testTag = "add_budget_btn"
                    )
                }
            }

            if (inAppReminderBanner != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CashyWarningAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, CashyWarningAmber)
                    ) {
                        Text(
                            text = inAppReminderBanner!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CashyWarningAmber,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                Text("Monthly category budgets", style = MaterialTheme.typography.titleMedium)
            }

            if (budgets.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.WarningAmber,
                        title = "No budgets configured",
                        subtitle = "Set monthly limits per category to receive overspending warnings.",
                        actionLabel = "Add budget",
                        onAction = { showBudgetDialog = true }
                    )
                }
            } else {
                items(budgets, key = { it.id }) { budget ->
                    val spent = spentByCategory[budget.category] ?: 0.0
                    val ratio = (spent / budget.monthlyLimit).toFloat().coerceAtLeast(0f)
                    val isOver = ratio >= 1f
                    val isNear = ratio >= 0.85f && !isOver
                    val barColor = when {
                        isOver -> CashyErrorRed
                        isNear -> CashyWarningAmber
                        else -> CashyIncomeGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isOver) CashyErrorRed else extended.border.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(budget.category, style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${CurrencyFormatter.format(spent, currency)} / ${CurrencyFormatter.format(budget.monthlyLimit, currency)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = barColor
                                    )
                                    IconButton(onClick = { onDeleteBudget(budget.id) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete budget", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(extended.innerSurface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceIn(0.03f, 1f))
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor)
                                )
                            }
                            if (isOver) {
                                Text(
                                    text = "Over monthly budget by ${CurrencyFormatter.format(spent - budget.monthlyLimit, currency)}!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CashyErrorRed
                                )
                            } else if (isNear) {
                                Text(
                                    text = "Approaching monthly limit (${(ratio * 100).toInt()}% used).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CashyWarningAmber
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saving & bill reminders", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasNotificationPermission(context)) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val next = reminders.firstOrNull { it.enabled }
                                val sent = NotificationHelper.sendReminderNotification(
                                    context,
                                    next?.title ?: "Cashy Saving Reminder",
                                    "Keep your savings streak alive today!"
                                )
                                if (sent) onShowInAppAlert("Reminder notification sent")
                                else inAppReminderBanner = "Reminder: ${next?.title ?: "Time for your scheduled saving transfer!"}"
                            }
                        }) {
                            Text("Test Alert")
                        }
                        TextButton(onClick = { showReminderDialog = true }) {
                            Text("+ Add")
                        }
                    }
                }
            }

            if (reminders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "No reminders yet",
                        subtitle = "Add reminders for saving days, goal deadlines, or monthly bills.",
                        actionLabel = "Add reminder",
                        onAction = { showReminderDialog = true }
                    )
                }
            } else {
                items(reminders, key = { it.id }) { rem ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${rem.parsedType.name.replace('_', ' ')} · Day ${rem.dayOfMonth} · ${CurrencyFormatter.format(rem.amount, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = rem.enabled, onCheckedChange = { onToggleReminder(rem) })
                            IconButton(onClick = { onDeleteReminder(rem.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete reminder", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        var selectedCat by remember { mutableStateOf("Food") }
        var limitStr by remember { mutableStateOf("500") }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Set monthly budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CashyCategories.expenseCategories.forEach { c ->
                            val active = selectedCat == c
                            Surface(
                                onClick = { selectedCat = c },
                                shape = RoundedCornerShape(50),
                                color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = c,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = limitStr,
                        onValueChange = { limitStr = it },
                        label = { Text("Monthly limit ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val l = limitStr.toDoubleOrNull() ?: 0.0
                        if (l > 0.0) {
                            val existingId = budgets.firstOrNull { it.category == selectedCat }?.id
                            onUpsertBudget(selectedCat, l, existingId)
                            showBudgetDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212))
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") } }
        )
    }

    if (showReminderDialog) {
        var title by remember { mutableStateOf("") }
        var remType by remember { mutableStateOf(ReminderType.SAVING_DAY) }
        var amtStr by remember { mutableStateOf("100") }
        var dayStr by remember { mutableStateOf("15") }
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            title = { Text("Add reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReminderType.entries.forEach { t ->
                            val active = remType == t
                            Surface(
                                onClick = { remType = t },
                                shape = RoundedCornerShape(50),
                                color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = t.name.substringBefore('_'),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amtStr,
                            onValueChange = { amtStr = it },
                            label = { Text("Amount") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dayStr,
                            onValueChange = { dayStr = it },
                            label = { Text("Day (1-31)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amtStr.toDoubleOrNull() ?: 0.0
                    val day = (dayStr.toIntOrNull() ?: 15).coerceIn(1, 31)
                    if (title.isNotBlank()) {
                        onSaveReminder(title.trim(), remType, amt, day, true, null)
                        showReminderDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showReminderDialog = false }) { Text("Cancel") } }
        )
    }
}
