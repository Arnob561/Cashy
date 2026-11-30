package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.R
import com.example.data.model.CashyCategories
import com.example.ui.components.presetDrawableFor
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.CashySignatureGradient

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    isBusy: Boolean,
    onFinish: (
        name: String,
        currency: String,
        firstGoalName: String,
        firstGoalTarget: Double,
        firstGoalPreset: String?,
        optionalPin: String?,
        seedDemo: Boolean
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initialName.ifBlank { "Sara" }) }
    var currency by remember { mutableStateOf("USD") }
    var firstGoalName by remember { mutableStateOf("") }
    var firstGoalTarget by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf<String?>("japan") }
    var optionalPin by remember { mutableStateOf("") }
    var seedDemo by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Top step indicator & logo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cashy_logo),
                        contentDescription = "Cashy logo",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Cashy",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Step ${step + 1} of 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))

            // Progress pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (idx <= step) CashyGradYellow else Color(0xFF2B2B2B)
                            )
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            when (step) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(CashySignatureGradient)
                            .padding(22.dp)
                    ) {
                        Column {
                            Text(
                                text = "Let's personalize",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Light),
                                color = Color(0xFF141414)
                            )
                            Text(
                                text = "your Cashy space",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF141414)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; validationError = null },
                        label = { Text("What should we call you?") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Primary currency",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CashyCategories.currencies.forEach { (code, symbol) ->
                            val selected = currency == code
                            Surface(
                                onClick = { currency = code },
                                shape = RoundedCornerShape(50),
                                color = if (selected) CashyGradYellow else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (selected) CashyGradYellow else Color(0xFF333333))
                            ) {
                                Text(
                                    text = "$symbol $code",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "Add a personal goal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Optional — or keep our starter goals like Trip to Japan & Emergency Fund.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = firstGoalName,
                        onValueChange = { firstGoalName = it; validationError = null },
                        label = { Text("Goal name (e.g., Summer Holiday)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_goal_name")
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = firstGoalTarget,
                        onValueChange = { firstGoalTarget = it; validationError = null },
                        label = { Text("Target amount ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_goal_target")
                    )

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Future You vision photo",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("japan" to "Japan", "emergency" to "Home", "bike" to "Bike", "home" to "Villa").forEach { (preset, label) ->
                            val selected = selectedPreset == preset
                            val resId = presetDrawableFor(preset)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedPreset = preset }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF222222))
                                        .then(
                                            if (selected) Modifier.padding(2.dp) else Modifier
                                        )
                                ) {
                                    if (resId != null) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (selected) CashyGradYellow else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "Security & starter data",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = optionalPin,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) optionalPin = it },
                        label = { Text("Optional 4-digit PIN lock (leave blank to skip)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_pin_input")
                    )

                    Spacer(Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Load demo savings & activity",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Includes Trip to Japan, Emergency Fund, transactions, budgets, and a 52-week challenge.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(checked = seedDemo, onCheckedChange = { seedDemo = it })
                        }
                    }
                }
            }

            if (validationError != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text("Back")
                }
            }
            Button(
                onClick = {
                    when (step) {
                        0 -> {
                            if (name.isBlank()) {
                                validationError = "Please enter your name."
                            } else {
                                step = 1
                            }
                        }
                        1 -> {
                            val parsedTarget = firstGoalTarget.toDoubleOrNull() ?: 0.0
                            if (firstGoalName.isNotBlank() && parsedTarget <= 0.0) {
                                validationError = "Enter a valid target amount greater than 0."
                            } else {
                                step = 2
                            }
                        }
                        2 -> {
                            if (optionalPin.isNotEmpty() && optionalPin.length != 4) {
                                validationError = "PIN must be 4 digits or left blank."
                            } else {
                                onFinish(
                                    name.trim(),
                                    currency,
                                    firstGoalName.trim(),
                                    firstGoalTarget.toDoubleOrNull() ?: 0.0,
                                    selectedPreset,
                                    optionalPin.ifBlank { null },
                                    seedDemo
                                )
                            }
                        }
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CashyGradYellow,
                    contentColor = Color(0xFF121212)
                ),
                modifier = Modifier
                    .weight(1.5f)
                    .height(54.dp)
                    .testTag("onboarding_next_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF121212), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (step < 2) "Continue" else "Launch Cashy",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
