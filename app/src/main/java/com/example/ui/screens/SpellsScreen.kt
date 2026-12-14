package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CharacterSheet
import com.example.data.GrimoirePresets
import com.example.ui.components.MedievalDivider
import com.example.ui.components.MedievalSectionHeader
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.GrimoireThemeTokens

@Composable
fun SpellsScreen(
    character: CharacterSheet,
    onToggleStandardOrb: (levelIndex: Int, orbIndex: Int) -> Unit,
    onAdjustStandardSlot: (levelIndex: Int, deltaRemaining: Int) -> Unit,
    onTogglePactOrb: (orbIndex: Int) -> Unit,
    onSetConcentration: (String) -> Unit,
    onConfigureSlots: (maxSlots: List<Int>, pactLevel: Int, pactMax: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxSlots = character.normalizedMaxSlots()
    val usedSlots = character.normalizedUsedSlots()
    val configuredLevels = maxSlots.indices.filter { maxSlots[it] > 0 }

    var showConfigDialog by remember { mutableStateOf(false) }
    var showConcentrationDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "concentration") {
            ConcentrationCard(
                concentrationSpell = character.concentrationSpell,
                onEdit = { showConcentrationDialog = true },
                onClear = { onSetConcentration("") },
            )
        }

        item(key = "header") {
            MedievalSectionHeader(
                title = stringResource(R.string.spells_title),
                icon = Icons.Filled.AutoAwesome,
                trailing = {
                    OutlinedButton(
                        onClick = { showConfigDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("configure_slots_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.spells_configure),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
            )
        }

        if (character.pactSlotsMax > 0) {
            item(key = "pact_magic") {
                PactMagicCard(
                    pactLevel = character.pactSlotLevel.coerceAtLeast(1),
                    pactMax = character.pactSlotsMax,
                    pactRemaining = character.remainingPactSlots(),
                    onToggleOrb = onTogglePactOrb,
                )
            }
        }

        if (configuredLevels.isEmpty() && character.pactSlotsMax == 0) {
            item(key = "empty_spells") {
                ParchmentCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = GrimoireThemeTokens.colors.goldBorder,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = stringResource(R.string.spells_no_slots_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.spells_no_slots_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { showConfigDialog = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_configure_slots_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.spells_configure))
                        }
                    }
                }
            }
        } else {
            items(
                count = configuredLevels.size,
                key = { idx -> "spell_tier_${configuredLevels[idx]}" },
            ) { idx ->
                val levelIndex = configuredLevels[idx]
                val tierMax = maxSlots[levelIndex]
                val tierRemaining = (tierMax - usedSlots[levelIndex]).coerceAtLeast(0)
                SpellTierCard(
                    levelIndex = levelIndex,
                    maxSlots = tierMax,
                    remainingSlots = tierRemaining,
                    onToggleOrb = { orbIdx -> onToggleStandardOrb(levelIndex, orbIdx) },
                    onSpend = { onAdjustStandardSlot(levelIndex, -1) },
                    onRestore = { onAdjustStandardSlot(levelIndex, +1) },
                )
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showConfigDialog) {
        ConfigureSpellSlotsDialog(
            initialMaxSlots = maxSlots,
            initialPactLevel = character.pactSlotLevel,
            initialPactMax = character.pactSlotsMax,
            onDismiss = { showConfigDialog = false },
            onSave = { newMax, newPactLevel, newPactMax ->
                onConfigureSlots(newMax, newPactLevel, newPactMax)
                showConfigDialog = false
            },
        )
    }

    if (showConcentrationDialog) {
        ConcentrationDialog(
            initialSpell = character.concentrationSpell,
            onDismiss = { showConcentrationDialog = false },
            onSave = { spell ->
                onSetConcentration(spell)
                showConcentrationDialog = false
            },
        )
    }
}

@Composable
private fun ConcentrationCard(
    concentrationSpell: String,
    onEdit: () -> Unit,
    onClear: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val isActive = concentrationSpell.isNotBlank()

    ParchmentCard(
        ornateCorners = false,
        containerColor = if (isActive) {
            tokens.arcaneRuneActive.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        borderColor = if (isActive) tokens.arcaneRuneActive else tokens.cardBorder,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onEdit)
            .testTag("concentration_card"),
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
                Surface(
                    shape = CircleShape,
                    color = if (isActive) tokens.arcaneRuneActive else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = if (isActive) tokens.onArcaneAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.spells_concentration).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) tokens.arcaneRuneActive else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (isActive) concentrationSpell else "None — Tap to hold a spell",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            if (isActive) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("clear_concentration_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Drop concentration",
                        tint = tokens.arcaneRuneActive,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PactMagicCard(
    pactLevel: Int,
    pactMax: Int,
    pactRemaining: Int,
    onToggleOrb: (Int) -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val roman = GrimoirePresets.romanNumerals.getOrElse(pactLevel - 1) { "$pactLevel" }

    ParchmentCard(
        containerColor = tokens.pactAmethystContainer.copy(alpha = 0.5f),
        borderColor = tokens.pactAmethyst,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "${stringResource(R.string.spells_pact_magic)} • Tier $roman",
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.pactAmethyst,
                )
                Text(
                    text = "Recharges on Short Rest",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tokens.pactAmethyst.copy(alpha = 0.16f),
            ) {
                Text(
                    text = "$pactRemaining / $pactMax",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.pactAmethyst,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(pactMax) { orbIndex ->
                val isReady = orbIndex < pactRemaining
                ArcaneRuneOrb(
                    isReady = isReady,
                    activeColor = tokens.pactAmethyst,
                    glowColor = tokens.pactAmethyst.copy(alpha = 0.55f),
                    spentColor = tokens.arcaneRuneSpent,
                    onClick = { onToggleOrb(orbIndex) },
                    testTag = "pact_orb_$orbIndex",
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellTierCard(
    levelIndex: Int,
    maxSlots: Int,
    remainingSlots: Int,
    onToggleOrb: (Int) -> Unit,
    onSpend: () -> Unit,
    onRestore: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val roman = GrimoirePresets.romanNumerals[levelIndex]
    val ordinal = when (levelIndex + 1) {
        1 -> "1st Level"
        2 -> "2nd Level"
        3 -> "3rd Level"
        else -> "${levelIndex + 1}th Level"
    }

    ParchmentCard(ornateCorners = false) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (remainingSlots > 0) {
                        tokens.arcaneRuneActive.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(
                        1.dp,
                        if (remainingSlots > 0) tokens.arcaneRuneActive else tokens.cardBorder,
                    ),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = roman,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (remainingSlots > 0) {
                                tokens.arcaneRuneActive
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = ordinal,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$remainingSlots of $maxSlots remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(
                    onClick = onSpend,
                    enabled = remainingSlots > 0,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("spell_tier_${levelIndex}_spend"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.cd_decrease),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                FilledTonalIconButton(
                    onClick = onRestore,
                    enabled = remainingSlots < maxSlots,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("spell_tier_${levelIndex}_restore"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_increase),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(maxSlots) { orbIndex ->
                val isReady = orbIndex < remainingSlots
                ArcaneRuneOrb(
                    isReady = isReady,
                    activeColor = tokens.arcaneRuneActive,
                    glowColor = tokens.arcaneRuneGlow,
                    spentColor = tokens.arcaneRuneSpent,
                    onClick = { onToggleOrb(orbIndex) },
                    testTag = "spell_tier_${levelIndex}_orb_$orbIndex",
                )
            }
        }
    }
}

@Composable
private fun ArcaneRuneOrb(
    isReady: Boolean,
    activeColor: Color,
    glowColor: Color,
    spentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val fill by animateColorAsState(
        targetValue = if (isReady) activeColor else spentColor.copy(alpha = 0.35f),
        label = "orb_fill",
    )
    val border by animateColorAsState(
        targetValue = if (isReady) glowColor else spentColor,
        label = "orb_border",
    )
    val scale by animateFloatAsState(
        targetValue = if (isReady) 1.0f else 0.86f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "orb_scale",
    )
    val description = stringResource(
        if (isReady) R.string.cd_spell_slot_ready else R.string.cd_spell_slot_used
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(testTag),
    ) {
        Canvas(
            modifier = Modifier
                .size(34.dp)
                .scale(scale)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.42f
            val ry = size.height * 0.46f

            val diamond = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            if (isReady) {
                drawCircle(
                    color = glowColor.copy(alpha = 0.25f),
                    radius = size.minDimension * 0.5f,
                )
            }
            drawPath(path = diamond, color = fill)
            drawPath(path = diamond, color = border, style = Stroke(width = 2.dp.toPx()))
            if (isReady) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.6f),
                    radius = 3.dp.toPx(),
                )
            }
        }
    }
}

@Composable
private fun ConcentrationDialog(
    initialSpell: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var spellName by remember { mutableStateOf(initialSpell) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hold Concentration", style = MaterialTheme.typography.headlineSmall) },
        text = {
            OutlinedTextField(
                value = spellName,
                onValueChange = { spellName = it.take(80) },
                label = { Text("Spell Name") },
                placeholder = { Text("e.g., Bless, Haste, Hex, Spirit Guardians") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("concentration_spell_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(spellName.trim()) },
                modifier = Modifier.testTag("save_concentration_button"),
            ) {
                Text("Save")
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
private fun ConfigureSpellSlotsDialog(
    initialMaxSlots: List<Int>,
    initialPactLevel: Int,
    initialPactMax: Int,
    onDismiss: () -> Unit,
    onSave: (List<Int>, Int, Int) -> Unit,
) {
    val slotCounts = remember {
        mutableStateListOf<Int>().apply { addAll(initialMaxSlots) }
    }
    var pactLevel by remember { mutableIntStateOf(initialPactLevel.coerceIn(0, 9)) }
    var pactMax by remember { mutableIntStateOf(initialPactMax.coerceIn(0, 6)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Spell Slots", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Set maximum slots per spell level (0 hides the tier).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                for (i in 0 until 9) {
                    SlotStepperRow(
                        label = "Tier ${GrimoirePresets.romanNumerals[i]} (Level ${i + 1})",
                        value = slotCounts[i],
                        min = 0,
                        max = 10,
                        onValueChange = { slotCounts[i] = it },
                    )
                }
                MedievalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "PACT MAGIC (WARLOCK)",
                    style = MaterialTheme.typography.labelSmall,
                    color = GrimoireThemeTokens.colors.pactAmethyst,
                )
                SlotStepperRow(
                    label = "Pact Slots",
                    value = pactMax,
                    min = 0,
                    max = 6,
                    onValueChange = {
                        pactMax = it
                        if (it > 0 && pactLevel == 0) pactLevel = 1
                    },
                )
                if (pactMax > 0) {
                    SlotStepperRow(
                        label = "Pact Slot Level",
                        value = pactLevel.coerceAtLeast(1),
                        min = 1,
                        max = 9,
                        onValueChange = { pactLevel = it },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val effectivePactLevel = if (pactMax > 0) pactLevel.coerceIn(1, 9) else 0
                    onSave(slotCounts.toList(), effectivePactLevel, pactMax)
                },
                modifier = Modifier.testTag("save_slot_config_button"),
            ) {
                Text("Save Tiers")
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
private fun SlotStepperRow(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { if (value > min) onValueChange(value - 1) },
                enabled = value > min,
            ) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_decrease))
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center,
            )
            IconButton(
                onClick = { if (value < max) onValueChange(value + 1) },
                enabled = value < max,
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_increase))
            }
        }
    }
}
