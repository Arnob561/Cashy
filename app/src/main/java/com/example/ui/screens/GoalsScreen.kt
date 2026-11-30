package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CashyCategories
import com.example.data.model.SavingsGoal
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoalCard
import com.example.ui.components.PillIconButton
import com.example.ui.components.SkeletonCard
import com.example.ui.components.presetDrawableFor
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashySignatureGradient
import com.example.ui.viewmodel.DataState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    goalsState: DataState<List<SavingsGoal>>,
    currency: String,
    onOpenMenu: () -> Unit,
    onGoalClick: (SavingsGoal) -> Unit,
    onCreateGoal: (
        name: String,
        targetAmount: Double,
        savedAmount: Double,
        deadlineMillis: Long,
        category: String,
        iconName: String,
        photoPreset: String?,
        photoUri: String?
    ) -> Unit
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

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
                        onClick = onOpenMenu,
                        testTag = "goals_menu_button"
                    )
                    PillIconButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = "Search goals",
                        onClick = { showSearch = !showSearch },
                        testTag = "goals_search_button"
                    )
                }
            }

            item {
                Text(
                    text = "My savings goals",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Light,
                        fontSize = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search goals") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Signature Gradient "Add new goal" card matching design
            item {
                Surface(
                    onClick = { showCreateSheet = true },
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .testTag("add_new_goal_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CashySignatureGradient)
                            .padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = "Add new goal",
                            tint = Color(0xFF181818),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                        )
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF2B2B2B)
                            )
                            Text(
                                text = "New goal",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 22.sp
                                ),
                                color = Color(0xFF121212)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Goal list",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            when (goalsState) {
                is DataState.Loading -> {
                    item { SkeletonCard(150) }
                    item { SkeletonCard(150) }
                }
                is DataState.Error -> {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Flag,
                            title = "Couldn't load goals",
                            subtitle = goalsState.message
                        )
                    }
                }
                is DataState.Success -> {
                    val filtered = goalsState.data.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Outlined.Flag,
                                title = "No savings goals yet",
                                subtitle = "Create your first goal and watch your Future You vision reveal as you save.",
                                actionLabel = "Add goal",
                                onAction = { showCreateSheet = true }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { goal ->
                            GoalCard(
                                goal = goal,
                                currency = currency,
                                onClick = { onGoalClick(goal) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        var name by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var starting by remember { mutableStateOf("0") }
        var monthsAhead by remember { mutableIntStateOf(6) }
        var category by remember { mutableStateOf("Travel") }
        var preset by remember { mutableStateOf<String?>("japan") }
        var pickedUri by remember { mutableStateOf<String?>(null) }
        var formError by remember { mutableStateOf<String?>(null) }

        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                pickedUri = uri.toString()
                preset = null
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Create savings goal",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; formError = null },
                    label = { Text("Goal name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_goal_name")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it; formError = null },
                        label = { Text("Target ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("create_goal_target")
                    )
                    OutlinedTextField(
                        value = starting,
                        onValueChange = { starting = it },
                        label = { Text("Starting") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CashyCategories.goalCategories.forEach { cat ->
                        val active = category == cat
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(50),
                            color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text("Deadline", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 6, 12, 24).forEach { m ->
                        val active = monthsAhead == m
                        Surface(
                            onClick = { monthsAhead = m },
                            shape = RoundedCornerShape(50),
                            color = if (active) CashyGradYellow else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${m}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Future You Photo", style = MaterialTheme.typography.labelLarge)
                    Surface(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload photo", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (!pickedUri.isNullOrBlank()) {
                    AsyncImage(
                        model = pickedUri,
                        contentDescription = "Picked goal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("japan" to "Japan", "emergency" to "Calm", "bike" to "Bike", "home" to "Home").forEach { (key, label) ->
                            val res = presetDrawableFor(key)
                            val active = preset == key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { preset = key; pickedUri = null }
                            ) {
                                if (res != null) {
                                    Image(
                                        painter = painterResource(id = res),
                                        contentDescription = label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) CashyGradYellow else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (formError != null) {
                    Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = {
                        val tVal = target.toDoubleOrNull() ?: 0.0
                        val sVal = starting.toDoubleOrNull() ?: 0.0
                        if (name.isBlank()) {
                            formError = "Enter a goal name."
                        } else if (tVal <= 0.0) {
                            formError = "Target must be greater than 0."
                        } else {
                            onCreateGoal(
                                name.trim(),
                                tVal,
                                sVal.coerceAtLeast(0.0),
                                System.currentTimeMillis() + monthsAhead * 30L * 86400_000L,
                                category,
                                "star",
                                preset,
                                pickedUri
                            )
                            showCreateSheet = false
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_goal_button")
                ) {
                    Text("Save Goal", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
