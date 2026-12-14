package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CharacterSheet
import com.example.data.GrimoirePresets
import com.example.ui.theme.GrimoireThemeTokens

@Composable
fun ExhaustionCard(
    exhaustionLevel: Int,
    onSetExhaustionLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GrimoireThemeTokens.colors
    val maxLevel = CharacterSheet.MAX_EXHAUSTION
    val safeLevel = exhaustionLevel.coerceIn(0, maxLevel)
    val isCritical = safeLevel >= 5
    val accentColor by animateColorAsState(
        targetValue = when {
            safeLevel == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
            isCritical -> tokens.hpCritical
            else -> tokens.exhaustionColor
        },
        label = "exhaustion_accent",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            safeLevel == 0 -> MaterialTheme.colorScheme.surface
            isCritical -> tokens.debuffContainer.copy(alpha = 0.65f)
            else -> tokens.exhaustionContainer.copy(alpha = 0.72f)
        },
        label = "exhaustion_container",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            safeLevel == 0 -> tokens.cardBorder
            isCritical -> tokens.hpCritical
            else -> tokens.exhaustionColor
        },
        label = "exhaustion_border",
    )

    val subtitle = when (safeLevel) {
        0 -> stringResource(R.string.vitals_exhaustion_rested)
        maxLevel -> "Fatal Exhaustion — Character perishes"
        else -> "Cumulative penalties active ($safeLevel)"
    }

    ParchmentCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("exhaustion_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = if (isCritical) Icons.Filled.WarningAmber else Icons.Filled.HourglassBottom,
                    contentDescription = null,
                    tint = if (safeLevel > 0) accentColor else tokens.goldBorder,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.vitals_exhaustion_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (safeLevel > 0) accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (safeLevel > 0) accentColor else tokens.cardBorder,
                ),
            ) {
                Text(
                    text = "Lvl $safeLevel / $maxLevel",
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor,
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("exhaustion_level_text"),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Six tactile Roman numeral exhaustion tiers (I - VI)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (tier in 1..maxLevel) {
                val active = tier <= safeLevel
                val tierColor = if (tier >= 5) tokens.hpCritical else tokens.exhaustionColor
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) tierColor else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (tier == safeLevel) 1.8.dp else 1.dp,
                        color = if (active) tierColor else tokens.cardBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val next = if (tier == safeLevel) tier - 1 else tier
                            onSetExhaustionLevel(next)
                        }
                        .testTag("exhaustion_pip_$tier"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = GrimoirePresets.romanNumerals[tier - 1],
                            style = MaterialTheme.typography.titleSmall,
                            color = if (active) tokens.onGoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { onSetExhaustionLevel((safeLevel - 1).coerceAtLeast(0)) },
                enabled = safeLevel > 0,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("exhaustion_decrease_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = stringResource(R.string.cd_decrease),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ease (-1)", style = MaterialTheme.typography.labelLarge)
            }

            FilledTonalButton(
                onClick = { onSetExhaustionLevel((safeLevel + 1).coerceAtMost(maxLevel)) },
                enabled = safeLevel < maxLevel,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = tokens.exhaustionColor.copy(alpha = 0.2f),
                    contentColor = tokens.exhaustionColor,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("exhaustion_increase_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_increase),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add (+1)", style = MaterialTheme.typography.labelLarge)
            }
        }

        AnimatedVisibility(
            visible = safeLevel > 0,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GrimoirePresets.exhaustionPenalties.take(safeLevel).forEachIndexed { idx, penalty ->
                    val tier = idx + 1
                    val isFatal = tier == maxLevel
                    val pillColor = if (tier >= 5) tokens.hpCritical else tokens.exhaustionColor
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = pillColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, pillColor.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = GrimoirePresets.romanNumerals[idx],
                                style = MaterialTheme.typography.labelSmall,
                                color = pillColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = penalty,
                            style = if (isFatal) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                            color = if (isFatal) tokens.hpCritical else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "A Long Rest eases Exhaustion by 1 level.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
