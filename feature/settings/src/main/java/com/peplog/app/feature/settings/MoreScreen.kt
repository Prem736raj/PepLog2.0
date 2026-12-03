package com.peplog.app.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.theme.PepLogTheme
import com.peplog.app.feature.log.notification.DoseReminderHelper

@Composable
fun MoreScreen(
    onNavigateToHistory: () -> Unit,
    onNavigateToInjection: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToProgress: () -> Unit = {},
    onNavigateToBackupSettings: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToTermsOfService: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val sections = listOf(
        MoreSection(
            "Tools",
            listOf(
                MoreOption("Site rotation", "Body map and previous injection sites", Icons.Default.Vaccines, onNavigateToInjection),
                MoreOption("Inventory", "Vials, remaining volume, and expiry dates", Icons.Default.Inventory2, onNavigateToInventory),
            ),
        ),
        MoreSection(
            "Review",
            listOf(
                MoreOption("Dose history", "View recorded doses", Icons.Default.Description, onNavigateToHistory),
                MoreOption("Progress & biomarkers", "Photos, measurements, and lab records", Icons.Default.InsertChart, onNavigateToProgress),
            ),
        ),
        MoreSection(
            "Privacy & data",
            listOf(
                MoreOption("Export your data", "Create local CSV or JSON copies", Icons.Default.Description, onNavigateToBackupSettings),
            ),
        ),
        MoreSection(
            "About",
            listOf(
                MoreOption("Privacy policy", "Local storage, permissions, and sharing", Icons.Default.PrivacyTip, onNavigateToPrivacyPolicy),
                MoreOption("Terms of service", "Usage terms and medical disclaimer", Icons.Default.Gavel, onNavigateToTermsOfService),
            ),
        ),
    )
    val colors = PepLogTheme.colors
    val appLockViewModel: AppLockViewModel = hiltViewModel()
    val isAppLockEnabled by appLockViewModel.isAppLockEnabled.collectAsState()
    val appLockError by appLockViewModel.actionError.collectAsState()
    com.peplog.app.core.ui.components.ActionErrorDialog(appLockError, appLockViewModel::clearActionError)
    val context = LocalContext.current
    val isDeviceSecure = context
        .getSystemService(android.app.KeyguardManager::class.java)
        ?.isDeviceSecure == true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            Text(
                text = "More",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
        }

        item(key = "reminder_check") { ReminderCheckCard() }

        sections.forEach { section ->
            item(key = "header_${section.title}") {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            items(items = section.options, key = { it.title }) { option ->
                MoreOptionRow(option)
            }
            if (section.title == "Privacy & data") {
                item(key = "app_lock") {
                    AppLockRow(
                        enabled = isAppLockEnabled,
                        deviceSecure = isDeviceSecure,
                        onEnabledChange = appLockViewModel::setAppLockEnabled,
                        onOpenSecuritySettings = {
                            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                        },
                    )
                }
            }
            item(key = "space_${section.title}") { Spacer(Modifier.height(6.dp)) }
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun ReminderCheckCard() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = PepLogTheme.colors
    var availability by remember(context) { mutableStateOf(DoseReminderHelper.availability(context)) }
    var feedback by remember { mutableStateOf<String?>(null) }
    DisposableEffect(context, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                availability = DoseReminderHelper.availability(context)
                feedback = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    PepLogCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Reminder check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                when (availability) {
                    DoseReminderHelper.Availability.AVAILABLE -> "Notifications are allowed for dose reminders."
                    DoseReminderHelper.Availability.APP_BLOCKED -> "PepLog notifications are turned off in Android settings."
                    DoseReminderHelper.Availability.CHANNEL_BLOCKED -> "The dose reminders channel is turned off in Android settings."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Text("Reminders can arrive late when your phone delays background work.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            feedback?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary) }
            androidx.compose.foundation.layout.FlowRow {
                TextButton(onClick = {
                    availability = DoseReminderHelper.availability(context)
                    feedback = if (DoseReminderHelper.postTest(context)) {
                        "Test sent. Check your notifications."
                    } else "Could not send the test. Check notification settings."
                }) { Text("Send test") }
                TextButton(onClick = {
                    val intent = if (availability == DoseReminderHelper.Availability.APP_BLOCKED) {
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    } else DoseReminderHelper.channelSettingsIntent(context)
                    try {
                        context.startActivity(intent)
                    } catch (_: android.content.ActivityNotFoundException) {
                        feedback = "Open PepLog notifications in your phone settings."
                    } catch (_: SecurityException) {
                        feedback = "Open PepLog notifications in your phone settings."
                    }
                }) { Text("Notification settings") }
            }
        }
    }
}

@Composable
private fun AppLockRow(
    enabled: Boolean,
    deviceSecure: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onOpenSecuritySettings: () -> Unit,
) {
    val colors = PepLogTheme.colors
    PepLogCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.primary.copy(alpha = 0.11f), MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("App lock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (deviceSecure) {
                        "Require your phone's screen lock to open PepLog."
                    } else {
                        "Set a phone screen lock first to protect PepLog."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                if (!deviceSecure) {
                    TextButton(
                        onClick = onOpenSecuritySettings,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("Open security settings")
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = enabled,
                enabled = deviceSecure || enabled,
                onCheckedChange = { requested ->
                    if (!requested || deviceSecure) onEnabledChange(requested)
                },
            )
        }
    }
}

@Composable
private fun MoreOptionRow(option: MoreOption) {
    val colors = PepLogTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp)
                .clickable(onClick = option.onClick).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(option.icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(option.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(option.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private data class MoreSection(val title: String, val options: List<MoreOption>)

private data class MoreOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)
