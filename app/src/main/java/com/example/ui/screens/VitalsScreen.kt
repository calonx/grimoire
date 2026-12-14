package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveStatus
import com.example.data.CharacterSheet
import com.example.data.SpecialPower
import com.example.data.StatusCategory
import com.example.ui.components.AmountWheelSpinner
import com.example.ui.components.ExhaustionCard
import com.example.ui.components.MedievalDivider
import com.example.ui.components.MedievalSectionHeader
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.GrimoireThemeTokens

private enum class HpDialogMode(val title: String, val buttonLabel: String) {
    DAMAGE("Take Damage", "Apply Damage"),
    HEAL("Restore Hit Points", "Apply Healing"),
    TEMP_HP("Set Temporary HP", "Set Temp HP"),
}

@Composable
fun VitalsScreen(
    character: CharacterSheet,
    powers: List<SpecialPower>,
    statuses: List<ActiveStatus>,
    onApplyDamage: (Int) -> Unit,
    onApplyHealing: (Int) -> Unit,
    onSetTempHp: (Int) -> Unit,
    onUpdateDeathSaves: (successes: Int, failures: Int) -> Unit,
    onSetInspirationCount: (Int) -> Unit,
    onSetExhaustionLevel: (Int) -> Unit,
    onOpenShortRest: () -> Unit,
    onOpenLongRest: () -> Unit,
    onNavigateToSpells: () -> Unit,
    onNavigateToPowers: () -> Unit,
    onNavigateToStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var hpDialogMode by remember { mutableStateOf<HpDialogMode?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "hero_banner") {
            HeroBannerCard(
                character = character,
                onShortRest = onOpenShortRest,
                onLongRest = onOpenLongRest,
            )
        }

        item(key = "hp_card") {
            HitPointsCard(
                character = character,
                onApplyDamage = onApplyDamage,
                onApplyHealing = onApplyHealing,
                onOpenHpDialog = { hpDialogMode = it },
            )
        }

        item(key = "death_saves") {
            AnimatedVisibility(
                visible = character.currentHp == 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                DeathSavesCard(
                    successes = character.deathSaveSuccesses,
                    failures = character.deathSaveFailures,
                    onUpdateDeathSaves = onUpdateDeathSaves,
                    onStabilize = { onApplyHealing(1) },
                )
            }
        }

        item(key = "heroic_inspiration") {
            HeroicInspirationCard(
                inspirationCount = character.inspirationCount(),
                onSetCount = onSetInspirationCount,
            )
        }

        item(key = "exhaustion") {
            ExhaustionCard(
                exhaustionLevel = character.safeExhaustionLevel(),
                onSetExhaustionLevel = onSetExhaustionLevel,
            )
        }

        item(key = "combat_summary") {
            CombatGlanceRow(
                character = character,
                powers = powers,
                statuses = statuses,
                onNavigateToSpells = onNavigateToSpells,
                onNavigateToPowers = onNavigateToPowers,
                onNavigateToStatus = onNavigateToStatus,
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    hpDialogMode?.let { mode ->
        HpAdjustDialog(
            mode = mode,
            currentTempHp = character.tempHp,
            onDismiss = { hpDialogMode = null },
            onConfirm = { amount ->
                when (mode) {
                    HpDialogMode.DAMAGE -> onApplyDamage(amount)
                    HpDialogMode.HEAL -> onApplyHealing(amount)
                    HpDialogMode.TEMP_HP -> onSetTempHp(amount)
                }
                hpDialogMode = null
            },
        )
    }
}

@Composable
private fun HeroBannerCard(
    character: CharacterSheet,
    onShortRest: () -> Unit,
    onLongRest: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, tokens.goldBorder),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_medieval_banner_1797202642839),
                contentDescription = stringResource(R.string.cd_medieval_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(tokens.bannerScrimTop, tokens.bannerScrimBottom)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = character.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.bannerTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Level ${character.level} ${character.charClass}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.bannerTextGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    // Armor Class Shield Crest
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.bannerBadgeBg,
                        border = BorderStroke(1.2.dp, tokens.goldBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = stringResource(R.string.cd_armor_class),
                                tint = tokens.bannerTextGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${character.armorClass}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.bannerTextPrimary,
                                )
                                Text(
                                    text = "AC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.bannerTextMuted,
                                )
                            }
                        }
                    }
                }

                // Rest Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onShortRest,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, tokens.bannerTextMuted.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = tokens.bannerButtonScrim,
                            contentColor = tokens.bannerTextPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("short_rest_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalCafe,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_short_rest),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = onLongRest,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.bannerButtonGold,
                            contentColor = tokens.onGoldAccent,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("long_rest_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_long_rest),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HitPointsCard(
    character: CharacterSheet,
    onApplyDamage: (Int) -> Unit,
    onApplyHealing: (Int) -> Unit,
    onOpenHpDialog: (HpDialogMode) -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val ratio = (character.currentHp.toFloat() / character.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hp_ratio",
    )
    val barColor by animateColorAsState(
        targetValue = when {
            ratio <= 0.25f -> tokens.hpCritical
            ratio <= 0.50f -> tokens.hpBloodied
            else -> tokens.hpHealthy
        },
        label = "hp_color",
    )

    val statusLabel = when {
        character.currentHp == 0 -> "UNCONSCIOUS"
        ratio <= 0.5f -> "BLOODIED"
        else -> null
    }

    ParchmentCard {
        MedievalSectionHeader(
            title = stringResource(R.string.vitals_hp_title),
            icon = Icons.Filled.Favorite,
            trailing = {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tokens.tempHpContainer,
                    border = BorderStroke(1.dp, tokens.tempHpShield.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenHpDialog(HpDialogMode.TEMP_HP) }
                        .testTag("temp_hp_pill"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = tokens.tempHpShield,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (character.tempHp > 0) "+${character.tempHp} Temp" else "+ Temp HP",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.tempHpShield,
                        )
                    }
                }
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${character.currentHp}",
                    style = MaterialTheme.typography.displayLarge,
                    color = barColor,
                    modifier = Modifier.testTag("current_hp_text"),
                )
                Text(
                    text = " / ${character.maxHp}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }

            if (statusLabel != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = barColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, barColor.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { animatedRatio },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Damage & Heal Stepper Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(10, 5, 1).forEach { dmg ->
                QuickHpChip(
                    label = "-$dmg",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onApplyDamage(dmg) },
                    testTag = "hp_minus_$dmg",
                    modifier = Modifier.weight(1f),
                )
            }
            listOf(1, 5, 10).forEach { heal ->
                QuickHpChip(
                    label = "+$heal",
                    containerColor = tokens.hpHealthy.copy(alpha = 0.16f),
                    contentColor = tokens.hpHealthy,
                    onClick = { onApplyHealing(heal) },
                    testTag = "hp_plus_$heal",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = { onOpenHpDialog(HpDialogMode.DAMAGE) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("custom_damage_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.HeartBroken,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.vitals_damage))
            }

            FilledTonalButton(
                onClick = { onOpenHpDialog(HpDialogMode.HEAL) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = tokens.hpHealthy.copy(alpha = 0.18f),
                    contentColor = tokens.hpHealthy,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("custom_heal_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.vitals_heal))
            }
        }
    }
}

@Composable
private fun QuickHpChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun DeathSavesCard(
    successes: Int,
    failures: Int,
    onUpdateDeathSaves: (Int, Int) -> Unit,
    onStabilize: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    ParchmentCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        borderColor = tokens.hpCritical,
    ) {
        MedievalSectionHeader(
            title = stringResource(R.string.vitals_death_saves),
            icon = Icons.Filled.HeartBroken,
            trailing = {
                TextButton(
                    onClick = onStabilize,
                    modifier = Modifier.testTag("stabilize_button"),
                ) {
                    Text("Revive (1 HP)")
                }
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        DeathSavePipRow(
            label = stringResource(R.string.vitals_successes),
            count = successes,
            activeColor = tokens.hpHealthy,
            tagPrefix = "death_save_success",
            onTapIndex = { idx ->
                val next = if (idx + 1 == successes) idx else idx + 1
                onUpdateDeathSaves(next, failures)
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        DeathSavePipRow(
            label = stringResource(R.string.vitals_failures),
            count = failures,
            activeColor = tokens.hpCritical,
            tagPrefix = "death_save_failure",
            onTapIndex = { idx ->
                val next = if (idx + 1 == failures) idx else idx + 1
                onUpdateDeathSaves(successes, next)
            },
        )
    }
}

@Composable
private fun DeathSavePipRow(
    label: String,
    count: Int,
    activeColor: Color,
    tagPrefix: String,
    onTapIndex: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                val filled = index < count
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onTapIndex(index) }
                        .testTag("${tagPrefix}_$index"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (filled) activeColor else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, activeColor),
                        modifier = Modifier.size(26.dp),
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun HeroicInspirationCard(
    inspirationCount: Int,
    onSetCount: (Int) -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val maxCount = CharacterSheet.MAX_HEROIC_INSPIRATION
    val hasAny = inspirationCount > 0
    val containerColor by animateColorAsState(
        targetValue = if (hasAny) tokens.inspirationContainer else MaterialTheme.colorScheme.surface,
        label = "inspiration_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (hasAny) tokens.inspirationGold else tokens.cardBorder,
        label = "inspiration_border",
    )

    val statusText = when (inspirationCount) {
        0 -> stringResource(R.string.vitals_inspiration_empty)
        1 -> stringResource(R.string.vitals_inspiration_one)
        else -> stringResource(R.string.vitals_inspiration_full)
    }

    ParchmentCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("heroic_inspiration_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.vitals_heroic_inspiration),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hasAny) tokens.inspirationGold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (hasAny) tokens.inspirationGold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (hasAny) tokens.inspirationGold else tokens.cardBorder,
                ),
            ) {
                Text(
                    text = "$inspirationCount / $maxCount",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasAny) tokens.inspirationGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("heroic_inspiration_count_text"),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Dual Interactive Gilded Inspiration Seals
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(maxCount) { index ->
                    val filled = index < inspirationCount
                    val sealScale by animateFloatAsState(
                        targetValue = if (filled) 1.06f else 0.94f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "inspiration_seal_scale_$index",
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                val next = if (filled) index else index + 1
                                onSetCount(next)
                            }
                            .testTag("heroic_inspiration_seal_$index"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (filled) tokens.inspirationGold else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = 2.dp,
                                color = if (filled) tokens.inspirationGlow else tokens.cardBorder,
                            ),
                            shadowElevation = if (filled) 4.dp else 0.dp,
                            modifier = Modifier
                                .size(50.dp)
                                .scale(sealScale),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "${stringResource(R.string.cd_heroic_inspiration)} ${index + 1}",
                                    tint = if (filled) tokens.onGoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Explicit Spend / Gain Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { onSetCount((inspirationCount - 1).coerceAtLeast(0)) },
                    enabled = inspirationCount > 0,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("heroic_inspiration_spend_button"),
                ) {
                    Text(
                        text = "Spend",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = { onSetCount((inspirationCount + 1).coerceAtMost(maxCount)) },
                    enabled = inspirationCount < maxCount,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.inspirationGold,
                        contentColor = tokens.onGoldAccent,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("heroic_inspiration_gain_button"),
                ) {
                    Text(
                        text = "Gain",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun CombatGlanceRow(
    character: CharacterSheet,
    powers: List<SpecialPower>,
    statuses: List<ActiveStatus>,
    onNavigateToSpells: () -> Unit,
    onNavigateToPowers: () -> Unit,
    onNavigateToStatus: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val standardRem = character.totalRemainingStandardSlots()
    val standardMax = character.totalMaxStandardSlots()
    val pactRem = character.remainingPactSlots()
    val totalSlotsRem = standardRem + pactRem
    val totalSlotsMax = standardMax + character.pactSlotsMax

    val activePowers = powers.filter { !it.isPassive() }
    val readyPowersCount = activePowers.count { it.currentUses > 0 }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MedievalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParchmentCard(
                ornateCorners = false,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onNavigateToSpells)
                    .testTag("glance_spells_card"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = tokens.arcaneRuneActive,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPELL SLOTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (totalSlotsMax > 0) "$totalSlotsRem / $totalSlotsMax" else "None",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.arcaneRuneActive,
                )
                Text(
                    text = if (character.concentrationSpell.isNotBlank()) {
                        "Conc: ${character.concentrationSpell}"
                    } else {
                        "Tap to open Grimoire"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            ParchmentCard(
                ornateCorners = false,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onNavigateToPowers)
                    .testTag("glance_powers_card"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "POWERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (activePowers.isNotEmpty()) "$readyPowersCount / ${activePowers.size}" else "${powers.size}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (activePowers.isNotEmpty()) "Ready to invoke" else "Tap to inscribe",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Active Debuffs, Effects & Summons Quick Glance
        val debuffCount = statuses.count { it.statusCategory() == StatusCategory.DEBUFF }
        val effectCount = statuses.count { it.statusCategory() == StatusCategory.EFFECT }
        val summonCount = statuses.count { it.statusCategory() == StatusCategory.SUMMON }
        ParchmentCard(
            ornateCorners = false,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onNavigateToStatus)
                .testTag("glance_status_card"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = tokens.summonColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE EFFECTS & SUMMONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = if (statuses.isEmpty()) "None" else "${statuses.size} Active",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (debuffCount > 0) tokens.debuffColor else tokens.summonColor,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (statuses.isEmpty()) {
                Text(
                    text = "Tap to track debuffs, spell buffs, or summons",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val summaryParts = buildList {
                    if (debuffCount > 0) add("$debuffCount debuff${if (debuffCount > 1) "s" else ""}")
                    if (effectCount > 0) add("$effectCount effect${if (effectCount > 1) "s" else ""}")
                    if (summonCount > 0) add("$summonCount summon${if (summonCount > 1) "s" else ""}")
                }.joinToString(" • ")
                val previewNames = statuses.take(4).joinToString(", ") { it.name } +
                    if (statuses.size > 4) " +${statuses.size - 4} more" else ""
                Text(
                    text = previewNames,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summaryParts,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HpAdjustDialog(
    mode: HpDialogMode,
    currentTempHp: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val minVal = if (mode == HpDialogMode.TEMP_HP) 0 else 1
    var amount by remember {
        mutableStateOf(
            when (mode) {
                HpDialogMode.TEMP_HP -> currentTempHp.coerceIn(0, 999)
                HpDialogMode.DAMAGE, HpDialogMode.HEAL -> 5
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = when (mode) {
                    HpDialogMode.DAMAGE -> Icons.Filled.HeartBroken
                    HpDialogMode.HEAL -> Icons.Filled.Favorite
                    HpDialogMode.TEMP_HP -> Icons.Filled.Shield
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(text = mode.title, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mode == HpDialogMode.DAMAGE && currentTempHp > 0) {
                    Text(
                        text = "Incoming damage absorbs your $currentTempHp Temp HP first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AmountWheelSpinner(
                    value = amount,
                    onValueChange = { amount = it },
                    minValue = minVal,
                    maxValue = 999,
                    label = "Amount",
                    quickStepDeltas = listOf(-10, -5, 5, 10),
                    testTagPrefix = "hp_dialog_amount",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (mode == HpDialogMode.TEMP_HP || amount > 0) {
                        onConfirm(amount)
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("hp_dialog_confirm_button"),
            ) {
                Text(mode.buttonLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
