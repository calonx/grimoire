package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GrimoireThemeTokens
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Full-width medieval scroll-wheel number spinner with snapping drum, +/- buttons,
 * optional quick-step chips, and an optional toggle to type a number directly.
 * Defaults to the scroll-wheel spinner.
 */
@Composable
fun AmountWheelSpinner(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = 999,
    label: String = "Amount",
    quickStepDeltas: List<Int> = emptyList(),
    testTagPrefix: String = "amount_spinner",
    modifier: Modifier = Modifier,
) {
    val tokens = GrimoireThemeTokens.colors
    val clampedValue = value.coerceIn(minValue, maxValue)
    var useKeyboardInput by remember { mutableStateOf(false) }
    var textInput by remember(clampedValue, useKeyboardInput) {
        mutableStateOf(clampedValue.toString())
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(
                onClick = { useKeyboardInput = !useKeyboardInput },
                modifier = Modifier.testTag("${testTagPrefix}_toggle_mode"),
            ) {
                Icon(
                    imageVector = if (useKeyboardInput) Icons.Filled.Tune else Icons.Filled.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch to spinner" else "Type amount",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (useKeyboardInput) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    textInput = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null) {
                        onValueChange(parsed.coerceIn(minValue, maxValue))
                    } else if (minValue == 0) {
                        onValueChange(0)
                    }
                },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_text_input"),
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalIconButton(
                    onClick = { onValueChange((clampedValue - 1).coerceAtLeast(minValue)) },
                    enabled = clampedValue > minValue,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_minus"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.cd_decrease),
                    )
                }

                NumberWheelDrum(
                    value = clampedValue,
                    minValue = minValue,
                    maxValue = maxValue,
                    itemHeight = 44.dp,
                    onValueChange = onValueChange,
                    testTag = "${testTagPrefix}_wheel",
                    modifier = Modifier.weight(1f),
                )

                FilledTonalIconButton(
                    onClick = { onValueChange((clampedValue + 1).coerceAtMost(maxValue)) },
                    enabled = clampedValue < maxValue,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_plus"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_increase),
                    )
                }
            }

            if (quickStepDeltas.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    quickStepDeltas.forEach { delta ->
                        val enabled = if (delta < 0) clampedValue > minValue else clampedValue < maxValue
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (enabled) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(1.dp, tokens.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = enabled) {
                                    onValueChange((clampedValue + delta).coerceIn(minValue, maxValue))
                                }
                                .testTag("${testTagPrefix}_step_$delta"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (delta > 0) "+$delta" else "$delta",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (enabled) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact vertical scroll-wheel spinner for multi-field rows (e.g., Level / AC / Max HP
 * or Rounds / Summon HP). Includes optional direct keyboard toggle on tap of the header icon.
 */
@Composable
fun CompactAmountSpinner(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 0,
    maxValue: Int = 999,
    label: String,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    val clampedValue = value.coerceIn(minValue, maxValue)
    var useKeyboardInput by remember { mutableStateOf(false) }
    var textInput by remember(clampedValue, useKeyboardInput) {
        mutableStateOf(clampedValue.toString())
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { useKeyboardInput = !useKeyboardInput },
                modifier = Modifier.testTag("${testTagPrefix}_toggle_mode"),
            ) {
                Icon(
                    imageVector = if (useKeyboardInput) Icons.Filled.Tune else Icons.Filled.Keyboard,
                    contentDescription = if (useKeyboardInput) "Switch $label to spinner" else "Type $label",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (useKeyboardInput) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    textInput = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null) {
                        onValueChange(parsed.coerceIn(minValue, maxValue))
                    } else if (minValue == 0) {
                        onValueChange(0)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_text_input"),
            )
        } else {
            NumberWheelDrum(
                value = clampedValue,
                minValue = minValue,
                maxValue = maxValue,
                itemHeight = 36.dp,
                compact = true,
                onValueChange = onValueChange,
                testTag = "${testTagPrefix}_wheel",
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = clampedValue > minValue) {
                            onValueChange((clampedValue - 1).coerceAtLeast(minValue))
                        }
                        .testTag("${testTagPrefix}_minus"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "${stringResource(R.string.cd_decrease)} $label",
                            tint = if (clampedValue > minValue) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = clampedValue < maxValue) {
                            onValueChange((clampedValue + 1).coerceAtMost(maxValue))
                        }
                        .testTag("${testTagPrefix}_plus"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "${stringResource(R.string.cd_increase)} $label",
                            tint = if (clampedValue < maxValue) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberWheelDrum(
    value: Int,
    minValue: Int,
    maxValue: Int,
    itemHeight: Dp,
    onValueChange: (Int) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val tokens = GrimoireThemeTokens.colors
    val count = (maxValue - minValue + 1).coerceAtLeast(1)
    val clampedIndex = (value - minValue).coerceIn(0, count - 1)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = clampedIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()

    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    val centeredIndex by remember(minValue, maxValue) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                null
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems
                    .minByOrNull { item -> abs((item.offset + item.size / 2) - viewportCenter) }
                    ?.index
            }
        }
    }

    // Report user scroll changes back to caller
    LaunchedEffect(listState, minValue, maxValue) {
        snapshotFlow { centeredIndex }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { index ->
                val targetVal = (minValue + index).coerceIn(minValue, maxValue)
                if (targetVal != latestValue) {
                    latestOnValueChange(targetVal)
                }
            }
    }

    // Sync wheel when value changes externally (e.g., +/- buttons or preset chips)
    LaunchedEffect(clampedIndex) {
        if (!listState.isScrollInProgress && centeredIndex != clampedIndex) {
            listState.animateScrollToItem(clampedIndex)
        }
    }

    val totalHeight = itemHeight * 3

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, tokens.cardBorder),
        modifier = modifier
            .height(totalHeight)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Center selection band highlight
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, tokens.goldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .height(itemHeight),
            ) {}

            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(vertical = itemHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(count = count, key = { it }) { index ->
                    val number = minValue + index
                    val isSelected = (centeredIndex ?: clampedIndex) == index
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clickable {
                                scope.launch { listState.animateScrollToItem(index) }
                                if (number != latestValue) {
                                    latestOnValueChange(number)
                                }
                            },
                    ) {
                        Text(
                            text = number.toString(),
                            style = when {
                                isSelected && compact -> MaterialTheme.typography.titleLarge
                                isSelected -> MaterialTheme.typography.headlineMedium
                                compact -> MaterialTheme.typography.bodyMedium
                                else -> MaterialTheme.typography.titleMedium
                            },
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.alpha(if (isSelected) 1f else 0.45f),
                        )
                    }
                }
            }
        }
    }
}
