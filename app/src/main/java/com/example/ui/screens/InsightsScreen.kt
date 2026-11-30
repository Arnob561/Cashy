package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CashyCategories
import com.example.data.model.CashyTransaction
import com.example.data.model.GoalContribution
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyExpenseCoral
import com.example.ui.theme.CashyGradLavender
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CategoryLavender
import com.example.ui.theme.CategoryMint
import com.example.ui.theme.CategoryPink
import com.example.ui.theme.CategoryWhite
import com.example.ui.theme.CategoryYellow
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    transactions: List<CashyTransaction>,
    goals: List<SavingsGoal>,
    contributions: List<GoalContribution>,
    currency: String,
    onOpenMenu: () -> Unit,
    onOpenCoach: () -> Unit
) {
    val extended = LocalCashyColors.current

    val totalIncome = remember(transactions) {
        transactions.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
    }
    val totalExpense = remember(transactions) {
        transactions.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val totalSavedInGoals = remember(goals) { goals.sumOf { it.savedAmount } }
    val savingsRate = if (totalIncome > 0.0) (((totalIncome - totalExpense) / totalIncome) * 100.0).roundToInt() else 0

    val categorySlices = remember(transactions) {
        val expenses = transactions.filter { it.parsedType == TransactionType.EXPENSE }
        val sum = expenses.sumOf { it.amount }
        val colors = listOf(CategoryPink, CategoryMint, CategoryYellow, CategoryLavender, CategoryWhite)
        CashyCategories.expenseCategories.mapIndexed { idx, cat ->
            val catAmt = expenses.filter { it.category == cat }.sumOf { it.amount }
            val pct = if (sum > 0) ((catAmt / sum) * 100).roundToInt() else 0
            Triple(cat, catAmt to pct, colors[idx % colors.size])
        }.sortedByDescending { it.second.first }
    }

    // Savings cumulative curve points
    val growthPoints = remember(goals, contributions) {
        val sorted = contributions.sortedBy { it.dateMillis }
        if (sorted.isEmpty()) {
            listOf(0f, (totalSavedInGoals * 0.35).toFloat(), (totalSavedInGoals * 0.68).toFloat(), totalSavedInGoals.toFloat())
        } else {
            var running = 0.0
            val pts = mutableListOf(0f)
            sorted.forEach { c ->
                running = max(0.0, running + c.amount)
                pts.add(running.toFloat())
            }
            if (pts.last() < totalSavedInGoals.toFloat()) pts.add(totalSavedInGoals.toFloat())
            pts
        }
    }

    // Monthly comparison (last 4 months)
    val monthlyStats = remember(transactions) {
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("MMM", Locale.getDefault())
        val monthFmt = SimpleDateFormat("yyyyMM", Locale.getDefault())
        (3 downTo 0).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
            val key = monthFmt.format(c.time)
            val label = fmt.format(c.time)
            val mTxs = transactions.filter { monthFmt.format(Date(it.dateMillis)) == key }
            val inc = mTxs.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
            val exp = mTxs.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
            Triple(label, inc, exp)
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
                        icon = Icons.Rounded.Menu,
                        contentDescription = "Open menu",
                        onClick = onOpenMenu
                    )
                    Button(
                        onClick = onOpenCoach,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                        modifier = Modifier.height(36.dp).testTag("insights_open_coach")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Coach", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                Text(
                    text = "Financial insights",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Light, fontSize = 30.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 1. Income vs Expenses Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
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
                            Text("Income vs Expenses", style = MaterialTheme.typography.titleMedium)
                            Surface(shape = RoundedCornerShape(50), color = CashyGradYellow.copy(alpha = 0.2f)) {
                                Text(
                                    text = "Savings rate ${savingsRate.coerceAtLeast(0)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CashyGradYellow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val maxVal = max(1.0, max(totalIncome, totalExpense))
                        ComparisonBarRow("Income", totalIncome, (totalIncome / maxVal).toFloat(), CashyIncomeGreen, currency)
                        ComparisonBarRow("Expenses", totalExpense, (totalExpense / maxVal).toFloat(), CashyExpenseCoral, currency)
                    }
                }
            }

            // 2. Savings Growth Over Time Line Chart
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Savings growth", style = MaterialTheme.typography.titleMedium)
                                Text("Total across all goals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = CurrencyFormatter.format(totalSavedInGoals, currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = CashyGradYellow
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val maxY = (growthPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
                            val minY = 0f
                            val stepX = if (growthPoints.size > 1) size.width / (growthPoints.size - 1) else size.width
                            val coords = growthPoints.mapIndexed { idx, value ->
                                val x = idx * stepX
                                val norm = (value - minY) / (maxY - minY)
                                val y = size.height - (norm * size.height * 0.85f) - 10f
                                Offset(x, y)
                            }

                            if (coords.size >= 2) {
                                val linePath = Path().apply {
                                    moveTo(coords.first().x, coords.first().y)
                                    for (i in 0 until coords.size - 1) {
                                        val p0 = coords[i]
                                        val p1 = coords[i + 1]
                                        val cx = (p0.x + p1.x) / 2f
                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                    }
                                }
                                val fillPath = Path().apply {
                                    addPath(linePath)
                                    lineTo(coords.last().x, size.height)
                                    lineTo(coords.first().x, size.height)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(CashyGradYellow.copy(alpha = 0.28f), Color.Transparent)
                                    )
                                )
                                drawPath(
                                    path = linePath,
                                    brush = Brush.horizontalGradient(listOf(CashyGradYellow, CashyGradLavender)),
                                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                                )
                            }
                            coords.forEach { pt ->
                                drawCircle(color = CashyGradYellow, radius = 8f, center = pt)
                            }
                        }
                    }
                }
            }

            // 3. Category Breakdown
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Category breakdown", style = MaterialTheme.typography.titleMedium)
                        categorySlices.forEach { (cat, pair, color) ->
                            val (amt, pct) = pair
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(color)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(cat, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text("$pct%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(12.dp))
                                Text(CurrencyFormatter.format(amt, currency), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // 4. Monthly Comparison
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Monthly comparison", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(14.dp))
                        val maxMonthVal = max(1.0, monthlyStats.maxOfOrNull { max(it.second, it.third) } ?: 1.0)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            monthlyStats.forEach { (label, inc, exp) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .width(36.dp)
                                            .height(92.dp)
                                    ) {
                                        val incH = ((inc / maxMonthVal) * size.height).toFloat().coerceAtLeast(4f)
                                        val expH = ((exp / maxMonthVal) * size.height).toFloat().coerceAtLeast(4f)
                                        drawRect(
                                            color = CashyIncomeGreen,
                                            topLeft = Offset(0f, size.height - incH),
                                            size = Size(size.width * 0.44f, incH)
                                        )
                                        drawRect(
                                            color = CashyExpenseCoral,
                                            topLeft = Offset(size.width * 0.54f, size.height - expH),
                                            size = Size(size.width * 0.44f, expH)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun ComparisonBarRow(
    label: String,
    amount: Double,
    fraction: Float,
    color: Color,
    currency: String
) {
    val extended = LocalCashyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(CurrencyFormatter.format(amount, currency), style = MaterialTheme.typography.titleMedium)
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
                    .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
