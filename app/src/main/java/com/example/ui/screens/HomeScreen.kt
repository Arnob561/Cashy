package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CashyCategories
import com.example.data.model.CashyTransaction
import com.example.data.model.CoachAdvice
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.ui.components.CategoryBarChart
import com.example.ui.components.CategoryReportSlice
import com.example.ui.components.GradientHeader
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CategoryLavender
import com.example.ui.theme.CategoryMint
import com.example.ui.theme.CategoryPink
import com.example.ui.theme.CategoryWhite
import com.example.ui.theme.CategoryYellow
import com.example.ui.theme.LocalCashyColors
import com.example.ui.viewmodel.DataState
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    profileState: DataState<UserProfile?>,
    transactionsState: DataState<List<CashyTransaction>>,
    coachPreview: CoachAdvice?,
    onOpenMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onViewTransactions: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenCircles: () -> Unit
) {
    val extended = LocalCashyColors.current
    val profile = (profileState as? DataState.Success)?.data
    val currency = profile?.currency ?: "USD"
    val userName = profile?.name ?: "Sara"

    var selectedPeriod by remember { mutableStateOf("Month") }

    val transactions = (transactionsState as? DataState.Success)?.data ?: emptyList()

    val periodCutoff = remember(selectedPeriod) {
        val now = System.currentTimeMillis()
        when (selectedPeriod) {
            "Week" -> now - 7L * 86400_000L
            "Month" -> now - 30L * 86400_000L
            else -> now - 365L * 86400_000L
        }
    }

    val allIncome = remember(transactions) {
        transactions.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
    }
    val allExpense = remember(transactions) {
        transactions.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val availableBalance = allIncome - allExpense

    val periodTxs = remember(transactions, periodCutoff) {
        transactions.filter { it.dateMillis >= periodCutoff }
    }
    val recentIncome = remember(periodTxs) {
        periodTxs.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
    }
    val recentExpense = remember(periodTxs) {
        periodTxs.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    val reportSlices = remember(periodTxs) {
        val expenses = periodTxs.filter { it.parsedType == TransactionType.EXPENSE }
        val total = expenses.sumOf { it.amount }
        val colorMap = mapOf(
            "Food" to CategoryPink,
            "Housing" to CategoryMint,
            "Transport" to CategoryYellow,
            "Entertainment" to CategoryLavender,
            "Other" to CategoryWhite
        )
        CashyCategories.expenseCategories.map { cat ->
            val catSum = expenses.filter { it.category == cat }.sumOf { it.amount }
            val pct = if (total > 0.0) ((catSum / total) * 100.0).roundToInt() else 0
            CategoryReportSlice(
                category = cat,
                amount = catSum,
                percentage = pct,
                color = colorMap[cat] ?: CategoryWhite
            )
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
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                GradientHeader(
                    userName = userName,
                    availableBalance = availableBalance,
                    currency = currency,
                    avatarUri = profile?.avatarUri,
                    onMenuClick = onOpenMenu,
                    onSearchClick = onOpenSearch,
                    onAvatarClick = onOpenProfile
                )
            }

            item {
                Spacer(Modifier.height(14.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    if (transactionsState is DataState.Loading) {
                        SkeletonCard(heightDp = 96)
                        Spacer(Modifier.height(12.dp))
                        SkeletonCard(heightDp = 104)
                        Spacer(Modifier.height(12.dp))
                        SkeletonCard(heightDp = 210)
                    } else {
                        // Recent Income & Expenses Summary Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_summary_card")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent income",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(recentIncome, currency, withSpaceAfterSymbol = true),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    color = extended.border.copy(alpha = 0.45f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent expenses",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(recentExpense, currency, withSpaceAfterSymbol = true),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // 3 Quick Action Tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionTile(
                                topLabel = "Add",
                                bottomLabel = "Expense",
                                icon = Icons.Outlined.RemoveCircleOutline,
                                onClick = onAddExpense,
                                testTag = "quick_add_expense",
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                topLabel = "Add",
                                bottomLabel = "Income",
                                icon = Icons.Outlined.AddCircleOutline,
                                onClick = onAddIncome,
                                testTag = "quick_add_income",
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                topLabel = "View",
                                bottomLabel = "Transaction",
                                icon = Icons.Outlined.CheckCircleOutline,
                                onClick = onViewTransactions,
                                testTag = "quick_view_transactions",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        // Financial Report Bar Chart Card
                        CategoryBarChart(
                            slices = reportSlices,
                            selectedPeriod = selectedPeriod,
                            onPeriodSelected = { selectedPeriod = it }
                        )

                        Spacer(Modifier.height(14.dp))

                        // AI Smart Saver Coach Card
                        Surface(
                            onClick = onOpenCoach,
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                Brush.linearGradient(listOf(CashyGradYellow, CashyGradLavender))
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_coach_card")
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(
                                                    Brush.linearGradient(listOf(CashyGradYellow, CashyGradLavender)),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = "AI Coach",
                                                tint = Color(0xFF121212),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Smart Saver Coach",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Powered by Gemini",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Open Coach",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = coachPreview?.spendingInsight
                                        ?: "Tap to analyze your recent spending, get weekly saving targets, and check goal forecasts.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "Saving tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ToolShortcutPill(
                            label = "Budgets & Alerts",
                            icon = Icons.Outlined.NotificationsActive,
                            accent = CategoryMint,
                            onClick = onOpenBudgets,
                            testTag = "shortcut_budgets"
                        )
                    }
                    item {
                        ToolShortcutPill(
                            label = "Challenges",
                            icon = Icons.Outlined.LocalFireDepartment,
                            accent = CategoryYellow,
                            onClick = onOpenChallenges,
                            testTag = "shortcut_challenges"
                        )
                    }
                    item {
                        ToolShortcutPill(
                            label = "Impulse Delay",
                            icon = Icons.Outlined.Timer,
                            accent = CategoryPink,
                            onClick = onOpenWishlist,
                            testTag = "shortcut_wishlist"
                        )
                    }
                    item {
                        ToolShortcutPill(
                            label = "Circles (Demo)",
                            icon = Icons.Rounded.Groups,
                            accent = CategoryLavender,
                            onClick = onOpenCircles,
                            testTag = "shortcut_circles"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolShortcutPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val extended = LocalCashyColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.7f)),
        modifier = Modifier
            .height(52.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
