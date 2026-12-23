/*
 *  This file is part of Track & Graph
 *
 *  Track & Graph is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Track & Graph is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Track & Graph.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.samco.trackandgraph.group

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.samco.trackandgraph.R
import com.samco.trackandgraph.data.database.dto.DataType
import com.samco.trackandgraph.data.database.dto.DisplayTracker
import com.samco.trackandgraph.helpers.LocalSingleColumnLayout
import com.samco.trackandgraph.helpers.formatTimeDuration
import com.samco.trackandgraph.helpers.readableColorOn
import com.samco.trackandgraph.ui.theming.TnGComposeTheme
import com.samco.trackandgraph.ui.theming.tngColors
import com.samco.trackandgraph.ui.ui.buttonSize
import com.samco.trackandgraph.ui.ui.cardBorderWidth
import com.samco.trackandgraph.ui.ui.cardElevation
import com.samco.trackandgraph.ui.ui.cardMarginSmall
import com.samco.trackandgraph.ui.ui.cardPadding
import com.samco.trackandgraph.ui.ui.dialogInputSpacing
import com.samco.trackandgraph.ui.ui.halfDialogInputSpacing
import com.samco.trackandgraph.ui.ui.inputSpacingLarge
import kotlinx.coroutines.delay
import org.threeten.bp.Duration
import org.threeten.bp.Instant
import org.threeten.bp.OffsetDateTime

internal val minTrackerCardHeight = 160.dp

private val compactTimerButtonSize = 42.dp
private val compactTimerIconSize = 22.dp
private val compactAddButtonSize = 48.dp
private val compactAddIconSize = 26.dp
private val compactMenuButtonSize = 40.dp
private val compactMenuIconSize = 22.dp
private val compactSymlinkIconSize = 18.dp

data class TrackerContextMenuCallbacks(
    val onEdit: (DisplayTracker) -> Unit = {},
    val onDelete: (DisplayTracker) -> Unit = {},
    val onMoveTo: (DisplayTracker) -> Unit = {},
    val onDescription: (DisplayTracker) -> Unit = {},
    val onSymlinks: (DisplayTracker) -> Unit = {},
)

@Composable
fun Tracker(
    modifier: Modifier = Modifier,
    isElevated: Boolean = false,
    tracker: DisplayTracker,
    onClick: ((DisplayTracker) -> Unit)? = null,
    onAdd: ((DisplayTracker, useDefault: Boolean) -> Unit)? = null,
    onPlayTimer: ((DisplayTracker) -> Unit)? = null,
    onStopTimer: ((DisplayTracker) -> Unit)? = null,
    contextMenuCallbacks: TrackerContextMenuCallbacks? = null,
    compactLayout: Boolean = LocalSingleColumnLayout.current,
) {
    var showContextMenu by remember { mutableStateOf(false) }
    var timerText by remember(tracker.timerStartInstant) {
        mutableStateOf(
            tracker.timerStartInstant?.let {
                formatTimeDuration(Duration.between(it, Instant.now()).seconds)
            } ?: ""
        )
    }

    val context = LocalContext.current
    val noDataText = stringResource(R.string.no_data)
    var timeSinceLastText by remember(tracker.timestamp) {
        mutableStateOf(
            tracker.timestamp
                ?.let { formatRelativeTimeSpan(context, it, Duration.ZERO) }
                ?: noDataText
        )
    }

    // Timer update effect for DURATION trackers
    LaunchedEffect(tracker.timerStartInstant, tracker.dataType) {
        while (tracker.dataType == DataType.DURATION && tracker.timerStartInstant != null) {
            val duration = Duration.between(tracker.timerStartInstant, Instant.now())
            timerText = formatTimeDuration(duration.seconds)
            delay(1000) // Update every second
        }
    }

    val previewMode = LocalInspectionMode.current
    // Last tracked time stamp update effect
    LaunchedEffect(tracker.timestamp) {
        val timestamp = tracker.timestamp
        while (true) {
            if (timestamp == null) {
                timeSinceLastText = noDataText
            } else {
                val duration = if (previewMode) Duration.ZERO else Duration.between(
                    timestamp.toInstant(),
                    Instant.now()
                )
                timeSinceLastText = formatRelativeTimeSpan(context, timestamp, duration)
            }
            delay(1000) // Update every second
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .testTag("trackerCard")
                .fillMaxWidth()
                .padding(cardMarginSmall),
            shadowElevation = if (isElevated) cardElevation * 3 else cardElevation,
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(cardBorderWidth, MaterialTheme.tngColors.outlineVariant),
        ) {
            if (compactLayout) {
                CompactTrackerContent(
                    tracker = tracker,
                    timerText = timerText,
                    timeSinceLastText = timeSinceLastText,
                    onClick = onClick?.let { click -> { click(tracker) } },
                    onAdd = onAdd,
                    onPlayTimer = onPlayTimer,
                    onStopTimer = onStopTimer,
                    contextMenuCallbacks = contextMenuCallbacks,
                    showContextMenu = showContextMenu,
                    onShowContextMenu = { showContextMenu = it },
                )
            } else {
                ClassicTrackerContent(
                    tracker = tracker,
                    timerText = timerText,
                    timeSinceLastText = timeSinceLastText,
                    onClick = onClick,
                    onAdd = onAdd,
                    onPlayTimer = onPlayTimer,
                    onStopTimer = onStopTimer,
                    contextMenuCallbacks = contextMenuCallbacks,
                    showContextMenu = showContextMenu,
                    onShowContextMenu = { showContextMenu = it },
                )
            }
        }
    }
}

@Composable
private fun CompactTrackerContent(
    tracker: DisplayTracker,
    timerText: String,
    timeSinceLastText: String,
    onClick: (() -> Unit)?,
    onAdd: ((DisplayTracker, Boolean) -> Unit)?,
    onPlayTimer: ((DisplayTracker) -> Unit)?,
    onStopTimer: ((DisplayTracker) -> Unit)?,
    contextMenuCallbacks: TrackerContextMenuCallbacks?,
    showContextMenu: Boolean,
    onShowContextMenu: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
            .padding(
                start = inputSpacingLarge,
                end = cardPadding,
                top = cardPadding + halfDialogInputSpacing,
                bottom = cardPadding + halfDialogInputSpacing,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(cardPadding),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(halfDialogInputSpacing),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!tracker.unique) {
                    SymlinkIcon(modifier = Modifier.size(compactSymlinkIconSize))
                    Spacer(modifier = Modifier.width(halfDialogInputSpacing))
                }
                Text(
                    text = tracker.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }

            val isTimerRunning = tracker.dataType == DataType.DURATION && tracker.timerStartInstant != null
            val capsuleColor = if (isTimerRunning) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
            val capsuleTextColor = if (isTimerRunning) {
                readableColorOn(capsuleColor, MaterialTheme.colorScheme.onErrorContainer)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = CircleShape,
                color = capsuleColor,
                border = BorderStroke(cardBorderWidth, MaterialTheme.tngColors.outlineVariant),
            ) {
                Text(
                    text = if (isTimerRunning) timerText else timeSinceLastText,
                    modifier = Modifier.padding(
                        horizontal = cardPadding,
                        vertical = halfDialogInputSpacing,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = capsuleTextColor,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(halfDialogInputSpacing),
        ) {
            val isRunning = tracker.timerStartInstant != null
            val timerClick = if (isRunning) onStopTimer else onPlayTimer
            if (tracker.dataType == DataType.DURATION && timerClick != null) {
                val timerButtonBg = if (isRunning) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
                val timerIconTint = if (isRunning) {
                    readableColorOn(timerButtonBg, MaterialTheme.colorScheme.onError)
                } else {
                    MaterialTheme.tngColors.goodColor
                }
                Surface(
                    modifier = Modifier.size(compactTimerButtonSize),
                    shape = CircleShape,
                    color = timerButtonBg,
                    onClick = { timerClick(tracker) },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        Icon(
                            painter = painterResource(
                                if (isRunning) R.drawable.ic_stop_timer else R.drawable.ic_play_timer
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(compactTimerIconSize),
                            tint = timerIconTint,
                        )
                    }
                }
            }

            if (onAdd != null) {
                // Bounded ripple inside the solid circular button; card body handles detail navigation
                Box(
                    modifier = Modifier
                        .size(compactAddButtonSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .combinedClickable(
                            onClick = { onAdd(tracker, tracker.hasDefaultValue) },
                            onLongClick = { onAdd(tracker, false) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val addButtonBg = MaterialTheme.colorScheme.primary
                    Icon(
                        painter = painterResource(R.drawable.ic_add_record),
                        contentDescription = stringResource(R.string.add_data_point_button_content_description),
                        modifier = Modifier.size(compactAddIconSize),
                        tint = readableColorOn(addButtonBg, MaterialTheme.colorScheme.onPrimary, minContrast = 3.5f),
                    )
                }
            }

            if (contextMenuCallbacks != null) {
                TrackerMenuButton(
                    showContextMenu = showContextMenu,
                    onShowContextMenu = onShowContextMenu,
                    tracker = tracker,
                    callbacks = contextMenuCallbacks,
                    size = compactMenuButtonSize,
                    iconSize = compactMenuIconSize,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ClassicTrackerContent(
    tracker: DisplayTracker,
    timerText: String,
    timeSinceLastText: String,
    onClick: ((DisplayTracker) -> Unit)?,
    onAdd: ((DisplayTracker, Boolean) -> Unit)?,
    onPlayTimer: ((DisplayTracker) -> Unit)?,
    onStopTimer: ((DisplayTracker) -> Unit)?,
    contextMenuCallbacks: TrackerContextMenuCallbacks?,
    showContextMenu: Boolean,
    onShowContextMenu: (Boolean) -> Unit,
) {
    Box {
        if (!tracker.unique) {
            SymlinkIcon(modifier = Modifier.align(Alignment.TopStart))
        }

        Column(
            modifier = Modifier
                .requiredHeightIn(min = minTrackerCardHeight)
                .fillMaxWidth()
                .let { m ->
                    if (onClick != null) m.clickable { onClick(tracker) } else m
                },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (contextMenuCallbacks != null) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TrackerMenuButton(
                            showContextMenu = showContextMenu,
                            onShowContextMenu = onShowContextMenu,
                            tracker = tracker,
                            callbacks = contextMenuCallbacks,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(buttonSize))
                }

                TrackerNameText(trackerName = tracker.name)

                TrackerDateTimeArea(
                    tracker = tracker,
                    timerText = timerText,
                    timeSinceLastText = timeSinceLastText
                )
            }

            TrackerButtonsArea(
                tracker = tracker,
                onPlayTimer = onPlayTimer,
                onStopTimer = onStopTimer,
                onAdd = onAdd
            )
        }
    }
}

@Composable
fun LoadingTracker(
    modifier: Modifier = Modifier,
    name: String,
    onClick: (() -> Unit)? = null,
    compactLayout: Boolean = LocalSingleColumnLayout.current,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(cardMarginSmall),
        shadowElevation = cardElevation,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(cardBorderWidth, MaterialTheme.tngColors.outlineVariant),
    ) {
        if (compactLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
                    .padding(
                        horizontal = inputSpacingLarge,
                        vertical = inputSpacingLarge,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(dialogInputSpacing))
                CircularProgressIndicator(modifier = Modifier.size(buttonSize / 2))
            }
        } else {
            Column(
                modifier = Modifier
                    .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
                    .requiredHeightIn(min = minTrackerCardHeight)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.size(buttonSize))
                    TrackerNameText(trackerName = name)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonSize),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(buttonSize / 2))
                }
            }
        }
    }
}

@Composable
private fun TrackerMenuButton(
    modifier: Modifier = Modifier,
    showContextMenu: Boolean,
    onShowContextMenu: (Boolean) -> Unit,
    tracker: DisplayTracker,
    callbacks: TrackerContextMenuCallbacks,
    size: Dp = buttonSize,
    iconSize: Dp = 24.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Box(
        modifier = modifier.size(size)
    ) {
        IconButton(
            modifier = Modifier.size(size),
            onClick = { onShowContextMenu(true) },
        ) {
            Icon(
                painterResource(R.drawable.list_menu_icon),
                contentDescription = stringResource(R.string.tracked_data_menu_button_content_description),
                modifier = Modifier.size(iconSize),
                tint = tint,
            )
        }

        // Context menu
        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { onShowContextMenu(false) }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.edit)) },
                onClick = {
                    onShowContextMenu(false)
                    callbacks.onEdit(tracker)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete)) },
                onClick = {
                    onShowContextMenu(false)
                    callbacks.onDelete(tracker)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.move_to)) },
                onClick = {
                    onShowContextMenu(false)
                    callbacks.onMoveTo(tracker)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.description)) },
                onClick = {
                    onShowContextMenu(false)
                    callbacks.onDescription(tracker)
                }
            )
            if (!tracker.unique) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.symlinks)) },
                    onClick = {
                        onShowContextMenu(false)
                        callbacks.onSymlinks(tracker)
                    }
                )
            }
        }
    }
}

@Composable
private fun TrackerNameText(
    trackerName: String
) {
    Text(
        text = trackerName,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = inputSpacingLarge),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        maxLines = 10,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun TrackerDateTimeArea(
    tracker: DisplayTracker,
    timerText: String,
    timeSinceLastText: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(MaterialTheme.typography.headlineSmall.lineHeight.value.dp)
            .padding(horizontal = inputSpacingLarge),
        contentAlignment = Alignment.Center
    ) {
        if (tracker.dataType == DataType.DURATION && tracker.timerStartInstant != null) {
            Text(
                text = timerText,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1
            )
        } else {
            Text(
                text = timeSinceLastText,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrackerButtonsArea(
    tracker: DisplayTracker,
    onPlayTimer: ((DisplayTracker) -> Unit)?,
    onStopTimer: ((DisplayTracker) -> Unit)?,
    onAdd: ((DisplayTracker, Boolean) -> Unit)?,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(buttonSize)
    ) {
        // Timer control buttons (for DURATION trackers)
        val isRunning = tracker.timerStartInstant != null
        val timerClick = if (isRunning) onStopTimer else onPlayTimer
        if (tracker.dataType == DataType.DURATION && timerClick != null) {
            IconButton(
                modifier = Modifier
                    .size(buttonSize)
                    .align(Alignment.BottomCenter),
                onClick = { timerClick(tracker) },
            ) {
                Icon(
                    painter =
                        if (isRunning) painterResource(R.drawable.ic_stop_timer)
                        else painterResource(R.drawable.ic_play_timer),
                    contentDescription = null,
                    tint = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.tngColors.goodColor
                )
            }
        }

        if (onAdd != null) {
            Icon(
                painterResource(R.drawable.ic_add_record),
                contentDescription = stringResource(R.string.add_data_point_button_content_description),
                modifier = Modifier
                    .size(buttonSize)
                    .align(Alignment.BottomEnd)
                    .combinedClickable(
                        onClick = { onAdd(tracker, tracker.hasDefaultValue) },
                        onLongClick = { onAdd(tracker, false) }
                    ),
                tint = if (tracker.hasDefaultValue) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatRelativeTimeSpan(
    context: Context,
    dateTime: OffsetDateTime,
    duration: Duration,
): String {
    //There's a special case here where the time since is less than a day and more than an hour ago
    //because DateUtils.getRelativeTimeSpanString() will not mention how many minutes ago it was. So
    //it would just say 1 hour ago even if it was 1 hour and 59 minutes ago.
    //DateUtils.getRelativeTimeSpanString() still does most of the logic though for the various
    //edge cases and across locales
    return if (!duration.isNegative && duration.toDays() < 1 && duration.toMinutes() > 60) {
        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60
        context.getString(R.string.hours_and_minutes_ago, hours, minutes)
    } else DateUtils.getRelativeTimeSpanString(dateTime.toInstant().toEpochMilli()).toString()
}

@Preview(showBackground = true, heightDp = 760)
@Composable
fun TrackerPreview() {
    TnGComposeTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Tracker with default value (quick add)
            Tracker(
                tracker = DisplayTracker(
                    id = 4,
                    name = "Water Intake",
                    description = "",
                    dataType = DataType.CONTINUOUS,
                    hasDefaultValue = true,
                    defaultValue = 1.0,
                    defaultLabel = "Glass",
                    featureId = 4,
                    timestamp = null,
                    timerStartInstant = null,
                    unique = true,
                ),
                onClick = {},
                onAdd = { _, _ -> },
                onPlayTimer = {},
                onStopTimer = {},
                contextMenuCallbacks = TrackerContextMenuCallbacks(),
            )

            // Regular tracker with data
            Tracker(
                tracker = DisplayTracker(
                    id = 1,
                    name = "Daily Exercise",
                    description = "",
                    dataType = DataType.CONTINUOUS,
                    hasDefaultValue = false,
                    defaultValue = 0.0,
                    defaultLabel = "",
                    featureId = 1,
                    timestamp = OffsetDateTime.parse("2024-01-15T10:30:00+01:00"),
                    timerStartInstant = null,
                    unique = true,
                ),
                onClick = {},
                onAdd = { _, _ -> },
                onPlayTimer = {},
                onStopTimer = {},
                contextMenuCallbacks = TrackerContextMenuCallbacks(),
            )

            // Duration tracker with running timer
            Tracker(
                tracker = DisplayTracker(
                    id = 2,
                    name = "Work Session",
                    description = "",
                    dataType = DataType.DURATION,
                    hasDefaultValue = false,
                    defaultValue = 0.0,
                    defaultLabel = "",
                    featureId = 2,
                    timestamp = null,
                    timerStartInstant = Instant.parse("2025-07-15T10:30:00.00Z").minusSeconds(125),
                    unique = true,
                ),
                onClick = {},
                onAdd = { _, _ -> },
                onPlayTimer = {},
                onStopTimer = {},
                contextMenuCallbacks = TrackerContextMenuCallbacks(),
            )

            // Duration tracker with stopped timer
            Tracker(
                tracker = DisplayTracker(
                    id = 3,
                    name = "Sleep Tracking",
                    description = "",
                    dataType = DataType.DURATION,
                    hasDefaultValue = false,
                    defaultValue = 0.0,
                    defaultLabel = "",
                    featureId = 3,
                    timestamp = OffsetDateTime.parse("2024-01-15T02:30:00+01:00"),
                    timerStartInstant = null,
                    unique = true,
                ),
                onClick = {},
                onAdd = { _, _ -> },
                onPlayTimer = {},
                onStopTimer = {},
                contextMenuCallbacks = TrackerContextMenuCallbacks(),
            )

            LoadingTracker(
                name = "Loading Tracker"
            )

        }
    }
}
