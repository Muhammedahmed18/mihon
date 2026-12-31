package eu.kanade.tachiyomi.ui.browse.source.browse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.tachiyomi.source.model.Filter
import eu.kanade.tachiyomi.source.model.FilterList
import tachiyomi.core.common.preference.TriState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.CollapsibleBox
import tachiyomi.presentation.core.components.HeadingItem
import tachiyomi.presentation.core.components.SelectItem
import tachiyomi.presentation.core.components.SettingsItemGroup
import tachiyomi.presentation.core.components.SettingsItemsPaddings
import tachiyomi.presentation.core.components.SheetActions
import tachiyomi.presentation.core.components.SheetButton
import tachiyomi.presentation.core.components.SheetButtonDefaults
import tachiyomi.presentation.core.components.SheetTitle
import tachiyomi.presentation.core.components.SortItem
import tachiyomi.presentation.core.components.SwitchItem
import tachiyomi.presentation.core.components.TextItem
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SourceFilterDialog(
    onDismissRequest: () -> Unit,
    filters: FilterList,
    onReset: () -> Unit,
    onFilter: () -> Unit,
    onUpdate: (FilterList) -> Unit,
) {
    val updateFilters = { onUpdate(filters) }

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column {
            SheetTitle(text = stringResource(MR.strings.action_filter))

            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                itemsIndexed(filters) { index, filter ->
                    FilterItem(
                        filter = filter,
                        isStart = !filters.getOrNull(index - 1).isRow(),
                        isEnd = !filters.getOrNull(index + 1).isRow(),
                        onUpdate = updateFilters,
                    )
                }
            }

            SheetActions {
                SheetButton(
                    text = stringResource(MR.strings.action_reset),
                    onClick = onReset,
                    colors = SheetButtonDefaults.tonalColors(),
                )
                SheetButton(
                    text = stringResource(MR.strings.action_filter),
                    onClick = {
                        onFilter()
                        onDismissRequest()
                    },
                )
            }
        }
    }
}

/** Whether neighboring filters of this kind are drawn as one group. */
private fun Filter<*>?.isRow() = this is Filter.CheckBox || this is Filter.TriState

@Composable
private fun FilterItem(
    filter: Filter<*>,
    isStart: Boolean,
    isEnd: Boolean,
    onUpdate: () -> Unit,
) {
    when (filter) {
        is Filter.Header -> {
            HeadingItem(filter.name)
        }
        is Filter.Separator -> {
            HorizontalDivider(
                modifier = Modifier.padding(SettingsItemsPaddings.Horizontal, MaterialTheme.padding.small),
            )
        }
        is Filter.CheckBox -> {
            SettingsItemGroup(isStart = isStart, isEnd = isEnd) {
                SwitchItem(
                    label = filter.name,
                    checked = filter.state,
                ) {
                    filter.state = !filter.state
                    onUpdate()
                }
            }
        }
        is Filter.TriState -> {
            SettingsItemGroup(isStart = isStart, isEnd = isEnd) {
                TriStateItem(
                    label = filter.name,
                    state = filter.state.toTriStateFilter(),
                ) {
                    filter.state = filter.state.toTriStateFilter().next().toTriStateInt()
                    onUpdate()
                }
            }
        }
        is Filter.Text -> {
            key(filter) {
                TextItem(
                    label = filter.name,
                    initialValue = filter.state,
                ) {
                    filter.state = it
                    onUpdate()
                }
            }
        }
        is Filter.Select<*> -> {
            SelectItem(
                label = filter.name,
                options = filter.values,
                selectedIndex = filter.state,
            ) {
                filter.state = it
                onUpdate()
            }
        }
        is Filter.Sort -> {
            CollapsibleBox(
                heading = filter.name,
            ) {
                SettingsItemGroup(isStart = false) {
                    filter.values.forEachIndexed { index, item ->
                        val sortAscending = filter.state?.ascending
                            ?.takeIf { index == filter.state?.index }
                        SortItem(
                            label = item,
                            sortDescending = if (sortAscending != null) !sortAscending else null,
                            onClick = {
                                val ascending = if (index == filter.state?.index) {
                                    !filter.state!!.ascending
                                } else {
                                    filter.state?.ascending ?: true
                                }
                                filter.state = Filter.Sort.Selection(
                                    index = index,
                                    ascending = ascending,
                                )
                                onUpdate()
                            },
                        )
                    }
                }
            }
        }
        is Filter.Group<*> -> {
            CollapsibleBox(
                heading = filter.name,
            ) {
                Column {
                    val groupFilters = filter.state.filterIsInstance<Filter<*>>()
                    groupFilters.forEachIndexed { index, groupFilter ->
                        FilterItem(
                            filter = groupFilter,
                            isStart = index > 0 && !groupFilters[index - 1].isRow(),
                            isEnd = !groupFilters.getOrNull(index + 1).isRow(),
                            onUpdate = onUpdate,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.toTriStateFilter(): TriState {
    return when (this) {
        Filter.TriState.STATE_IGNORE -> TriState.DISABLED
        Filter.TriState.STATE_INCLUDE -> TriState.ENABLED_IS
        Filter.TriState.STATE_EXCLUDE -> TriState.ENABLED_NOT
        else -> TriState.DISABLED
    }
}

private fun TriState.toTriStateInt(): Int {
    return when (this) {
        TriState.DISABLED -> Filter.TriState.STATE_IGNORE
        TriState.ENABLED_IS -> Filter.TriState.STATE_INCLUDE
        TriState.ENABLED_NOT -> Filter.TriState.STATE_EXCLUDE
    }
}
