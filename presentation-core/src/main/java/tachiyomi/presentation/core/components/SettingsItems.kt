package tachiyomi.presentation.core.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.flow.drop
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.CheckBoxOutlineBlank
import mihon.icons.materialsymbols.roundedfilled.CheckBox
import mihon.icons.materialsymbols.roundedfilled.DisabledByDefault
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.TriState
import tachiyomi.core.common.preference.toggle
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.Slider
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.secondaryItemAlpha

object SettingsItemsPaddings {
    val Horizontal = 16.dp
    val Vertical = 10.dp
}

/**
 * Rows that belong together, drawn as segments of one rounded container. Rows can come and go inside it, as only the
 * container knows where the outer corners are.
 *
 * @param isStart false if another group continues into this one from above
 * @param isEnd false if this group continues into another one below
 */
@Composable
fun SettingsItemGroup(
    modifier: Modifier = Modifier,
    isStart: Boolean = true,
    isEnd: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val outer = MaterialTheme.shapes.large
    val inner = MaterialTheme.shapes.extraSmall
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal)
            .padding(bottom = if (isEnd) MaterialTheme.padding.small else ListItemDefaults.SegmentedGap)
            .clip(
                outer.copy(
                    topStart = if (isStart) outer.topStart else inner.topStart,
                    topEnd = if (isStart) outer.topEnd else inner.topEnd,
                    bottomStart = if (isEnd) outer.bottomStart else inner.bottomStart,
                    bottomEnd = if (isEnd) outer.bottomEnd else inner.bottomEnd,
                ),
            ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        content = content,
    )
}

object SettingsItemDefaults {

    /** Every row uses the inner corners, as [SettingsItemGroup] rounds the outer ones. */
    @Composable
    fun shapes(): ListItemShapes {
        val shapes = ListItemDefaults.shapes()
        return shapes.copy(selectedShape = shapes.shape)
    }

    @Composable
    fun colors(): ListItemColors = colors(
        container = MaterialTheme.colorScheme.surfaceContainerHighest,
        content = MaterialTheme.colorScheme.onSurface,
        secondaryContent = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    @Composable
    fun selectedColors(): ListItemColors = colors(
        container = MaterialTheme.colorScheme.secondaryContainer,
        content = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    @Composable
    fun errorColors(): ListItemColors = colors(
        container = MaterialTheme.colorScheme.errorContainer,
        content = MaterialTheme.colorScheme.onErrorContainer,
    )

    @Composable
    private fun colors(container: Color, content: Color, secondaryContent: Color = content): ListItemColors {
        val disabledContent = MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        return ListItemDefaults.segmentedColors(
            containerColor = container,
            contentColor = content,
            leadingContentColor = secondaryContent,
            trailingContentColor = secondaryContent,
            supportingContentColor = secondaryContent,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = disabledContent,
            disabledLeadingContentColor = disabledContent,
            selectedContainerColor = container,
            selectedContentColor = content,
            selectedLeadingContentColor = secondaryContent,
            selectedTrailingContentColor = secondaryContent,
            selectedSupportingContentColor = secondaryContent,
        )
    }
}

/** Names a part of a sheet that holds several headings of its own. */
@Composable
fun SectionHeadingItem(labelRes: StringResource) {
    Text(
        text = stringResource(labelRes),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal + MaterialTheme.padding.extraSmall)
            .padding(top = MaterialTheme.padding.medium)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
fun HeadingItem(labelRes: StringResource) {
    HeadingItem(stringResource(labelRes))
}

@Composable
fun HeadingItem(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal + MaterialTheme.padding.extraSmall)
            .padding(top = 12.dp, bottom = MaterialTheme.padding.small)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
fun SortItem(label: String, sortDescending: Boolean?, onClick: () -> Unit) {
    val arrowIcon = when (sortDescending) {
        true -> MaterialSymbols.Rounded.ArrowDownward
        false -> MaterialSymbols.Rounded.ArrowUpward
        null -> null
    }

    BaseSortItem(
        label = label,
        icon = arrowIcon,
        onClick = onClick,
    )
}

@Composable
fun BaseSortItem(label: String, icon: ImageVector?, onClick: () -> Unit) {
    val selected = icon != null
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        trailingContent = icon?.let { { Icon(imageVector = it, contentDescription = null) } },
        colors = if (selected) SettingsItemDefaults.selectedColors() else SettingsItemDefaults.colors(),
    ) {
        Text(text = label)
    }
}

@Composable
fun SwitchItem(label: String, pref: Preference<Boolean>, supportingText: String? = null) {
    val checked by pref.collectAsState()
    SwitchItem(
        label = label,
        checked = checked,
        onClick = { pref.toggle() },
        supportingText = supportingText,
    )
}

@Composable
fun SwitchItem(label: String, checked: Boolean, supportingText: String? = null, onClick: () -> Unit) {
    SegmentedListItem(
        checked = checked,
        onCheckedChange = { onClick() },
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Switch },
        supportingContent = supportingText?.let { { Text(text = it) } },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
            )
        },
        colors = SettingsItemDefaults.colors(),
    ) {
        Text(text = label)
    }
}

@Composable
fun CheckboxItem(label: String, checked: Boolean, onClick: () -> Unit) {
    SegmentedListItem(
        checked = checked,
        onCheckedChange = { onClick() },
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
            )
        },
        colors = SettingsItemDefaults.colors(),
    ) {
        Text(text = label)
    }
}

@Composable
fun RadioItem(label: String, selected: Boolean, onClick: () -> Unit) {
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            RadioButton(
                selected = selected,
                onClick = null,
            )
        },
        colors = if (selected) SettingsItemDefaults.selectedColors() else SettingsItemDefaults.colors(),
    ) {
        Text(text = label)
    }
}

@Composable
fun SliderItem(
    value: Int,
    valueRange: IntProgression,
    label: String,
    onChange: (Int) -> Unit,
    steps: Int = with(valueRange) { (last - first) - 1 },
    valueString: String = value.toString(),
) {
    val haptic = LocalHapticFeedback.current
    SegmentedListItem(
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        supportingContent = {
            Slider(
                value = value,
                onValueChange = f@{
                    if (it == value) return@f
                    onChange(it)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                valueRange = valueRange,
                steps = steps,
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(SliderTrackHeight),
                        trackCornerSize = SliderTrackCornerSize,
                    )
                },
            )
        },
        colors = SettingsItemDefaults.colors(),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small)) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueString,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

private val SliderTrackHeight = 24.dp
private val SliderTrackCornerSize = 8.dp

@Composable
fun BaseSliderItem(
    value: Int,
    valueRange: IntProgression,
    title: String,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    steps: Int = with(valueRange) { (last - first) - 1 },
    valueString: String = value.toString(),
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    subtitleStyle: TextStyle = MaterialTheme.typography.bodySmall,
    pillColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = titleStyle,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = subtitleStyle,
                        modifier = Modifier.secondaryItemAlpha(),
                    )
                }
            }
            Pill(
                text = valueString,
                style = MaterialTheme.typography.bodyMedium,
                color = pillColor,
            )
        }
        Slider(
            value = value,
            onValueChange = f@{
                if (it == value) return@f
                onChange(it)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            valueRange = valueRange,
            steps = steps,
        )
    }
}

@Composable
@PreviewLightDark
fun SliderItemPreview() {
    MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        var value by remember { mutableIntStateOf(0) }
        Surface {
            BaseSliderItem(
                value = value,
                valueRange = 0..10,
                title = "Item per row",
                valueString = if (value == 0) "Auto" else value.toString(),
                onChange = { value = it },
                modifier = Modifier.padding(
                    horizontal = SettingsItemsPaddings.Horizontal,
                    vertical = SettingsItemsPaddings.Vertical,
                ),
            )
        }
    }
}

@Composable
fun SelectItem(
    label: String,
    options: Array<out Any?>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .padding(
                    horizontal = SettingsItemsPaddings.Horizontal,
                    vertical = SettingsItemsPaddings.Vertical,
                ),
            shape = MaterialTheme.shapes.large,
            label = { Text(text = label) },
            value = options.getOrNull(selectedIndex)?.toString().orEmpty(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded,
                )
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )

        ExposedDropdownMenu(
            modifier = Modifier.exposedDropdownSize(),
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(
                    text = { Text(text.toString()) },
                    onClick = {
                        onSelect(index)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
fun TriStateItem(
    label: String,
    state: TriState,
    enabled: Boolean = true,
    onClick: ((TriState) -> Unit)?,
) {
    SegmentedListItem(
        onClick = {
            when (state) {
                TriState.DISABLED -> onClick?.invoke(TriState.ENABLED_IS)
                TriState.ENABLED_IS -> onClick?.invoke(TriState.ENABLED_NOT)
                TriState.ENABLED_NOT -> onClick?.invoke(TriState.DISABLED)
            }
        },
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled && onClick != null,
        leadingContent = {
            Icon(
                imageVector = when (state) {
                    TriState.DISABLED -> MaterialSymbols.Rounded.CheckBoxOutlineBlank
                    TriState.ENABLED_IS -> MaterialSymbols.RoundedFilled.CheckBox
                    TriState.ENABLED_NOT -> MaterialSymbols.RoundedFilled.DisabledByDefault
                },
                contentDescription = null,
            )
        },
        colors = when (state) {
            TriState.DISABLED -> SettingsItemDefaults.colors()
            TriState.ENABLED_IS -> SettingsItemDefaults.selectedColors()
            TriState.ENABLED_NOT -> SettingsItemDefaults.errorColors()
        },
    ) {
        Text(text = label)
    }
}

@Composable
fun TextItem(label: String, initialValue: String, onChange: (String) -> Unit) {
    val state = rememberTextFieldState(initialValue)
    val currentOnChange by rememberUpdatedState(onChange)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .drop(1)
            .collect { currentOnChange(it) }
    }
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal, vertical = 4.dp),
        shape = MaterialTheme.shapes.large,
        label = { Text(text = label) },
        state = state,
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}

/**
 * Connected buttons to pick from [options], wrapping onto more lines when they don't fit.
 *
 * @param multiple whether several options can be selected at once
 */
@Composable
fun <T> SettingsToggleRow(
    labelRes: StringResource,
    options: List<T>,
    isSelected: (T) -> Boolean,
    onClick: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    multiple: Boolean = false,
) {
    Column(modifier = Modifier.padding(bottom = MaterialTheme.padding.small)) {
        HeadingItem(labelRes)
        FlowRow(
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            options.forEachIndexed { index, option ->
                val selected = isSelected(option)
                ToggleButton(
                    checked = selected,
                    onCheckedChange = { onClick(option) },
                    modifier = if (multiple) Modifier else Modifier.semantics { role = Role.RadioButton },
                    icon = if (multiple && selected) {
                        {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Check,
                                contentDescription = null,
                            )
                        }
                    } else {
                        null
                    },
                    shapes = connectedButtonShapes(index, options.size),
                    colors = sheetToggleButtonColors(),
                ) {
                    Text(text = optionLabel(option))
                }
            }
        }
    }
}

@Composable
fun SettingsIconGrid(modifier: Modifier = Modifier, content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(128.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
        modifier = modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
        content = content,
    )
}
