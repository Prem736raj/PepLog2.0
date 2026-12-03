package com.peplog.app.feature.inventory.dialogs

import com.peplog.app.core.common.toUserDecimalOrNull

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.peplog.app.core.ui.components.PepLogButton
import com.peplog.app.core.ui.components.PepLogButtonVariant
import com.peplog.app.core.ui.components.PepLogCard
import com.peplog.app.core.ui.components.PepLogChip
import com.peplog.app.core.ui.components.PepLogTextField
import com.peplog.app.core.ui.theme.OutfitFontFamily
import com.peplog.app.core.ui.theme.PepLogTheme
import com.peplog.app.feature.inventory.model.VialUiModel
import java.util.Locale

/**
 * Records a user-entered dilution volume for inventory bookkeeping.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReconstitutionDialog(
    vial: VialUiModel,
    onDismiss: () -> Unit,
    onConfirmReconstitution: (bacWaterMl: Double, reconstitutionDate: Long) -> Unit
) {
    val colors = PepLogTheme.colors
    var bacWaterInput by remember { mutableStateOf("") }
    val bacWaterPresets = listOf("1.0", "2.0", "2.5", "3.0", "5.0")

    val strengthMg = vial.item.vialStrengthMg
    val bacWaterMl = bacWaterInput.toUserDecimalOrNull() ?: 0.0

    // Calculations
    val concentrationMgMl = if (bacWaterMl.isFinite() && bacWaterMl > 0 && strengthMg.isFinite()) {
        strengthMg / bacWaterMl
    } else 0.0

    val now = System.currentTimeMillis()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        PepLogCard(
            isGlassmorphic = true,
            modifier = Modifier
                .fillMaxWidth(0.94f)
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(PepLogTheme.spacing.small))
                        Column {
                            Text(
                                text = "Record vial dilution",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${vial.peptideName} (${strengthMg.toInt()} mg)",
                                fontSize = 13.sp,
                                color = colors.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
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

                // Bac Water Input
                Text(
                    text = "Bacteriostatic Water Added (mL) *",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                PepLogTextField(
                    value = bacWaterInput,
                    onValueChange = { bacWaterInput = it },
                    label = "Bac Water Volume (mL)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                // Quick Presets
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    bacWaterPresets.forEach { preset ->
                        PepLogChip(
                            text = "$preset mL",
                            selected = bacWaterInput == preset,
                            onClick = { bacWaterInput = preset }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(PepLogTheme.spacing.medium))

                // Action Buttons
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
                        text = "Save record",
                        onClick = {
                            if (bacWaterMl > 0) {
                                onConfirmReconstitution(bacWaterMl, now)
                            }
                        },
                        enabled = bacWaterMl.isFinite() && bacWaterMl > 0 && concentrationMgMl.isFinite(),
                        variant = PepLogButtonVariant.Primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
