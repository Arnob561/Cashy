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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import com.example.data.model.CashyCategories
import com.example.data.model.CashyTransaction
import com.example.data.model.RecurringInterval
import com.example.data.model.SavingsGoal
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillIconButton
import com.example.ui.components.SkeletonCard
import com.example.ui.components.TransactionRow
import com.example.ui.theme.CashyExpenseCoral
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashyIncomeGreen
import com.example.ui.viewmodel.DataState
import com.example.util.CurrencyFormatter
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionsScreen(
    transactionsState: DataState<List<CashyTransaction>>,
    goals: List<SavingsGoal>,
    currency: String,
    defaultRoundUpMultiple: Int,
    initialAddType: TransactionType? = null,
    onDismissInitialAdd: () -> Unit = {},
    onBack: () -> Unit,
    onAddTransaction: (
        type: TransactionType,
        amount: Double,
        category: String,
        note: String,
        dateMillis: Long,
        recurring: RecurringInterval,
        roundUpAdded: Double,
        roundUpGoal: SavingsGoal?
    ) -> Unit,
    onUpdateTransaction: (CashyTransaction) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<String>("ALL") } // ALL, EXPENSE, INCOME
    var categoryFilter by remember { mutableStateOf("All") }
    var rangeFilter by remember { mutableStateOf("All") } // All, 7d, 30d

    var showAddSheet by remember(initialAddType) { mutableStateOf(initialAddType != null) }
    var editingTx by remember { mutableStateOf<CashyTransaction?>(null) }

    val rangeCutoff = remember(rangeFilter) {
        val now = System.currentTimeMillis()
        when (rangeFilter) {
            "7d" -> now - 7L * 86400_000L
            "30d" -> now - 30L * 86400_000L
            else -> 0L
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        testTag = "tx_back_btn"
                    )
                    Text(
                        text = "Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    PillIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Add transaction",
                        onClick = { editingTx = null; showAddSheet = true },
                        testTag = "tx_add_btn"
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search note or category") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tx_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "EXPENSE" to "Expenses", "INCOME" to "Income").forEach { (key, label) ->
                        val active = typeFilter == key
                        Surface(
                            onClick = { typeFilter = key },
                            shape = RoundedCornerShape(50),
                            color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    listOf("All", "7d", "30d").forEach { r ->
                        val active = rangeFilter == r
                        Surface(
                            onClick = { rangeFilter = r },
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = r,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("All") + CashyCategories.expenseCategories + "Salary").distinct().forEach { cat ->
                        val active = categoryFilter == cat
                        Surface(
                            onClick = { categoryFilter = cat },
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            when (transactionsState) {
                is DataState.Loading -> {
                    item { SkeletonCard(76) }
                    item { SkeletonCard(76) }
                    item { SkeletonCard(76) }
                }
                is DataState.Error -> {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.ReceiptLong,
                            title = "Couldn't load transactions",
                            subtitle = transactionsState.message
                        )
                    }
                }
                is DataState.Success -> {
                    val filtered = transactionsState.data
                        .filter { tx ->
                            (typeFilter == "ALL" || tx.type == typeFilter) &&
                                (categoryFilter == "All" || tx.category == categoryFilter) &&
                                tx.dateMillis >= rangeCutoff &&
                                (searchQuery.isBlank() ||
                                    tx.note.contains(searchQuery, ignoreCase = true) ||
                                    tx.category.contains(searchQuery, ignoreCase = true))
                        }
                        .sortedByDescending { it.dateMillis }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Outlined.ReceiptLong,
                                title = "No matching transactions",
                                subtitle = "Tap + to log your first income or expense, with optional round-up micro-saving.",
                                actionLabel = "Add transaction",
                                onAction = { editingTx = null; showAddSheet = true }
                            )
                        }
                    } else {
                        val grouped = filtered.groupBy { CurrencyFormatter.formatDayHeader(it.dateMillis) }
                        grouped.forEach { (dateLabel, itemsForDay) ->
                            item(key = "header_$dateLabel") {
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(itemsForDay, key = { it.id }) { tx ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            onDeleteTransaction(tx.id)
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(CashyExpenseCoral.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CashyExpenseCoral)
                                        }
                                    }
                                ) {
                                    TransactionRow(
                                        transaction = tx,
                                        currency = currency,
                                        onClick = {
                                            editingTx = tx
                                            showAddSheet = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        TransactionEditorSheet(
            existing = editingTx,
            defaultType = initialAddType ?: TransactionType.EXPENSE,
            goals = goals,
            currency = currency,
            defaultRoundUpMultiple = defaultRoundUpMultiple,
            onDismiss = {
                showAddSheet = false
                editingTx = null
                onDismissInitialAdd()
            },
            onSave = { type, amount, cat, note, rec, roundUpAmt, roundUpGoal ->
                if (editingTx != null) {
                    onUpdateTransaction(
                        editingTx!!.copy(
                            type = type.name,
                            amount = amount,
                            category = cat,
                            note = note,
                            recurring = rec.name
                        )
                    )
                } else {
                    onAddTransaction(type, amount, cat, note, System.currentTimeMillis(), rec, roundUpAmt, roundUpGoal)
                }
                showAddSheet = false
                editingTx = null
                onDismissInitialAdd()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TransactionEditorSheet(
    existing: CashyTransaction?,
    defaultType: TransactionType,
    goals: List<SavingsGoal>,
    currency: String,
    defaultRoundUpMultiple: Int,
    onDismiss: () -> Unit,
    onSave: (
        type: TransactionType,
        amount: Double,
        category: String,
        note: String,
        recurring: RecurringInterval,
        roundUpAdded: Double,
        roundUpGoal: SavingsGoal?
    ) -> Unit
) {
    var txType by remember { mutableStateOf(existing?.parsedType ?: defaultType) }
    var amountStr by remember { mutableStateOf(existing?.amount?.toString() ?: "") }
    var category by remember {
        mutableStateOf(
            existing?.category ?: if (txType == TransactionType.INCOME) "Salary" else "Food"
        )
    }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var recurring by remember { mutableStateOf(existing?.parsedRecurring ?: RecurringInterval.NONE) }
    var enableRoundUp by remember { mutableStateOf(existing == null && txType == TransactionType.EXPENSE && defaultRoundUpMultiple > 0) }
    var roundUpMultiple by remember { mutableStateOf(if (defaultRoundUpMultiple in listOf(10, 50, 100)) defaultRoundUpMultiple else 10) }
    var selectedGoalId by remember { mutableStateOf(goals.firstOrNull { !it.completed }?.id ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountStr.toDoubleOrNull() ?: 0.0
    val calculatedRoundUp = remember(parsedAmount, roundUpMultiple, enableRoundUp, txType) {
        if (!enableRoundUp || txType != TransactionType.EXPENSE || parsedAmount <= 0.0) 0.0
        else {
            val nextMult = ceil(parsedAmount / roundUpMultiple) * roundUpMultiple
            val diff = nextMult - parsedAmount
            if (diff <= 0.009) 0.0 else (diff * 100).toInt() / 100.0
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing != null) "Edit transaction" else "New transaction",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TransactionType.entries.forEach { t ->
                    val active = txType == t
                    Surface(
                        onClick = {
                            txType = t
                            category = if (t == TransactionType.INCOME) "Salary" else "Food"
                            enableRoundUp = (existing == null && t == TransactionType.EXPENSE && defaultRoundUpMultiple > 0)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(
                                text = if (t == TransactionType.EXPENSE) "Expense" else "Income",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it; error = null },
                label = { Text("Amount ($currency)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("tx_amount_input")
            )

            val catList = if (txType == TransactionType.INCOME) CashyCategories.incomeCategories else CashyCategories.expenseCategories
            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                catList.forEach { c ->
                    val active = category == c
                    Surface(
                        onClick = { category = c },
                        shape = RoundedCornerShape(50),
                        color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = c,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("tx_note_input")
            )

            Text("Recurring", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecurringInterval.entries.forEach { rec ->
                    val active = recurring == rec
                    Surface(
                        onClick = { recurring = rec },
                        shape = RoundedCornerShape(50),
                        color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = rec.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Round-Up Micro-Save Offer
            if (existing == null && txType == TransactionType.EXPENSE && goals.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, CashyIncomeGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Round-Up Micro-Save", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (calculatedRoundUp > 0) {
                                        "Auto-save +${CurrencyFormatter.format(calculatedRoundUp, currency)} to goal"
                                    } else {
                                        "Round expense up to nearest 10/50/100"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CashyIncomeGreen
                                )
                            }
                            Switch(checked = enableRoundUp, onCheckedChange = { enableRoundUp = it })
                        }
                        if (enableRoundUp) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10, 50, 100).forEach { m ->
                                    val active = roundUpMultiple == m
                                    Surface(
                                        onClick = { roundUpMultiple = m },
                                        shape = RoundedCornerShape(50),
                                        color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = "Nearest $m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                goals.filter { !it.completed }.forEach { g ->
                                    val active = selectedGoalId == g.id
                                    Surface(
                                        onClick = { selectedGoalId = g.id },
                                        shape = RoundedCornerShape(50),
                                        color = if (active) CashyIncomeGreen else MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = g.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    if (parsedAmount <= 0.0) {
                        error = "Enter an amount greater than 0."
                    } else {
                        val goalTarget = if (calculatedRoundUp > 0) goals.firstOrNull { it.id == selectedGoalId } else null
                        onSave(txType, parsedAmount, category, note.trim(), recurring, calculatedRoundUp, goalTarget)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("tx_save_button")
            ) {
                Text(if (existing != null) "Update" else "Save Transaction", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
