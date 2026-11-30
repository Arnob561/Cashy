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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LocalSecurityPrefs
import com.example.data.model.CashyCategories
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.SavingsGoal
import com.example.data.model.UserProfile
import com.example.ui.components.PillIconButton
import com.example.ui.theme.CashyErrorRed
import com.example.ui.theme.CashyGradYellow
import com.example.ui.theme.LocalCashyColors
import com.example.util.CsvJsonExporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    securityPrefs: LocalSecurityPrefs,
    goals: List<SavingsGoal>,
    transactions: List<CashyTransaction>,
    budgets: List<CategoryBudget>,
    onOpenMenu: () -> Unit,
    onSaveProfile: (name: String, currency: String, roundUpMultiple: Int, avatarUri: String?, darkTheme: Boolean) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onSetPin: (String?) -> Unit,
    onImportJson: (String) -> Unit,
    onResetDemoData: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val extended = LocalCashyColors.current

    var name by remember(profile?.name) { mutableStateOf(profile?.name ?: "Sara") }
    var currency by remember(profile?.currency) { mutableStateOf(profile?.currency ?: "USD") }
    var roundUpMultiple by remember(profile?.roundUpMultiple) { mutableIntStateOf(profile?.roundUpMultiple ?: 10) }
    var avatarUri by remember(profile?.avatarUri) { mutableStateOf(profile?.avatarUri) }
    val darkTheme = profile?.darkTheme ?: true

    var showPinDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarUri = uri.toString()
            onSaveProfile(name, currency, roundUpMultiple, avatarUri, darkTheme)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csv = CsvJsonExporter.exportTransactionsCsv(transactions)
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                onShowMessage("Exported CSV successfully")
            } catch (e: Exception) {
                onShowMessage("Export failed: ${e.localizedMessage}")
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = CsvJsonExporter.exportAllJson(goals, transactions, budgets)
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                onShowMessage("Exported JSON backup")
            } catch (e: Exception) {
                onShowMessage("Export failed: ${e.localizedMessage}")
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                if (content.isNotBlank()) onImportJson(content)
            } catch (e: Exception) {
                onShowMessage("Import failed: ${e.localizedMessage}")
            }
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
                    Text("Profile & Settings", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(54.dp))
                }
            }

            // Avatar + Name Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF222222))
                                .clickable {
                                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!avatarUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = avatarUri,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.img_cashy_logo),
                                    contentDescription = "Profile avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(CashyGradYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.PhotoCamera, contentDescription = "Change photo", tint = Color(0xFF121212), modifier = Modifier.size(14.dp))
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )

                        Text("Currency", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CashyCategories.currencies.forEach { (code, sym) ->
                                val active = currency == code
                                Surface(
                                    onClick = { currency = code },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) CashyGradYellow else extended.innerSurface
                                ) {
                                    Text(
                                        "$sym $code",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Text("Default Round-Up", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(0 to "Off", 10 to "10", 50 to "50", 100 to "100").forEach { (mult, label) ->
                                val active = roundUpMultiple == mult
                                Surface(
                                    onClick = { roundUpMultiple = mult },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) CashyGradYellow else extended.innerSurface,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onSaveProfile(name.trim(), currency, roundUpMultiple, avatarUri, darkTheme) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CashyGradYellow, contentColor = Color(0xFF121212)),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_btn")
                        ) {
                            Text("Save Profile", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                        }
                    }
                }
            }

            // Preferences & Security Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Dark theme", style = MaterialTheme.typography.titleMedium)
                                Text("Cashy signature dark surfaces", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = darkTheme, onCheckedChange = onToggleTheme)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("4-Digit PIN Lock", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (securityPrefs.pinEnabled) "Enabled on launch" else "Disabled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(onClick = {
                                if (securityPrefs.pinEnabled) onSetPin(null) else showPinDialog = true
                            }) {
                                Text(if (securityPrefs.pinEnabled) "Disable" else "Set PIN")
                            }
                        }
                    }
                }
            }

            // Export, Import, Reset
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.border.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Data management", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { exportCsvLauncher.launch("cashy_transactions.csv") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                            OutlinedButton(
                                onClick = { exportJsonLauncher.launch("cashy_backup.json") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export JSON")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import JSON")
                            }
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reset Demo")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CashyErrorRed.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CashyErrorRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = CashyErrorRed, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                }
            }
        }
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-digit PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPin = it },
                    label = { Text("4-digit PIN") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newPin.length == 4) {
                        onSetPin(newPin)
                        showPinDialog = false
                    }
                }) { Text("Enable") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset to demo data?") },
            text = { Text("This clears your current goals, transactions, and budgets and restores the starter Cashy demo set.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showResetConfirm = false
                        onResetDemoData()
                    }
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }
}
