package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GrimoireThemeTokens

@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = GrimoireThemeTokens.colors.cardBorder,
    ornateCorners: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val accent = GrimoireThemeTokens.colors.goldBorder
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (ornateCorners) {
                        Modifier.drawBehind {
                            val inset = 7.dp.toPx()
                            val arm = 10.dp.toPx()
                            val stroke = 1.25.dp.toPx()
                            val cornerColor = accent.copy(alpha = 0.45f)
                            // Top-left corner flourish
                            drawLine(cornerColor, Offset(inset, inset), Offset(inset + arm, inset), stroke)
                            drawLine(cornerColor, Offset(inset, inset), Offset(inset, inset + arm), stroke)
                            // Top-right corner flourish
                            drawLine(cornerColor, Offset(size.width - inset, inset), Offset(size.width - inset - arm, inset), stroke)
                            drawLine(cornerColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke)
                            // Bottom-left corner flourish
                            drawLine(cornerColor, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke)
                            drawLine(cornerColor, Offset(inset, size.height - inset), Offset(inset, size.height - inset - arm), stroke)
                            // Bottom-right corner flourish
                            drawLine(cornerColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - arm, size.height - inset), stroke)
                            drawLine(cornerColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), stroke)
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(18.dp),
            content = content,
        )
    }
}

@Composable
fun MedievalDivider(
    modifier: Modifier = Modifier,
    color: Color = GrimoireThemeTokens.colors.goldBorder.copy(alpha = 0.6f),
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondRadius = 4.dp.toPx()
        val gap = 10.dp.toPx()

        drawLine(
            color = color,
            start = Offset(0f, midY),
            end = Offset((midX - gap).coerceAtLeast(0f), midY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = color,
            start = Offset((midX + gap).coerceAtMost(size.width), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx(),
        )

        val diamond = Path().apply {
            moveTo(midX, midY - diamondRadius)
            lineTo(midX + diamondRadius, midY)
            lineTo(midX, midY + diamondRadius)
            lineTo(midX - diamondRadius, midY)
            close()
        }
        drawPath(path = diamond, color = color)
    }
}

@Composable
fun MedievalSectionHeader(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GrimoireThemeTokens.colors.goldBorder,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun ShortRestDialog(
    shortRestPowerCount: Int,
    hasPactSlots: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (healAmount: Int) -> Unit,
) {
    var healAmount by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.LocalCafe,
                contentDescription = null,
                tint = GrimoireThemeTokens.colors.shortRestBadge,
            )
        },
        title = {
            Text(
                text = "Take a Short Rest",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = buildString {
                        append("Restores $shortRestPowerCount short-rest special power(s)")
                        if (hasPactSlots) append(" and all Pact Magic spell slots")
                        append(".")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AmountWheelSpinner(
                    value = healAmount,
                    onValueChange = { healAmount = it },
                    minValue = 0,
                    maxValue = 999,
                    label = "Hit Dice Healing (optional)",
                    quickStepDeltas = listOf(-5, 5, 10),
                    testTagPrefix = "short_rest_heal",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(healAmount) },
                modifier = Modifier.testTag("confirm_short_rest_button"),
            ) {
                Text("Complete Rest")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun LongRestDialog(
    characterName: String,
    exhaustionLevel: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = null,
                tint = GrimoireThemeTokens.colors.longRestBadge,
            )
        },
        title = {
            Text(
                text = "Take a Long Rest",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = buildString {
                    append("Restores $characterName to full Hit Points, clears Temporary HP, Death Saves, and Concentration, and replenishes all spell slots and special powers.")
                    if (exhaustionLevel > 0) {
                        append("\n\nAlso reduces Exhaustion from Level $exhaustionLevel to Level ${exhaustionLevel - 1}.")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("confirm_long_rest_button"),
            ) {
                Text("Rest Until Dawn")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
