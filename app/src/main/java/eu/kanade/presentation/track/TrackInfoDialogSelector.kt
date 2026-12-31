package eu.kanade.presentation.track

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TimeScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ConnectedButtonRow
import tachiyomi.presentation.core.components.RadioItem
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.SettingsItemGroup
import tachiyomi.presentation.core.components.SettingsItemsPaddings
import tachiyomi.presentation.core.components.SheetActions
import tachiyomi.presentation.core.components.SheetButton
import tachiyomi.presentation.core.components.SheetButtonDefaults
import tachiyomi.presentation.core.components.SheetTitle
import tachiyomi.presentation.core.components.WheelNumberPicker
import tachiyomi.presentation.core.components.WheelTextPicker
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TrackStatusSelector(
    selection: Long,
    onSelectionChange: (Long) -> Unit,
    selections: Map<Long, StringResource?>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.status),
        content = {
            val state = rememberLazyListState()
            ScrollbarLazyColumn(state = state) {
                item {
                    SettingsItemGroup {
                        selections.forEach { (key, value) ->
                            RadioItem(
                                label = value?.let { stringResource(it) } ?: "",
                                selected = selection == key,
                                onClick = { onSelectionChange(key) },
                            )
                        }
                    }
                }
            }
            if (state.canScrollBackward) HorizontalDivider(modifier = Modifier.align(Alignment.TopCenter))
            if (state.canScrollForward) HorizontalDivider(modifier = Modifier.align(Alignment.BottomCenter))
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

private val WheelSize = DpSize(200.dp, 168.dp)

@Composable
private fun WheelBackground(size: DpSize) {
    Surface(
        modifier = Modifier.size(size.width, size.height / 3),
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.secondaryContainer,
        content = {},
    )
}

@Composable
fun TrackChapterSelector(
    selection: Int,
    onSelectionChange: (Int) -> Unit,
    range: Iterable<Int>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.chapters),
        content = {
            WheelNumberPicker(
                size = WheelSize,
                textStyle = MaterialTheme.typography.headlineSmall,
                backgroundContent = { WheelBackground(it) },
                items = range.toList(),
                modifier = Modifier.align(Alignment.Center),
                startIndex = selection,
                onSelectionChanged = { onSelectionChange(it) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackScoreSelector(
    selection: String,
    onSelectionChange: (String) -> Unit,
    selections: List<String>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.score),
        content = {
            WheelTextPicker(
                size = WheelSize,
                textStyle = MaterialTheme.typography.headlineSmall,
                backgroundContent = { WheelBackground(it) },
                items = selections,
                modifier = Modifier.align(Alignment.Center),
                startIndex = selections.indexOf(selection).takeIf { it > 0 } ?: (selections.size / 2),
                onSelectionChanged = { onSelectionChange(selections[it]) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackDateSelector(
    title: String,
    datePickerState: DatePickerState,
    timePickerState: TimePickerState?,
    formattedDate: String,
    formattedTime: String,
    canConfirm: Boolean,
    onConfirm: () -> Unit,
    onRemove: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    var showsTime by rememberSaveable { mutableStateOf(false) }
    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
        SheetTitle(text = title)

        if (timePickerState != null) {
            ConnectedButtonRow(
                labels = listOf(formattedDate, formattedTime),
                selectedIndex = if (showsTime) 1 else 0,
                onSelect = { showsTime = it == 1 },
                modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
                isError = { it == 1 && !canConfirm },
            )
        }
        AnimatedContent(
            targetState = timePickerState?.takeIf { showsTime },
            modifier = Modifier.weight(1f, fill = false),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentAlignment = Alignment.TopCenter,
        ) { shownTimePickerState ->
            if (shownTimePickerState != null) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (maxHeight >= ClockHeight) {
                        TimePicker(
                            state = shownTimePickerState,
                            layoutType = TimePickerLayoutType.Vertical,
                        )
                    } else {
                        TimeScroll(
                            state = shownTimePickerState,
                            shapes = TimePickerDefaults.shapes(),
                        )
                    }
                }
            } else {
                DatePicker(
                    state = datePickerState,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    title = null,
                    headline = null,
                    showModeToggle = false,
                    colors = DatePickerDefaults.colors(containerColor = Color.Transparent),
                )
            }
        }

        SheetActions {
            if (onRemove != null) {
                SheetButton(
                    text = stringResource(MR.strings.action_remove),
                    onClick = onRemove,
                    colors = SheetButtonDefaults.textErrorColors(),
                )
            }
            SheetButton(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
                colors = SheetButtonDefaults.tonalColors(),
            )
            SheetButton(
                text = stringResource(MR.strings.action_ok),
                onClick = onConfirm,
                enabled = canConfirm,
            )
        }
    }
}

private val ClockHeight = 396.dp

@Composable
private fun BaseSelector(
    title: String,
    content: @Composable BoxScope.() -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
        SheetTitle(text = title)

        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth(),
            content = content,
        )

        SheetActions {
            SheetButton(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
                colors = SheetButtonDefaults.tonalColors(),
            )
            SheetButton(
                text = stringResource(MR.strings.action_ok),
                onClick = onConfirm,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackStatusSelectorPreviews() {
    TachiyomiPreviewTheme {
        Surface {
            TrackStatusSelector(
                selection = 1,
                onSelectionChange = {},
                selections = mapOf(
                    // Anilist values
                    1L to MR.strings.reading,
                    2L to MR.strings.plan_to_read,
                    3L to MR.strings.completed,
                    4L to MR.strings.on_hold,
                    5L to MR.strings.dropped,
                    6L to MR.strings.repeating,
                ),
                onConfirm = {},
                onDismissRequest = {},
            )
        }
    }
}
