package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GrimoirePresets
import com.example.data.RechargeType
import com.example.data.SpecialPower
import com.example.ui.PowerFilter
import com.example.ui.components.AmountWheelSpinner
import com.example.ui.components.MedievalSectionHeader
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.GrimoireThemeTokens

@Composable
fun PowersScreen(
    powers: List<SpecialPower>,
    activeFilter: PowerFilter,
    onFilterChange: (PowerFilter) -> Unit,
    onAdjustUses: (SpecialPower, Int) -> Unit,
    onSetUses: (SpecialPower, Int) -> Unit,
    onAddPower: (name: String, description: String, maxUses: Int, rechargeType: RechargeType) -> Unit,
    onEditPower: (power: SpecialPower, name: String, description: String, maxUses: Int, rechargeType: RechargeType) -> Unit,
    onDeletePower: (SpecialPower) -> Unit,
    showAddDialogExternal: Boolean,
    onDismissAddDialogExternal: () -> Unit,
    onOpenAddDialogExternal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingPower by remember { mutableStateOf<SpecialPower?>(null) }
    var deletingPower by remember { mutableStateOf<SpecialPower?>(null) }

    val filteredPowers = remember(powers, activeFilter) {
        when (activeFilter) {
            PowerFilter.ALL -> powers
            PowerFilter.READY -> powers.filter { it.isPassive() || it.currentUses > 0 }
            PowerFilter.SHORT_REST -> powers.filter { it.recharge() == RechargeType.SHORT_REST }
            PowerFilter.LONG_REST -> powers.filter {
                it.recharge() == RechargeType.LONG_REST || it.recharge() == RechargeType.DAWN
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "powers_header") {
            MedievalSectionHeader(
                title = stringResource(R.string.powers_title),
                icon = Icons.Filled.LocalFireDepartment,
            )
        }

        item(key = "filter_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PowerFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter.label) },
                        modifier = Modifier.testTag("power_filter_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        if (filteredPowers.isEmpty()) {
            item(key = "empty_powers") {
                ParchmentCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = GrimoireThemeTokens.colors.goldBorder,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = if (powers.isEmpty()) {
                                stringResource(R.string.powers_empty_title)
                            } else {
                                "No Powers Match Filter"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (powers.isEmpty()) {
                                stringResource(R.string.powers_empty_body)
                            } else {
                                "Switch back to All to view every inscribed feature."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (powers.isEmpty()) onOpenAddDialogExternal() else onFilterChange(PowerFilter.ALL)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_powers_cta_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (powers.isEmpty()) {
                                    stringResource(R.string.powers_add)
                                } else {
                                    "Show All Powers"
                                }
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = filteredPowers,
                key = { it.id.ifBlank { it.name } },
            ) { power ->
                SpecialPowerCard(
                    power = power,
                    onAdjustUses = { delta -> onAdjustUses(power, delta) },
                    onSetUses = { target -> onSetUses(power, target) },
                    onEdit = { editingPower = power },
                    onDelete = { deletingPower = power },
                )
            }
        }
    }

    if (showAddDialogExternal) {
        PowerEditorDialog(
            initialPower = null,
            onDismiss = onDismissAddDialogExternal,
            onSave = { name, desc, maxUses, recharge ->
                onAddPower(name, desc, maxUses, recharge)
                onDismissAddDialogExternal()
            },
        )
    }

    editingPower?.let { target ->
        PowerEditorDialog(
            initialPower = target,
            onDismiss = { editingPower = null },
            onSave = { name, desc, maxUses, recharge ->
                onEditPower(target, name, desc, maxUses, recharge)
                editingPower = null
            },
        )
    }

    deletingPower?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPower = null },
            title = { Text("Remove ${target.name}?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "This special power will be erased from your character's ledger.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePower(target)
                        deletingPower = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_power_button"),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPower = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpecialPowerCard(
    power: SpecialPower,
    onAdjustUses: (Int) -> Unit,
    onSetUses: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val tokens = GrimoireThemeTokens.colors
    val recharge = power.recharge()
    val (badgeColor, badgeBg) = when (recharge) {
        RechargeType.SHORT_REST -> tokens.shortRestBadge to tokens.shortRestContainer
        RechargeType.LONG_REST -> tokens.longRestBadge to tokens.longRestContainer
        RechargeType.DAWN -> tokens.inspirationGold to tokens.inspirationContainer
        RechargeType.PASSIVE -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }

    ParchmentCard(ornateCorners = false) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = power.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                ) {
                    Text(
                        text = recharge.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_power_${power.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_power_${power.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (power.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = power.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (!power.isPassive()) {
            Spacer(modifier = Modifier.height(14.dp))
            if (power.maxUses <= 8) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        repeat(power.maxUses) { pipIndex ->
                            val active = pipIndex < power.currentUses
                            PowerChargePip(
                                active = active,
                                activeColor = badgeColor,
                                onClick = {
                                    val next = if (active) power.currentUses - 1 else power.currentUses + 1
                                    onSetUses(next)
                                },
                                testTag = "power_${power.id}_pip_$pipIndex",
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { onAdjustUses(-1) },
                            enabled = power.currentUses > 0,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("power_${power.id}_minus"),
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_decrease))
                        }
                        Text(
                            text = "${power.currentUses}/${power.maxUses}",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                        FilledTonalIconButton(
                            onClick = { onAdjustUses(+1) },
                            enabled = power.currentUses < power.maxUses,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("power_${power.id}_plus"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_increase))
                        }
                    }
                }
            } else {
                // Large resource pool (e.g., Lay on Hands 25/25)
                val progress = (power.currentUses.toFloat() / power.maxUses.coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${power.currentUses} / ${power.maxUses} remaining",
                            style = MaterialTheme.typography.titleMedium,
                            color = badgeColor,
                        )
                        if (power.currentUses < power.maxUses) {
                            TextButton(
                                onClick = { onSetUses(power.maxUses) },
                                modifier = Modifier.testTag("power_${power.id}_refill"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refill")
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = badgeColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(-5, -1, +1, +5).forEach { delta ->
                            FilledTonalButton(
                                onClick = { onAdjustUses(delta) },
                                enabled = if (delta < 0) power.currentUses > 0 else power.currentUses < power.maxUses,
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("power_${power.id}_delta_$delta"),
                            ) {
                                Text(if (delta > 0) "+$delta" else "$delta")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerChargePip(
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val bg by animateColorAsState(
        targetValue = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        label = "pip_bg",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = bg,
            border = BorderStroke(1.5.dp, activeColor),
            modifier = Modifier.size(28.dp),
        ) {}
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PowerEditorDialog(
    initialPower: SpecialPower?,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, maxUses: Int, rechargeType: RechargeType) -> Unit,
) {
    var name by remember { mutableStateOf(initialPower?.name ?: "") }
    var description by remember { mutableStateOf(initialPower?.description ?: "") }
    var maxUses by remember {
        mutableStateOf((initialPower?.maxUses ?: 1).coerceIn(0, 200))
    }
    var rechargeType by remember {
        mutableStateOf(initialPower?.recharge() ?: RechargeType.SHORT_REST)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPower == null) "Inscribe Special Power" else "Edit Special Power",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (initialPower == null) {
                    Text(
                        text = "Quick Presets",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GrimoirePresets.quickPowerSuggestions.forEach { preset ->
                            SuggestionChip(
                                onClick = {
                                    name = preset.name
                                    description = preset.description
                                    maxUses = preset.maxUses.coerceIn(0, 200)
                                    rechargeType = preset.rechargeType
                                },
                                label = { Text(preset.name) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Power Name") },
                    placeholder = { Text("e.g., Action Surge, Lay on Hands") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("power_name_input"),
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text("Effect / Rules Note") },
                    placeholder = { Text("Short reminder for combat...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("power_description_input"),
                )

                Text(
                    text = "Recharges On",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RechargeType.entries.forEach { type ->
                        FilterChip(
                            selected = rechargeType == type,
                            onClick = {
                                rechargeType = type
                                if (type == RechargeType.PASSIVE) {
                                    maxUses = 0
                                } else if (maxUses == 0) {
                                    maxUses = 1
                                }
                            },
                            label = { Text(type.shortLabel) },
                        )
                    }
                }

                if (rechargeType != RechargeType.PASSIVE) {
                    AmountWheelSpinner(
                        value = maxUses.coerceIn(1, 200),
                        onValueChange = { maxUses = it },
                        minValue = 1,
                        maxValue = 200,
                        label = "Max Uses / Pool Size (1–200)",
                        quickStepDeltas = listOf(-5, 5),
                        testTagPrefix = "power_max_uses",
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.isNotEmpty()) {
                        val parsedMax = if (rechargeType == RechargeType.PASSIVE) {
                            0
                        } else {
                            maxUses.coerceIn(1, 200)
                        }
                        onSave(cleanName, description.trim(), parsedMax, rechargeType)
                    }
                },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_power_button"),
            ) {
                Text(if (initialPower == null) "Inscribe" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
