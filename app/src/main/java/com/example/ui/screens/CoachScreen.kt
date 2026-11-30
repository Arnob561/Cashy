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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.SavingsGoal
import com.example.ui.components.PillIconButton
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CashySignatureGradient
import com.example.ui.theme.CashyWarningAmber
import com.example.ui.theme.LocalCashyColors
import com.example.ui.viewmodel.CoachUiState
import com.example.util.CurrencyFormatter

@Composable
fun CoachScreen(
    uiState: CoachUiState,
    currency: String,
    transactions: List<CashyTransaction>,
    budgets: List<CategoryBudget>,
    goals: List<SavingsGoal>,
    onAnalyze: () -> Unit,
    onLoadFallback: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val extended = LocalCashyColors.current

    LaunchedEffect(Unit) {
        if (uiState is CoachUiState.Idle) {
            onAnalyze()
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
                        onClick = onBack
                    )
                    Text("Smart Saver Coach", style = MaterialTheme.typography.titleLarge)
                    PillIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Refresh analysis",
                        onClick = onAnalyze,
                        testTag = "coach_refresh_btn"
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CashySignatureGradient, RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF141414),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Gemini AI Financial Review",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF141414)
                            )
                            Text(
                                text = "Analyzes anonymized totals, budgets & goal timelines",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF2B2B2B)
                            )
                        }
                    }
                }
            }

            when (uiState) {
                is CoachUiState.Idle, is CoachUiState.Loading -> {
                    item { SkeletonCard(110) }
                    item { SkeletonCard(130) }
                    item { SkeletonCard(130) }
                }

                is CoachUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Couldn't reach Gemini Coach",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onAnalyze,
                                        colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Retry Gemini") }
                                    OutlinedButton(
                                        onClick = onLoadFallback,
                                        modifier = Modifier.weight(1f).testTag("coach_fallback_btn")
                                    ) { Text("Offline Coach") }
                                }
                            }
                        }
                    }
                }

                is CoachUiState.Success -> {
                    val advice = uiState.advice
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, Brush.linearGradient(listOf(CashyGradYellow, CashyGradLavender))),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Spending insight", style = MaterialTheme.typography.titleMedium)
                                    if (advice.isOfflineFallback) {
                                        Text("Offline Rule Estimate", style = MaterialTheme.typography.labelSmall, color = CashyWarningAmber)
                                    }
                                }
                                Text(
                                    text = advice.spendingInsight,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    item {
                        Text("Goal forecasts & weekly targets", style = MaterialTheme.typography.titleMedium)
                    }

                    items(advice.goalPredictions) { pred ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pred.goalName, style = MaterialTheme.typography.titleMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (pred.willMeetOnTime) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = if (pred.willMeetOnTime) CashyIncomeGreen else CashyWarningAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (pred.willMeetOnTime) "On track" else "Needs boost",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (pred.willMeetOnTime) CashyIncomeGreen else CashyWarningAmber
                                        )
                                    }
                                }
                                Text(
                                    text = "Suggested weekly saving: ${CurrencyFormatter.format(pred.suggestedWeeklySaving, currency)}/wk",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CashyGradYellow
                                )
                                if (pred.reason.isNotBlank()) {
                                    Text(
                                        text = pred.reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text("Actionable tips", style = MaterialTheme.typography.titleMedium)
                    }

                    items(advice.actionableTips) { tip ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = CashyGradYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(tip, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
