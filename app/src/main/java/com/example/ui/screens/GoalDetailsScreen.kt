package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GoalContribution
import com.example.data.model.SavingsGoal
import com.example.ui.components.CashyProgressBar
import com.example.ui.components.FutureYouVisualizer
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyExpenseCoral
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CashySignatureGradient
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import kotlin.math.max

@Composable
fun GoalDetailsScreen(
    goal: SavingsGoal,
    contributions: List<GoalContribution>,
    currency: String,
    onBack: () -> Unit,
    onContribute: (Double, String) -> Unit,
    onUpdateGoal: (SavingsGoal) -> Unit,
    onMarkCompleted: () -> Unit,
    onDeleteGoal: () -> Unit
) {
    BackHandler { onBack() }

    val extended = LocalCashyColors.current
    var showMoneyDialog by remember { mutableStateOf<Boolean?>(null) } // true=add, false=withdraw
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var celebrateBanner by remember(goal.completed, goal.progressPercent) {
        mutableStateOf(goal.completed || goal.progressPercent >= 100)
    }

    val goalContributions = remember(contributions, goal.id) {
        contributions.filter { it.goalId == goal.id }.sortedByDescending { it.dateMillis }
    }

    val projectedText = remember(goal, goalContributions) {
        val remaining = max(0.0, goal.targetAmount - goal.savedAmount)
        if (remaining <= 0.0 || goal.completed) {
            "Goal reached!"
        } else {
            val totalDeposits = goalContributions.filter { it.amount > 0 }.sumOf { it.amount }
            val avgDeposit = if (goalContributions.isNotEmpty()) totalDeposits / max(1, goalContributions.size) else 150.0
            val estimatedMonths = max(1, (remaining / max(50.0, avgDeposit)).toInt())
            val projMillis = System.currentTimeMillis() + estimatedMonths * 30L * 86400_000L
            CurrencyFormatter.formatDate(projMillis, "MMM yyyy")
        }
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
                        onClick = onBack,
                        testTag = "goal_details_back"
                    )
                    Row {
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_goal_button")) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit goal")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("delete_goal_button")) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete goal", tint = CashyExpenseCoral)
                        }
                    }
                }
            }

            item {
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                AnimatedVisibility(
                    visible = celebrateBanner,
                    enter = fadeIn() + scaleIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .background(CashySignatureGradient)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Celebration, contentDescription = null, tint = Color(0xFF141414))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Goal Completed!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF141414)
                                )
                                Text(
                                    text = "Your Future You vision is 100% unlocked.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF2B2B2B)
                                )
                            }
                        }
                    }
                }
            }

            item {
                FutureYouVisualizer(
                    photoPreset = goal.photoPreset,
                    photoUri = goal.photoUri,
                    progress = goal.progressFraction,
                    completed = goal.completed
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        CashyProgressBar(progress = goal.progressFraction, showPercentageLabels = true)
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Saved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CurrencyFormatter.format(goal.savedAmount, currency), style = MaterialTheme.typography.titleMedium)
                            }
                            Column {
                                Text("Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CurrencyFormatter.format(goal.targetAmount, currency), style = MaterialTheme.typography.titleMedium)
                            }
                            Column {
                                Text("Projected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(projectedText, style = MaterialTheme.typography.titleMedium, color = CashyGradYellow)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showMoneyDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("goal_add_money_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Money")
                    }
                    OutlinedButton(
                        onClick = { showMoneyDialog = false },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("goal_withdraw_btn")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Withdraw")
                    }
                }
            }

            if (!goal.completed) {
                item {
                    OutlinedButton(
                        onClick = {
                            celebrateBanner = true
                            onMarkCompleted()
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CashyIncomeGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Mark Goal as Completed")
                    }
                }
            }

            item {
                Text(
                    text = "Contribution history",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (goalContributions.isEmpty()) {
                item {
                    Text(
                        text = "No contributions logged yet. Tap Add Money or enable Round-Ups!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(goalContributions, key = { it.id }) { item ->
                    val isDeposit = item.amount >= 0
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.note.ifBlank { if (isDeposit) "Deposit" else "Withdrawal" },
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatDate(item.dateMillis)} · ${item.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = (if (isDeposit) "+" else "-") + CurrencyFormatter.format(kotlin.math.abs(item.amount), currency),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDeposit) CashyIncomeGreen else CashyExpenseCoral
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMoneyDialog != null) {
        val isDeposit = showMoneyDialog!!
        var amountStr by remember { mutableStateOf("") }
        var noteStr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMoneyDialog = null },
            title = { Text(if (isDeposit) "Add to ${goal.name}" else "Withdraw from ${goal.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = noteStr,
                        onValueChange = { noteStr = it },
                        label = { Text("Note (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onContribute(
                                if (isDeposit) amt else -amt,
                                noteStr.ifBlank { if (isDeposit) "Manual deposit" else "Withdrawal" }
                            )
                            showMoneyDialog = null
                        }
                    }
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showMoneyDialog = null }) { Text("Cancel") }
            }
        )
    }

    if (showEditDialog) {
        var editName by remember { mutableStateOf(goal.name) }
        var editTarget by remember { mutableStateOf(goal.targetAmount.toString()) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Goal name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTarget,
                        onValueChange = { editTarget = it },
                        label = { Text("Target amount") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = editTarget.toDoubleOrNull() ?: goal.targetAmount
                    if (editName.isNotBlank() && t > 0) {
                        onUpdateGoal(goal.copy(name = editName.trim(), targetAmount = t))
                        showEditDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${goal.name}?") },
            text = { Text("This permanently removes the goal from your account.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteGoal()
                        onBack()
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
