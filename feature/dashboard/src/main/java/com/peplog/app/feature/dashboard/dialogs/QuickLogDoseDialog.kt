package com.peplog.app.feature.dashboard.dialogs

import com.peplog.app.core.common.toUserDecimalOrNull

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.peplog.app.core.model.DoseUnit
import com.peplog.app.core.ui.components.PepLogButton
import com.peplog.app.core.ui.components.PepLogButtonVariant
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.components.PepLogChip
import com.peplog.app.core.ui.components.PepLogTextField
import com.peplog.app.core.ui.theme.OutfitFontFamily
import com.peplog.app.core.ui.theme.PepLogTheme
import com.peplog.app.feature.dashboard.model.LoggableCompoundUiModel

/** Quick dose logging for compounds that belong to an active protocol. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickLogDoseDialog(
    availableCompounds: List<LoggableCompoundUiModel>,
    isSaving: Boolean,
    errorMessage: String?,
    lastRecordedSite: String? = null,
    onDismiss: () -> Unit,
    onConfirmLog: (compoundId: String, name: String, amount: Double, unit: DoseUnit, notes: String?, site: String?, actualTime: Long) -> Unit
) {
    val colors = PepLogTheme.colors
    var selectedCompoundId by remember(availableCompounds) {
        mutableStateOf(availableCompounds.firstOrNull()?.id.orEmpty())
    }
    val selectedCompound = availableCompounds.firstOrNull { it.id == selectedCompoundId }
    var doseAmountInput by remember(selectedCompoundId) {
        mutableStateOf(selectedCompound?.doseAmount?.toDisplayAmount() ?: "")
    }
    var selectedUnit by remember(selectedCompoundId) {
        mutableStateOf(selectedCompound?.doseUnit ?: DoseUnit.MCG)
    }
    var notesInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var siteInput by remember { mutableStateOf("") }
    var timeInput by remember {
        mutableStateOf(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT)))
    }

    val dosePresets = when (selectedUnit) {
        DoseUnit.MCG -> listOf("100", "250", "300", "500", "1000")
        DoseUnit.MG -> listOf("0.25", "0.5", "1.0", "2.5", "5.0")
        DoseUnit.IU -> listOf("2", "4", "6", "8", "10")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        PepLogCard(
            isGlassmorphic = true,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vaccines,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Quick Log Dose",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = colors.textPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                Text(
                    text = "Active protocol compound",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (availableCompounds.isEmpty()) {
                    Text(
                        text = "Enter a name to record your first dose.",
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableCompounds.forEach { compound ->
                            PepLogChip(
                                text = compound.name,
                                selected = selectedCompoundId == compound.id,
                                onClick = { selectedCompoundId = compound.id }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                if (availableCompounds.isEmpty()) {
                    PepLogTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = "Name",
                        placeholder = "Enter the name on your label"
                    )
                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
                }

                Text(
                    text = "Dose Amount & Unit",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PepLogTextField(
                        value = doseAmountInput,
                        onValueChange = { doseAmountInput = it },
                        label = "Amount",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DoseUnit.entries.forEach { unit ->
                            PepLogChip(
                                text = unit.name,
                                selected = selectedUnit == unit,
                                onClick = { selectedUnit = unit }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dosePresets.forEach { preset ->
                        PepLogChip(
                            text = "$preset ${selectedUnit.name.lowercase()}",
                            selected = doseAmountInput == preset,
                            onClick = { doseAmountInput = preset }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                PepLogTextField(
                    value = timeInput,
                    onValueChange = { timeInput = it },
                    label = "Date and time (YYYY-MM-DD HH:mm)",
                    placeholder = "2026-11-29 08:00"
                )
                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
                PepLogTextField(
                    value = siteInput,
                    onValueChange = { siteInput = it },
                    label = "Injection site (optional)",
                    placeholder = "Enter the site used"
                )
                lastRecordedSite?.takeIf { it.isNotBlank() }?.let { site ->
                    Text("Last recorded site: $site", color = colors.textSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
                PepLogTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = "Notes (optional)",
                    placeholder = "e.g. Lower abdomen right side"
                )

                errorMessage?.let {
                    Text(it, color = colors.accent)
                }
                Spacer(modifier = Modifier.height(PepLogTheme.spacing.large))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PepLogButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        variant = PepLogButtonVariant.Ghost,
                        modifier = Modifier.weight(1f)
                    )

                    val amount = doseAmountInput.toUserDecimalOrNull()
                    val actualTime = runCatching {
                        val localTime = java.time.LocalDateTime.parse(timeInput, java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT))
                        val zone = java.time.ZoneId.systemDefault()
                        require(zone.rules.getValidOffsets(localTime).size == 1)
                        localTime.atZone(zone).toInstant().toEpochMilli()
                    }.getOrNull()
                    if (actualTime == null || actualTime > System.currentTimeMillis()) {
                        Text("Enter a valid past date and time.", color = colors.accent)
                    }
                    val isValid = actualTime != null && actualTime <= System.currentTimeMillis() &&
                        (selectedCompound != null || nameInput.trim().length in 1..80) &&
                        amount != null && amount.isFinite() && amount > 0.0 && amount <= MAX_DOSE_AMOUNT

                    PepLogButton(
                        text = "Record Dose",
                        onClick = {
                            if (amount != null && actualTime != null) {
                                onConfirmLog(
                                    selectedCompound?.id.orEmpty(), nameInput.trim(), amount,
                                    selectedUnit, notesInput.takeIf { it.isNotBlank() },
                                    siteInput.trim().takeIf { it.isNotBlank() }, actualTime
                                )
                            }
                        },
                        enabled = isValid && !isSaving,
                        variant = PepLogButtonVariant.Primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private const val MAX_DOSE_AMOUNT = 1_000_000.0

private fun Double.toDisplayAmount(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
