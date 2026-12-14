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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveStatus
import com.example.data.GrimoirePresets
import com.example.data.StatusCategory
import com.example.data.StatusPreset
import com.example.ui.StatusFilter
import com.example.ui.components.CompactAmountSpinner
import com.example.ui.components.MedievalSectionHeader
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.GrimoireThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusScreen(
    statuses: List<ActiveStatus>,
    activeFilter: StatusFilter,
    onFilterChange: (StatusFilter) -> Unit,
    onAddFromPreset: (StatusPreset) -> Unit,
    onAddCustom: (
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ) -> Unit,
    onEditStatus: (
        status: ActiveStatus,
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ) -> Unit,
    onAdjustHp: (ActiveStatus, Int) -> Unit,
    onAdjustRounds: (ActiveStatus, Int) -> Unit,
    onAdvanceRound: () -> Unit,
    onDeleteStatus: (ActiveStatus) -> Unit,
    showAddDialogExternal: Boolean,
    onDismissAddDialogExternal: () -> Unit,
    onOpenAddDialogExternal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingStatus by remember { mutableStateOf<ActiveStatus?>(null) }
    var presetsExpanded by remember { mutableStateOf(statuses.isEmpty()) }
    var presetCategory by remember { mutableStateOf(StatusCategory.DEBUFF) }

    val hasAnyTimedStatus = remember(statuses) { statuses.any { it.hasRoundTimer() } }
    val activeNames = remember(statuses) { statuses.map { it.name.lowercase() }.toSet() }

    val filteredStatuses = remember(statuses, activeFilter) {
        when (activeFilter) {
            StatusFilter.ALL -> statuses
            StatusFilter.DEBUFF -> statuses.filter { it.statusCategory() == StatusCategory.DEBUFF }
            StatusFilter.EFFECT -> statuses.filter { it.statusCategory() == StatusCategory.EFFECT }
            StatusFilter.SUMMON -> statuses.filter { it.statusCategory() == StatusCategory.SUMMON }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "status_header") {
            MedievalSectionHeader(
                title = stringResource(R.string.status_title),
                icon = Icons.Filled.AutoFixHigh,
                trailing = if (hasAnyTimedStatus) {
                    {
                        FilledTonalButton(
                            onClick = onAdvanceRound,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("next_round_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.status_next_round),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                } else {
                    null
                },
            )
        }

        item(key = "status_filter_chips") {
            val debuffCount = statuses.count { it.statusCategory() == StatusCategory.DEBUFF }
            val effectCount = statuses.count { it.statusCategory() == StatusCategory.EFFECT }
            val summonCount = statuses.count { it.statusCategory() == StatusCategory.SUMMON }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        StatusFilter.ALL -> statuses.size
                        StatusFilter.DEBUFF -> debuffCount
                        StatusFilter.EFFECT -> effectCount
                        StatusFilter.SUMMON -> summonCount
                    }
                    val label = if (count > 0) "${filter.label} ($count)" else filter.label
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("status_filter_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        // Quick-Apply Premade Library
        item(key = "quick_premades_card") {
            QuickPremadePickerCard(
                expanded = presetsExpanded,
                onToggleExpanded = { presetsExpanded = !presetsExpanded },
                selectedCategory = presetCategory,
                onSelectCategory = { presetCategory = it },
                activeNames = activeNames,
                onApplyPreset = onAddFromPreset,
            )
        }

        if (filteredStatuses.isEmpty()) {
            item(key = "empty_statuses") {
                ParchmentCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            tint = GrimoireThemeTokens.colors.goldBorder,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = if (statuses.isEmpty()) {
                                stringResource(R.string.status_empty_title)
                            } else {
                                "No ${activeFilter.label} Active"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (statuses.isEmpty()) {
                                stringResource(R.string.status_empty_body)
                            } else {
                                "Switch back to All or add a new ${activeFilter.label.lowercase()} entry."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (statuses.isEmpty()) onOpenAddDialogExternal() else onFilterChange(StatusFilter.ALL)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_statuses_cta_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (statuses.isEmpty()) {
                                    "Create Custom Effect"
                                } else {
                                    "Show All Active"
                                },
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = filteredStatuses,
                key = { it.id.ifBlank { "${it.category}_${it.name}" } },
            ) { status ->
                ActiveStatusCard(
                    status = status,
                    onAdjustHp = { delta -> onAdjustHp(status, delta) },
                    onAdjustRounds = { delta -> onAdjustRounds(status, delta) },
                    onEdit = { editingStatus = status },
                    onDelete = { onDeleteStatus(status) },
                )
            }
        }
    }

    if (showAddDialogExternal) {
        StatusEditorDialog(
            initialStatus = null,
            onDismiss = onDismissAddDialogExternal,
            onSave = { category, name, notes, duration, rounds, maxHp ->
                onAddCustom(category, name, notes, duration, rounds, maxHp)
                onDismissAddDialogExternal()
            },
        )
    }

    editingStatus?.let { target ->
        StatusEditorDialog(
            initialStatus = target,
            onDismiss = { editingStatus = null },
            onSave = { category, name, notes, duration, rounds, maxHp ->
                onEditStatus(target, category, name, notes, duration, rounds, maxHp)
                editingStatus = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPremadePickerCard(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    selectedCategory: StatusCategory,
    onSelectCategory: (StatusCategory) -> Unit,
    activeNames: Set<String>,
    onApplyPreset: (StatusPreset) -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val presetsForCategory = remember(selectedCategory) {
        GrimoirePresets.premadeStatuses.filter { it.category == selectedCategory }
    }

    ParchmentCard(
        ornateCorners = false,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.goldBorder.copy(alpha = 0.65f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = 4.dp)
                .testTag("toggle_premades_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = tokens.goldBorder,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Quick-Apply Premades",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tap any 5e condition, spell buff, or summon to track",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse premades" else "Expand premades",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusCategory.entries.forEach { category ->
                        val (accent, container, icon) = categoryStyle(category)
                        val selected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) container else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) accent else tokens.cardBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectCategory(category) }
                                .testTag("premade_tab_${category.name.lowercase()}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = category.pluralLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    presetsForCategory.forEach { preset ->
                        val alreadyActive = preset.name.lowercase() in activeNames
                        val (accent, container, _) = categoryStyle(preset.category)
                        SuggestionChip(
                            onClick = { onApplyPreset(preset) },
                            icon = {
                                Icon(
                                    imageVector = if (alreadyActive) Icons.Filled.Check else Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (preset.defaultMaxHp > 0) {
                                        "${preset.name} (${preset.defaultMaxHp} HP)"
                                    } else {
                                        preset.name
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (alreadyActive) accent else accent.copy(alpha = 0.4f),
                            ),
                            modifier = Modifier.testTag(
                                "preset_chip_${preset.name.lowercase().replace(" ", "_")}"
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveStatusCard(
    status: ActiveStatus,
    onAdjustHp: (Int) -> Unit,
    onAdjustRounds: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val category = status.statusCategory()
    val (accent, container, icon) = categoryStyle(category)

    ParchmentCard(
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = accent.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("status_card_${status.id}"),
    ) {
        // Header row: Category badge, title, edit/clear actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = container,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.label,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = container,
                        ) {
                            Text(
                                text = category.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        if (status.durationLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = status.durationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_status_${status.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_status_${status.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = tokens.debuffColor,
                    )
                }
            }
        }

        if (status.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = status.notes,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Summon / Entity Hit Points bar & quick controls
        if (status.hasHpPool()) {
            Spacer(modifier = Modifier.height(12.dp))
            val hpRatio = (status.currentHp.toFloat() / status.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val animatedRatio by animateFloatAsState(
                targetValue = hpRatio,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "summon_hp_ratio_${status.id}",
            )
            val hpColor by animateColorAsState(
                targetValue = when {
                    hpRatio <= 0.25f -> tokens.hpCritical
                    hpRatio <= 0.50f -> tokens.hpBloodied
                    else -> tokens.hpHealthy
                },
                label = "summon_hp_color_${status.id}",
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, tokens.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = hpColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HP: ${status.currentHp} / ${status.maxHp}",
                                style = MaterialTheme.typography.titleMedium,
                                color = hpColor,
                                modifier = Modifier.testTag("status_hp_text_${status.id}"),
                            )
                        }
                        if (status.currentHp == 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = tokens.hpCritical.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "FALLEN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.hpCritical,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedRatio },
                        color = hpColor,
                        trackColor = MaterialTheme.colorScheme.surface,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(-5, -1, 1, 5).forEach { delta ->
                            val isHeal = delta > 0
                            val chipBg = if (isHeal) {
                                tokens.hpHealthy.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                            val chipFg = if (isHeal) {
                                tokens.hpHealthy
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = chipBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onAdjustHp(delta) }
                                    .testTag("status_hp_delta_${delta}_${status.id}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (delta > 0) "+$delta" else "$delta",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = chipFg,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Round Countdown Controls
        if (status.hasRoundTimer()) {
            Spacer(modifier = Modifier.height(10.dp))
            val expiringSoon = status.roundsRemaining == 1
            val timerAccent = if (expiringSoon) tokens.hpCritical else accent
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = timerAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (status.roundsRemaining == 1) {
                            "1 round left"
                        } else {
                            "${status.roundsRemaining} rounds left"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = timerAccent,
                        modifier = Modifier.testTag("status_rounds_text_${status.id}"),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalIconButton(
                        onClick = { onAdjustRounds(-1) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("status_rounds_minus_${status.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = stringResource(R.string.cd_decrease),
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { onAdjustRounds(1) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("status_rounds_plus_${status.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_increase),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun categoryStyle(category: StatusCategory): Triple<Color, Color, ImageVector> {
    val tokens = GrimoireThemeTokens.colors
    return when (category) {
        StatusCategory.DEBUFF -> Triple(tokens.debuffColor, tokens.debuffContainer, Icons.Filled.WarningAmber)
        StatusCategory.EFFECT -> Triple(tokens.effectColor, tokens.effectContainer, Icons.Filled.AutoAwesome)
        StatusCategory.SUMMON -> Triple(tokens.summonColor, tokens.summonContainer, Icons.Filled.Pets)
    }
}

@Composable
private fun StatusEditorDialog(
    initialStatus: ActiveStatus?,
    onDismiss: () -> Unit,
    onSave: (
        category: StatusCategory,
        name: String,
        notes: String,
        durationLabel: String,
        roundsRemaining: Int,
        maxHp: Int,
    ) -> Unit,
) {
    val isEditing = initialStatus != null
    var category by remember { mutableStateOf(initialStatus?.statusCategory() ?: StatusCategory.DEBUFF) }
    var name by remember { mutableStateOf(initialStatus?.name ?: "") }
    var notes by remember { mutableStateOf(initialStatus?.notes ?: "") }
    var durationLabel by remember { mutableStateOf(initialStatus?.durationLabel ?: "") }
    var rounds by remember {
        mutableStateOf((initialStatus?.roundsRemaining ?: 0).coerceIn(0, 999))
    }
    var maxHp by remember {
        mutableStateOf((initialStatus?.maxHp ?: 0).coerceIn(0, 999))
    }

    val categoryPresets = remember(category) {
        GrimoirePresets.premadeStatuses.filter { it.category == category }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Edit Active Entry" else "Add Effect, Debuff, or Summon",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Category picker
                Text(
                    text = "Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusCategory.entries.forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("status_editor_cat_${option.name.lowercase()}"),
                        )
                    }
                }

                // Premade quick-fill chips when creating
                if (!isEditing) {
                    Text(
                        text = "Quick-fill premade (or type custom below)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        categoryPresets.forEach { preset ->
                            SuggestionChip(
                                onClick = {
                                    name = preset.name
                                    notes = preset.notes
                                    durationLabel = preset.durationLabel
                                    rounds = preset.defaultRounds.coerceIn(0, 999)
                                    maxHp = preset.defaultMaxHp.coerceIn(0, 999)
                                },
                                label = { Text(preset.name) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Name") },
                    placeholder = {
                        Text(
                            when (category) {
                                StatusCategory.DEBUFF -> "e.g., Poisoned, Hexed, Cursed"
                                StatusCategory.EFFECT -> "e.g., Bless, Haste, Aura of Protection"
                                StatusCategory.SUMMON -> "e.g., Find Familiar, Dire Wolf"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_editor_name_input"),
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    label = { Text("Mechanical Notes / Stats (optional)") },
                    placeholder = { Text("e.g., AC 13, disadvantage on attacks, +1d4 to saves...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_editor_notes_input"),
                )

                OutlinedTextField(
                    value = durationLabel,
                    onValueChange = { durationLabel = it.take(40) },
                    label = { Text("Duration Label (optional)") },
                    placeholder = { Text("e.g., Concentration, 1 minute, Until cured") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_editor_duration_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompactAmountSpinner(
                        value = rounds,
                        onValueChange = { rounds = it },
                        minValue = 0,
                        maxValue = 999,
                        label = "Rounds",
                        testTagPrefix = "status_editor_rounds",
                        modifier = Modifier.weight(1f),
                    )

                    CompactAmountSpinner(
                        value = maxHp,
                        onValueChange = { maxHp = it },
                        minValue = 0,
                        maxValue = 999,
                        label = if (category == StatusCategory.SUMMON) "Summon HP" else "Max HP",
                        testTagPrefix = "status_editor_max_hp",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.isNotEmpty()) {
                        onSave(
                            category,
                            cleanName,
                            notes.trim(),
                            durationLabel.trim(),
                            rounds.coerceIn(0, 999),
                            maxHp.coerceIn(0, 999),
                        )
                    }
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("status_editor_save_button"),
            ) {
                Text(if (isEditing) "Save Changes" else "Add to Tracker")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
