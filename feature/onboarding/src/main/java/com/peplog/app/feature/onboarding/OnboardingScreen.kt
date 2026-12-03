package com.peplog.app.feature.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.peplog.app.core.ui.components.PepLogButton
import com.peplog.app.core.ui.components.PepLogButtonVariant
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.theme.PepLogTheme

/** A compact, scrollable introduction with a clearly labelled example and direct actions. */
@Composable
fun OnboardingScreen(
    onOnboardingCompleted: () -> Unit,
    onStartSetup: () -> Unit = {},
    onStartLog: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var action by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(uiState.isOnboardingCompleted, action) {
        if (uiState.isOnboardingCompleted) {
            when (action) {
                "log" -> onStartLog()
                "reminder" -> onStartSetup()
                else -> onOnboardingCompleted()
            }
        }
    }
    val colors = PepLogTheme.colors
    Scaffold(modifier = modifier.fillMaxSize(), containerColor = colors.background) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("PepLog", style = MaterialTheme.typography.titleLarge, color = colors.primary)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("A clear record of every injection.", style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                Text("Keep dates, sites and personal notes together. Your records stay on this device, ready when you need them.",
                    style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                PepLogCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Example record", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text("Sample entry", style = MaterialTheme.typography.titleMedium)
                        Text("Monday · 8:00 AM", style = MaterialTheme.typography.bodyMedium)
                        Text("Site · Left arm", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
                Column {
                    IntroRow(Icons.Outlined.Edit, "Record an injection", "Save the date, amount, site and notes.")
                    IntroRow(Icons.Default.Info, "Keep a schedule", "Set optional reminders for your own plan.")
                    IntroRow(Icons.AutoMirrored.Filled.List, "Review your history", "Find past records and export a copy.")
                }
                Text("Free · Offline · No account", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PepLogButton("Log an injection", onClick = {
                        if (action == null) { action = "log"; viewModel.completeOnboarding() }
                    }, enabled = action == null, modifier = Modifier.fillMaxWidth())
                    PepLogButton("Set up a reminder", onClick = {
                        if (action == null) { action = "reminder"; viewModel.completeOnboarding() }
                    }, enabled = action == null, variant = PepLogButtonVariant.Outlined, modifier = Modifier.fillMaxWidth())
                    PepLogButton("Continue to Today", onClick = {
                        if (action == null) { action = "today"; viewModel.completeOnboarding() }
                    }, enabled = action == null, variant = PepLogButtonVariant.Ghost, modifier = Modifier.fillMaxWidth())
                }
                Text("PepLog keeps personal records. Follow your clinician's instructions for your medication and schedule.",
                    style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun IntroRow(icon: ImageVector, title: String, description: String) {
    val colors = PepLogTheme.colors
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
    }
}
