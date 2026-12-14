package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CharacterSheet
import com.example.data.GrimoirePresets
import com.example.data.StarterClassPreset
import com.example.ui.components.CompactAmountSpinner
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.GrimoireThemeTokens

@Composable
fun OnboardingHeroScreen(
    isBusy: Boolean,
    onSelectPreset: (StarterClassPreset) -> Unit,
    onCreateCustom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GrimoireThemeTokens.colors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "onboarding_banner") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, tokens.goldBorder),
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
                                    listOf(tokens.bannerScrimTop, tokens.bannerScrimBottom)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.bannerTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.bannerTextMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onCreateCustom,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.bannerButtonGold,
                                contentColor = tokens.onGoldAccent,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_custom_hero_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Forge Custom Character")
                        }
                    }
                }
            }
        }

        item(key = "archetypes_label") {
            Text(
                text = "QUICK-START ARCHETYPES",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp),
            )
        }

        items(
            items = GrimoirePresets.starterClasses,
            key = { it.id },
        ) { preset ->
            ParchmentCard(
                ornateCorners = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isBusy) { onSelectPreset(preset) }
                    .testTag("starter_preset_${preset.id}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${preset.charClass} • ${preset.defaultName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "HP ${preset.maxHp}",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.hpHealthy,
                            )
                            Text(
                                text = "AC ${preset.armorClass}",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.goldBorder,
                            )
                            Text(
                                text = "${preset.starterPowers.size} Powers",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = tokens.goldBorder,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterSwitcherDialog(
    characters: List<CharacterSheet>,
    activeCharacterId: String?,
    onSelect: (CharacterSheet) -> Unit,
    onCreateNew: () -> Unit,
    onDelete: (CharacterSheet) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<CharacterSheet?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = GrimoireThemeTokens.colors.goldBorder,
            )
        },
        title = { Text("Adventurer Roster", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                characters.forEach { hero ->
                    val selected = hero.id == activeCharacterId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else GrimoireThemeTokens.colors.cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelect(hero)
                                onDismiss()
                            }
                            .testTag("roster_hero_${hero.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hero.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Lvl ${hero.level} ${hero.charClass} • ${hero.currentHp}/${hero.maxHp} HP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Active hero",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDelete = hero },
                                    modifier = Modifier.testTag("delete_hero_${hero.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.cd_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onCreateNew()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("roster_add_hero_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Forge New Character")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )

    pendingDelete?.let { hero ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Erase ${hero.name}?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text("This permanently deletes ${hero.name} and all inscribed special powers.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(hero)
                        pendingDelete = null
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
fun CharacterEditorDialog(
    initialCharacter: CharacterSheet?,
    onDismiss: () -> Unit,
    onSave: (name: String, charClass: String, level: Int, armorClass: Int, maxHp: Int) -> Unit,
) {
    var name by remember { mutableStateOf(initialCharacter?.name ?: "") }
    var charClass by remember { mutableStateOf(initialCharacter?.charClass ?: "") }
    var level by remember { mutableStateOf((initialCharacter?.level ?: 1).coerceIn(1, 20)) }
    var ac by remember { mutableStateOf((initialCharacter?.armorClass ?: 14).coerceIn(1, 40)) }
    var maxHp by remember { mutableStateOf((initialCharacter?.maxHp ?: 20).coerceIn(1, 999)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialCharacter == null) "Forge Custom Hero" else "Edit Character Sheet",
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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Character Name") },
                    placeholder = { Text("e.g., Thoren Oakenshield") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_name_input"),
                )
                OutlinedTextField(
                    value = charClass,
                    onValueChange = { charClass = it.take(40) },
                    label = { Text("Class / Archetype") },
                    placeholder = { Text("e.g., Paladin, Wizard, Rogue") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_class_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactAmountSpinner(
                        value = level,
                        onValueChange = { level = it },
                        minValue = 1,
                        maxValue = 20,
                        label = "Level",
                        testTagPrefix = "hero_level",
                        modifier = Modifier.weight(1f),
                    )
                    CompactAmountSpinner(
                        value = ac,
                        onValueChange = { ac = it },
                        minValue = 1,
                        maxValue = 40,
                        label = "AC",
                        testTagPrefix = "hero_ac",
                        modifier = Modifier.weight(1f),
                    )
                    CompactAmountSpinner(
                        value = maxHp,
                        onValueChange = { maxHp = it },
                        minValue = 1,
                        maxValue = 999,
                        label = "Max HP",
                        testTagPrefix = "hero_max_hp",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanClass = charClass.trim()
                    if (cleanName.isNotEmpty() && cleanClass.isNotEmpty()) {
                        onSave(
                            cleanName,
                            cleanClass,
                            level.coerceIn(1, 20),
                            ac.coerceIn(1, 40),
                            maxHp.coerceIn(1, 999),
                        )
                    }
                },
                enabled = name.trim().isNotEmpty() && charClass.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_hero_button"),
            ) {
                Text(if (initialCharacter == null) "Inscribe" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
