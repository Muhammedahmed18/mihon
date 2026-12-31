package eu.kanade.presentation.reader.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import eu.kanade.tachiyomi.util.system.hasDisplayCutout
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SettingsItemGroup
import tachiyomi.presentation.core.components.SettingsToggleRow
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.SwitchItem
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

private val themes = listOf(
    MR.strings.black_background to 1,
    MR.strings.gray_background to 2,
    MR.strings.white_background to 0,
    MR.strings.automatic_background to 3,
)

private val flashColors = listOf(
    MR.strings.pref_flash_style_black to ReaderPreferences.FlashColor.BLACK,
    MR.strings.pref_flash_style_white to ReaderPreferences.FlashColor.WHITE,
    MR.strings.pref_flash_style_white_black to ReaderPreferences.FlashColor.WHITE_BLACK,
)

@Composable
internal fun ColumnScope.GeneralPage(viewModel: ReaderSettingsViewModel) {
    val readerTheme by viewModel.preferences.readerTheme.collectAsState()

    val flashPageState by viewModel.preferences.flashOnPageChange.collectAsState()

    val flashMillisPref = viewModel.preferences.flashDurationMillis
    val flashMillis by flashMillisPref.collectAsState()

    val flashIntervalPref = viewModel.preferences.flashPageInterval
    val flashInterval by flashIntervalPref.collectAsState()

    val flashColorPref = viewModel.preferences.flashColor
    val flashColor by flashColorPref.collectAsState()

    SettingsToggleRow(
        labelRes = MR.strings.pref_reader_theme,
        options = themes,
        isSelected = { (_, value) -> readerTheme == value },
        onClick = { (_, value) -> viewModel.preferences.readerTheme.set(value) },
        optionLabel = { (labelRes) -> stringResource(labelRes) },
    )

    SettingsItemGroup {
        SwitchItem(
            label = stringResource(MR.strings.pref_show_page_number),
            pref = viewModel.preferences.showPageNumber,
        )
    }

    val verticalNavigatorModes by viewModel.preferences.verticalNavigator.collectAsState()

    SettingsToggleRow(
        labelRes = MR.strings.pref_vertical_navigator,
        options = ReadingMode.entries.filter { it != ReadingMode.DEFAULT },
        isSelected = { verticalNavigatorModes.contains(it) },
        onClick = {
            val newModes = if (verticalNavigatorModes.contains(it)) {
                verticalNavigatorModes - it
            } else {
                verticalNavigatorModes + it
            }
            viewModel.preferences.verticalNavigator.set(newModes)
        },
        optionLabel = { stringResource(it.stringRes) },
        multiple = true,
    )

    val isFullscreen by viewModel.preferences.fullscreen.collectAsState()

    SettingsItemGroup {
        if (verticalNavigatorModes.isNotEmpty()) {
            val verticalNavigatorHeightPref = viewModel.preferences.verticalNavigatorHeight
            val verticalNavigatorHeight by verticalNavigatorHeightPref.collectAsState()

            SwitchItem(
                label = stringResource(MR.strings.pref_webtoon_vertical_navigator_on_left),
                pref = viewModel.preferences.verticalNavigatorOnLeft,
            )

            SliderItem(
                label = stringResource(MR.strings.pref_vertical_navigator_height),
                value = verticalNavigatorHeight,
                valueRange = 65..100,
                steps = 6,
                onChange = { verticalNavigatorHeightPref.set(it) },
            )
        }

        SwitchItem(
            label = stringResource(MR.strings.pref_fullscreen),
            pref = viewModel.preferences.fullscreen,
        )

        if (LocalActivity.current?.hasDisplayCutout() == true && isFullscreen) {
            SwitchItem(
                label = stringResource(MR.strings.pref_cutout_short),
                pref = viewModel.preferences.drawUnderCutout,
            )
        }

        SwitchItem(
            label = stringResource(MR.strings.pref_keep_screen_on),
            pref = viewModel.preferences.keepScreenOn,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_read_with_long_tap),
            pref = viewModel.preferences.readWithLongTap,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_always_show_chapter_transition),
            pref = viewModel.preferences.alwaysShowChapterTransition,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_page_transitions),
            pref = viewModel.preferences.pageTransitions,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_flash_page),
            pref = viewModel.preferences.flashOnPageChange,
        )
        if (flashPageState) {
            SliderItem(
                value = flashMillis / ReaderPreferences.MILLI_CONVERSION,
                valueRange = 1..15,
                label = stringResource(MR.strings.pref_flash_duration),
                valueString = stringResource(MR.strings.pref_flash_duration_summary, flashMillis),
                onChange = { flashMillisPref.set(it * ReaderPreferences.MILLI_CONVERSION) },
            )
            SliderItem(
                value = flashInterval,
                valueRange = 1..10,
                label = stringResource(MR.strings.pref_flash_page_interval),
                valueString = pluralStringResource(MR.plurals.pref_pages, flashInterval, flashInterval),
                onChange = {
                    flashIntervalPref.set(it)
                },
            )
        }
    }

    if (flashPageState) {
        SettingsToggleRow(
            labelRes = MR.strings.pref_flash_with,
            options = flashColors,
            isSelected = { (_, value) -> flashColor == value },
            onClick = { (_, value) -> flashColorPref.set(value) },
            optionLabel = { (labelRes) -> stringResource(labelRes) },
        )
    }
}
