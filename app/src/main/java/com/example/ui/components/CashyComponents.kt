package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CashyTransaction
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.ui.theme.CashyExpenseCoral
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.theme.CashyProgressGradient
import com.example.ui.theme.CashySignatureGradient
import com.example.ui.theme.CashySurfaceDark
import com.example.ui.theme.CategoryLavender
import com.example.ui.theme.CategoryMint
import com.example.ui.theme.CategoryPink
import com.example.ui.theme.CategoryWhite
import com.example.ui.theme.CategoryYellow
import com.example.ui.theme.LocalCashyColors
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun PillIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xFF1E1E1E),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .height(36.dp)
            .width(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun GradientHeader(
    userName: String,
    availableBalance: Double,
    currency: String,
    avatarUri: String?,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedBalance by animateFloatAsState(
        targetValue = availableBalance.toFloat(),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "balance_count_up"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(CashySignatureGradient)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillIconButton(
                icon = Icons.Rounded.Menu,
                contentDescription = "Open menu",
                onClick = onMenuClick,
                testTag = "home_menu_button"
            )
            Surface(
                onClick = onAvatarClick,
                shape = RoundedCornerShape(50),
                color = Color(0xFF1E1E1E),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_avatar_button")
                    .size(40.dp)
            ) {
                if (!avatarUri.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_cashy_logo),
                        contentDescription = "Cashy profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "Welcome,",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Light,
                        fontSize = 30.sp
                    ),
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = "${userName.ifBlank { "Sara" }}!",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    ),
                    color = Color(0xFF121212),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PillIconButton(
                icon = Icons.Rounded.Search,
                contentDescription = "Search transactions",
                onClick = onSearchClick,
                testTag = "home_search_button"
            )
        }

        Spacer(Modifier.height(18.dp))

        BalanceCard(
            balance = animatedBalance.toDouble(),
            currency = currency
        )
    }
}

@Composable
fun BalanceCard(
    balance: Double,
    currency: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF151515),
        modifier = modifier
            .fillMaxWidth()
            .testTag("balance_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Available balance",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFA8A8A8)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = CurrencyFormatter.format(balance, currency, withSpaceAfterSymbol = true),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 32.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun QuickActionTile(
    topLabel: String,
    bottomLabel: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .height(104.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$topLabel $bottomLabel",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = topLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = bottomLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

data class CategoryReportSlice(
    val category: String,
    val amount: Double,
    val percentage: Int,
    val color: Color
)

@Composable
fun CategoryBarChart(
    slices: List<CategoryReportSlice>,
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("financial_report_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Financial report",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Week", "Month", "Year").forEach { period ->
                        val active = selectedPeriod == period
                        Surface(
                            onClick = { onPeriodSelected(period) },
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.primary else extended.innerSurface,
                            modifier = Modifier.height(28.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = period,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            val maxPercent = (slices.maxOfOrNull { it.percentage } ?: 40).coerceAtLeast(10)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                slices.forEach { slice ->
                    val targetFraction = (slice.percentage.toFloat() / maxPercent.toFloat()).coerceIn(0.08f, 1f)
                    val animHeight by animateFloatAsState(
                        targetValue = if (slice.percentage == 0) 0.06f else targetFraction,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                        label = "bar_${slice.category}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extended.innerSurface)
                            .border(1.dp, extended.border, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "${slice.percentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(animHeight * 0.68f)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .background(slice.color)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Two-row legend matching design
            val firstRow = slices.take(3)
            val secondRow = slices.drop(3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                firstRow.forEach { LegendDot(it.category, it.color) }
            }
            if (secondRow.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    secondRow.forEach { LegendDot(it.category, it.color) }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CashyProgressBar(
    progress: Float,
    showPercentageLabels: Boolean = true,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_bar_fill"
    )
    val percent = (clamped * 100f).roundToInt()

    Column(modifier = modifier.fillMaxWidth()) {
        if (showPercentageLabels) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "0%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "100%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(extended.innerSurface)
                .border(1.dp, extended.border, RoundedCornerShape(50))
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(CashyProgressGradient)
                )
            }
        }
    }
}

@Composable
fun GoalCard(
    goal: SavingsGoal,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (!goal.photoPreset.isNullOrBlank() || !goal.photoUri.isNullOrBlank()) {
                        FutureYouThumbnail(
                            photoPreset = goal.photoPreset,
                            photoUri = goal.photoUri,
                            progress = goal.progressFraction,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "More details",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Progress",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            CashyProgressBar(progress = goal.progressFraction, showPercentageLabels = true)

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GoalStatColumn("Goal", CurrencyFormatter.format(goal.targetAmount, currency))
                GoalStatColumn("Saved", CurrencyFormatter.format(goal.savedAmount, currency))
                GoalStatColumn("Deadline", CurrencyFormatter.formatDate(goal.deadlineMillis))
            }
        }
    }
}

@Composable
private fun GoalStatColumn(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun presetDrawableFor(preset: String?): Int? {
    return when (preset) {
        "japan" -> R.drawable.img_goal_japan
        "emergency" -> R.drawable.img_goal_emergency
        "bike" -> R.drawable.img_goal_bike
        "home" -> R.drawable.img_goal_home
        else -> null
    }
}

@Composable
fun FutureYouThumbnail(
    photoPreset: String?,
    photoUri: String?,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val blurRadius = ((1f - progress.coerceIn(0f, 1f)) * 8f).dp
    val scrimAlpha = (1f - progress.coerceIn(0f, 1f)) * 0.55f
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF222222))
    ) {
        val resId = presetDrawableFor(photoPreset)
        val imgModifier = Modifier
            .fillMaxSize()
            .then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Goal preview",
                contentScale = ContentScale.Crop,
                modifier = imgModifier
            )
        } else if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Goal preview",
                contentScale = ContentScale.Crop,
                modifier = imgModifier
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
        )
    }
}

@Composable
fun FutureYouVisualizer(
    photoPreset: String?,
    photoUri: String?,
    progress: Float,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = if (completed) 1f else progress.coerceIn(0f, 1f)
    val blurRadius = ((1f - clamped) * 20f).dp
    val scrimAlpha = (1f - clamped) * 0.72f
    val resId = presetDrawableFor(photoPreset)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF20221C), Color(0xFF1F1F29)))
            )
    ) {
        val imgMod = Modifier
            .fillMaxSize()
            .then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Future You goal vision",
                contentScale = ContentScale.Crop,
                modifier = imgMod
            )
        } else if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Future You goal vision",
                contentScale = ContentScale.Crop,
                modifier = imgMod
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
        )

        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFE6EEA6),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (clamped >= 1f) "Future You: 100% Unlocked!" else "Future You: ${(clamped * 100).roundToInt()}% Clear",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: CashyTransaction,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    val isIncome = transaction.parsedType == TransactionType.INCOME
    val (catIcon, catColor) = categoryVisuals(transaction.category)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(catColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = catIcon,
                    contentDescription = transaction.category,
                    tint = catColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.note.ifBlank { transaction.category },
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (transaction.recurring != "NONE") {
                        Text(
                            text = " · ${transaction.recurring.lowercase().replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (transaction.roundUpAdded > 0) {
                        Text(
                            text = " · +${CurrencyFormatter.format(transaction.roundUpAdded, currency)} saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = CashyIncomeGreen
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = (if (isIncome) "+" else "-") + CurrencyFormatter.format(transaction.amount, currency),
                style = MaterialTheme.typography.titleMedium,
                color = if (isIncome) CashyIncomeGreen else CashyExpenseCoral
            )
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> {
    return when (category) {
        "Food" -> Icons.Outlined.Fastfood to CategoryPink
        "Housing" -> Icons.Outlined.Home to CategoryMint
        "Transport" -> Icons.Outlined.DirectionsCar to CategoryYellow
        "Entertainment" -> Icons.Outlined.Movie to CategoryLavender
        "Salary", "Freelance", "Investment" -> Icons.Outlined.WorkOutline to CashyIncomeGreen
        else -> Icons.Outlined.AccountBalanceWallet to CategoryWhite
    }
}

@Composable
fun SkeletonCard(heightDp: Int = 110, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CashySurfaceDark.copy(alpha = 0.65f),
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp))
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalCashyColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
