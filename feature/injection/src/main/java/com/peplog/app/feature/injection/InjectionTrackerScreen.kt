package com.peplog.app.feature.injection

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.peplog.app.core.model.HealingStatus
import com.peplog.app.core.ui.components.PepLogButton
import com.peplog.app.core.ui.components.PepLogButtonVariant
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.components.PepLogTag
import com.peplog.app.core.ui.theme.OutfitFontFamily
import com.peplog.app.core.ui.theme.PepLogTheme
import com.peplog.app.feature.injection.bodymap.BodyMapBackCanvas
import com.peplog.app.feature.injection.bodymap.BodyMapFrontCanvas
import com.peplog.app.feature.injection.model.ReadinessLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InjectionTrackerScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InjectionTrackerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isShowingFront by viewModel.isShowingFront.collectAsState()
    val selectedSite by viewModel.selectedSite.collectAsState()
    val showLogDialog by viewModel.showLogDialog.collectAsState()
    val actionError by viewModel.actionError.collectAsState()
    com.peplog.app.core.ui.components.ActionErrorDialog(actionError, viewModel::clearActionError)

    // Log dialog
    if (showLogDialog) {
        selectedSite?.let { site ->
            InjectionLogDialog(
                selectedSite = site,
                onDismiss = { viewModel.hideLogDialog() },
                onConfirm = { painLevel, healingStatus, notes ->
                    viewModel.logInjectionSite(painLevel, healingStatus, notes)
                }
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Injection Site Tracker",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PepLogTheme.colors.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PepLogTheme.colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PepLogTheme.colors.background
                )
            )
        },
        floatingActionButton = {
            if (selectedSite != null) {
                FloatingActionButton(
                    onClick = { viewModel.showLogDialog() },
                    containerColor = PepLogTheme.colors.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Log Injection")
                }
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is InjectionTrackerUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PepLogTheme.colors.background)
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PepLogTheme.colors.primary)
                }
            }
            is InjectionTrackerUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PepLogTheme.colors.background)
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Stats Bar
                    StatsBar(
                        totalInjections = state.totalInjections,
                        recentInjections = state.recentInjections
                    )

                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))

                    // View Toggle (Front / Back)
                    ViewToggle(
                        isShowingFront = isShowingFront,
                        onToggle = { viewModel.toggleBodyView() }
                    )

                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))

                    // Body Map Canvas
                    PepLogCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PepLogTheme.spacing.medium),
                        isGlassmorphic = true
                    ) {
                        Column {
                            Text(
                                text = if (isShowingFront) "FRONT VIEW" else "BACK VIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = PepLogTheme.colors.textSecondary,
                                letterSpacing = 2.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            AnimatedContent(
                                targetState = isShowingFront,
                                transitionSpec = {
                                    fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                                },
                                label = "bodyMapTransition"
                            ) { showFront ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.55f) // ~human body proportions
                                ) {
                                    if (showFront) {
                                        BodyMapFrontCanvas(
                                            siteStatuses = state.siteStatuses,
                                            selectedSite = selectedSite,
                                            onSiteClick = { viewModel.selectSite(it) },
                                            isDark = PepLogTheme.colors.isDark
                                        )
                                    } else {
                                        BodyMapBackCanvas(
                                            siteStatuses = state.siteStatuses,
                                            selectedSite = selectedSite,
                                            onSiteClick = { viewModel.selectSite(it) },
                                            isDark = PepLogTheme.colors.isDark
                                        )
                                    }
                                }
                            }

                            // Legend
                            MapLegend()
                            Text(
                                text = "Time since your last record only. Follow your clinician's site instructions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PepLogTheme.colors.textSecondary,
                                modifier = Modifier.padding(horizontal = PepLogTheme.spacing.medium)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                    // Selected Site Detail Panel
                    AnimatedVisibility(
                        visible = state.selectedDetail != null,
                        enter = expandVertically(tween(300)) + fadeIn(),
                        exit = shrinkVertically(tween(300)) + fadeOut()
                    ) {
                        state.selectedDetail?.let { detail ->
                            SelectedSitePanel(detail = detail)
                        }
                    }



                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.huge))
                }
            }
        }
    }
}

@Composable
private fun StatsBar(totalInjections: Int, recentInjections: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PepLogTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(PepLogTheme.spacing.medium)
    ) {
        StatChip(
            label = "Total",
            value = totalInjections.toString(),
            icon = Icons.Default.LocationOn,
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "This Week",
            value = recentInjections.toString(),
            icon = Icons.Default.Schedule,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    PepLogCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PepLogTheme.colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PepLogTheme.colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(PepLogTheme.spacing.small))
            Column {
                Text(
                    text = value,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = PepLogTheme.colors.textPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = PepLogTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ViewToggle(isShowingFront: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PepLogTheme.spacing.medium),
        horizontalArrangement = Arrangement.Center
    ) {
        PepLogButton(
            text = if (isShowingFront) "Show Back View" else "Show Front View",
            onClick = onToggle,
            variant = PepLogButtonVariant.Outlined,
            icon = {
                Icon(
                    Icons.Default.FlipCameraAndroid,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
    }
}

@Composable
private fun MapLegend() {
    val colors = PepLogTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = PepLogTheme.spacing.small),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem(color = colors.accent, label = "0-2 days")
        LegendItem(color = colors.warning, label = "3-7 days")
        LegendItem(color = colors.success, label = "8+ days")
        LegendItem(color = colors.textSecondary, label = "No recorded use")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PepLogTheme.colors.textSecondary,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun SelectedSitePanel(detail: SelectedSiteDetail) {
    val status = detail.status
    val readiness = status?.readinessLevel ?: ReadinessLevel.UNUSED

    PepLogCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PepLogTheme.spacing.medium),
        isGlassmorphic = false
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detail.area.displayName,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PepLogTheme.colors.textPrimary
                    )
                    Text(
                        text = "${detail.area.category} site",
                        style = MaterialTheme.typography.bodySmall,
                        color = PepLogTheme.colors.textSecondary
                    )
                }
                ReadinessTag(readiness)
            }

            Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

            // Site stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("Used", detail.totalUsageCount.toString())
                MiniStat("Days Rest", status?.daysSinceLastUse?.toString() ?: "–")
                MiniStat("Status", status?.healingStatus?.name?.lowercase()
                    ?.replaceFirstChar { it.uppercase() } ?: "OK")
            }

            // Recent history
            if (detail.recentLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
                Text(
                    text = "Recent History",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = PepLogTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))
                val dateFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                detail.recentLogs.take(5).forEach { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dateFormat.format(Date(log.timestamp)),
                            style = MaterialTheme.typography.bodySmall,
                            color = PepLogTheme.colors.textSecondary
                        )
                        Row {
                            val pain = log.painLevel
                            if (pain != null) {
                                Text(
                                    text = "Pain: $pain/5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        pain <= 2 -> PepLogTheme.colors.success
                                        pain <= 3 -> PepLogTheme.colors.secondary
                                        else -> PepLogTheme.colors.accent
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            if (log.healingStatus != HealingStatus.OK) {
                                PepLogTag(
                                    text = log.healingStatus.name.lowercase()
                                        .replaceFirstChar { it.uppercase() },
                                    color = PepLogTheme.colors.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = PepLogTheme.colors.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PepLogTheme.colors.textSecondary,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ReadinessTag(readiness: ReadinessLevel) {
    val (color, text) = when (readiness) {
        ReadinessLevel.RECENT -> PepLogTheme.colors.accent to "0-2 days"
        ReadinessLevel.HEALING -> PepLogTheme.colors.secondary to "3-7 days"
        ReadinessLevel.READY -> PepLogTheme.colors.success to "8+ days"
        ReadinessLevel.UNUSED -> PepLogTheme.colors.textSecondary to "No recorded use"
    }
    PepLogTag(text = text, color = color)
}

