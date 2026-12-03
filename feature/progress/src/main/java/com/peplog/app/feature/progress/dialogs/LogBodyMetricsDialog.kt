package com.peplog.app.feature.progress.dialogs

import com.peplog.app.core.common.toUserDecimalOrNull
import com.peplog.app.core.common.kilogramsFromWeight
import com.peplog.app.core.common.weightFromKilograms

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
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.peplog.app.core.model.Protocol
import com.peplog.app.core.ui.components.PepLogButton
import com.peplog.app.core.ui.components.PepLogButtonVariant
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.components.PepLogChip
import com.peplog.app.core.ui.components.PepLogTextField
import com.peplog.app.core.ui.theme.OutfitFontFamily
import com.peplog.app.core.ui.theme.PepLogTheme


/**
 * Dialog for entering body weight and body composition metrics.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogBodyMetricsDialog(
    protocols: List<Protocol>,
    onDismiss: () -> Unit,
    onConfirm: (weightKg: Double, bodyFat: Double?, muscleMass: Double?, waistCm: Double?, protocolId: String?, notes: String?) -> Unit
) {
    val colors = PepLogTheme.colors

    var weightInput by remember { mutableStateOf("") }
    var weightInPounds by remember { mutableStateOf(false) }
    var bodyFatInput by remember { mutableStateOf("") }
    var muscleMassInput by remember { mutableStateOf("") }
    var waistInput by remember { mutableStateOf("") }
    var selectedProtocolId by remember { mutableStateOf<String?>(protocols.firstOrNull()?.id) }
    var notesInput by remember { mutableStateOf("") }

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
                // Header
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
                                imageVector = Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Log Body Metrics",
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

                // Store kilograms consistently; only the input unit changes.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to "kg", true to "lb").forEach { (pounds, label) ->
                        PepLogChip(text = label, selected = weightInPounds == pounds, onClick = {
                            if (pounds != weightInPounds) {
                                val entered = weightInput.toUserDecimalOrNull()
                                if (entered != null) {
                                    val converted = weightFromKilograms(kilogramsFromWeight(entered, weightInPounds), pounds)
                                    weightInput = String.format(java.util.Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.')
                                }
                                weightInPounds = pounds
                            }
                        })
                    }
                }
                PepLogTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = "Body Weight (${if (weightInPounds) "lb" else "kg"}) *",
                    placeholder = "e.g. 82.5",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                if (weightInPounds) Text("Saved and displayed in kilograms.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))

                // Body Composition Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PepLogTextField(
                        value = bodyFatInput,
                        onValueChange = { bodyFatInput = it },
                        label = "Body Fat %",
                        placeholder = "e.g. 14.5",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )

                    PepLogTextField(
                        value = muscleMassInput,
                        onValueChange = { muscleMassInput = it },
                        label = "Muscle Mass (kg)",
                        placeholder = "e.g. 41.2",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.small))

                // Waist Circumference
                PepLogTextField(
                    value = waistInput,
                    onValueChange = { waistInput = it },
                    label = "Waist Circumference (cm)",
                    placeholder = "e.g. 84.0",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                // Associated Protocol
                if (protocols.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))
                    Text(
                        text = "Associated protocol",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PepLogChip(
                            text = "None (General)",
                            selected = selectedProtocolId == null,
                            onClick = { selectedProtocolId = null }
                        )
                        protocols.forEach { proto ->
                            PepLogChip(
                                text = proto.name,
                                selected = selectedProtocolId == proto.id,
                                onClick = { selectedProtocolId = proto.id }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                // Notes
                PepLogTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = "Notes (Optional)",
                    placeholder = "e.g. Morning fasted, post-cardio"
                )

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.large))

                // Action Buttons
                val weightNum = weightInput.toUserDecimalOrNull()
                val bodyFatNum = bodyFatInput.toUserDecimalOrNull()
                val muscleMassNum = muscleMassInput.toUserDecimalOrNull()
                val waistNum = waistInput.toUserDecimalOrNull()
                val optionalValid = (bodyFatInput.isBlank() || bodyFatNum != null && bodyFatNum > 0 && bodyFatNum <= 100) &&
                    (muscleMassInput.isBlank() || muscleMassNum != null && muscleMassNum > 0) &&
                    (waistInput.isBlank() || waistNum != null && waistNum > 0)
                val isValid = weightNum != null && weightNum > 0 && optionalValid

                if (!optionalValid) {
                    Text("Check the optional measurements; use a single decimal separator and a positive value.", color = MaterialTheme.colorScheme.error)
                }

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

                    PepLogButton(
                        text = "Save Metrics",
                        onClick = {
                            if (weightNum != null) {
                                onConfirm(
                                    kilogramsFromWeight(weightNum, weightInPounds),
                                    bodyFatNum,
                                    muscleMassNum,
                                    waistNum,
                                    selectedProtocolId,
                                    notesInput.takeIf { it.isNotBlank() }
                                )
                            }
                        },
                        enabled = isValid,
                        variant = PepLogButtonVariant.Primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
