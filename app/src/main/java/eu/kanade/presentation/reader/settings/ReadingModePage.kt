package eu.kanade.presentation.reader.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import eu.kanade.domain.manga.model.readerOrientation
import eu.kanade.domain.manga.model.readingMode
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import eu.kanade.tachiyomi.ui.reader.viewer.webgpu.WebGpuViewerSettings
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SectionHeadingItem
import tachiyomi.presentation.core.components.SettingsItemGroup
import tachiyomi.presentation.core.components.SettingsToggleRow
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.SwitchItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.text.NumberFormat

@Composable
internal fun ColumnScope.ReadingModePage(viewModel: ReaderSettingsViewModel) {
    val isWebGpu by viewModel.isWebGpu.collectAsState()
    if (isWebGpu) {
        WebGpuViewerSettings(viewModel)
        return
    }

    SectionHeadingItem(MR.strings.pref_category_for_this_series)
    val manga by viewModel.mangaFlow.collectAsState()
    val readingMode = remember(manga) { ReadingMode.fromPreference(manga?.readingMode?.toInt()) }
    SettingsToggleRow(
        labelRes = MR.strings.pref_category_reading_mode,
        options = ReadingMode.entries,
        isSelected = { it == readingMode },
        onClick = { viewModel.setReadingMode(it) },
        optionLabel = { stringResource(it.stringRes) },
    )

    val orientation = remember(manga) { ReaderOrientation.fromPreference(manga?.readerOrientation?.toInt()) }
    SettingsToggleRow(
        labelRes = MR.strings.rotation_type,
        options = ReaderOrientation.entries,
        isSelected = { it == orientation },
        onClick = { viewModel.setOrientation(it) },
        optionLabel = { stringResource(it.stringRes) },
    )

    val resolvedReadingMode by viewModel.readingMode.collectAsState()
    if (resolvedReadingMode.type is ReadingMode.ViewerType.Webtoon) {
        WebtoonViewerSettings(viewModel)
    } else {
        PagerViewerSettings(viewModel)
    }
}

@Composable
private fun ColumnScope.PagerViewerSettings(viewModel: ReaderSettingsViewModel) {
    SectionHeadingItem(MR.strings.pager_viewer)

    val navigationModePager by viewModel.preferences.navigationModePager.collectAsState()
    val pagerNavInverted by viewModel.preferences.pagerNavInverted.collectAsState()
    TapZonesItems(
        selected = navigationModePager,
        onSelect = viewModel.preferences.navigationModePager::set,
        invertMode = pagerNavInverted,
        onSelectInvertMode = viewModel.preferences.pagerNavInverted::set,
    )

    val imageScaleType by viewModel.preferences.imageScaleType.collectAsState()
    SettingsToggleRow(
        labelRes = MR.strings.pref_image_scale_type,
        options = ReaderPreferences.ImageScaleType.indices.toList(),
        isSelected = { imageScaleType == it + 1 },
        onClick = { viewModel.preferences.imageScaleType.set(it + 1) },
        optionLabel = { stringResource(ReaderPreferences.ImageScaleType[it]) },
    )

    val zoomStart by viewModel.preferences.zoomStart.collectAsState()
    SettingsToggleRow(
        labelRes = MR.strings.pref_zoom_start,
        options = ReaderPreferences.ZoomStart.indices.toList(),
        isSelected = { zoomStart == it + 1 },
        onClick = { viewModel.preferences.zoomStart.set(it + 1) },
        optionLabel = { stringResource(ReaderPreferences.ZoomStart[it]) },
    )

    val dualPageSplitPaged by viewModel.preferences.dualPageSplitPaged.collectAsState()
    val dualPageRotateToFit by viewModel.preferences.dualPageRotateToFit.collectAsState()

    SettingsItemGroup {
        SwitchItem(
            label = stringResource(MR.strings.pref_crop_borders),
            pref = viewModel.preferences.cropBorders,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_landscape_zoom),
            pref = viewModel.preferences.landscapeZoom,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_navigate_pan),
            pref = viewModel.preferences.navigateToPan,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_dual_page_split),
            pref = viewModel.preferences.dualPageSplitPaged,
        )

        if (dualPageSplitPaged) {
            SwitchItem(
                label = stringResource(MR.strings.pref_dual_page_invert),
                pref = viewModel.preferences.dualPageInvertPaged,
            )
        }

        SwitchItem(
            label = stringResource(MR.strings.pref_page_rotate),
            pref = viewModel.preferences.dualPageRotateToFit,
        )

        if (dualPageRotateToFit) {
            SwitchItem(
                label = stringResource(MR.strings.pref_page_rotate_invert),
                pref = viewModel.preferences.dualPageRotateToFitInvert,
            )
        }
    }
}

@Composable
private fun ColumnScope.WebtoonViewerSettings(viewModel: ReaderSettingsViewModel) {
    val numberFormat = remember { NumberFormat.getPercentInstance() }

    SectionHeadingItem(MR.strings.webtoon_viewer)

    val navigationModeWebtoon by viewModel.preferences.navigationModeWebtoon.collectAsState()
    val webtoonNavInverted by viewModel.preferences.webtoonNavInverted.collectAsState()
    TapZonesItems(
        selected = navigationModeWebtoon,
        onSelect = viewModel.preferences.navigationModeWebtoon::set,
        invertMode = webtoonNavInverted,
        onSelectInvertMode = viewModel.preferences.webtoonNavInverted::set,
    )

    val webtoonSidePadding by viewModel.preferences.webtoonSidePadding.collectAsState()
    val dualPageSplitWebtoon by viewModel.preferences.dualPageSplitWebtoon.collectAsState()
    val dualPageRotateToFitWebtoon by viewModel.preferences.dualPageRotateToFitWebtoon.collectAsState()

    SettingsItemGroup {
        SliderItem(
            value = webtoonSidePadding,
            valueRange = ReaderPreferences.let { it.WEBTOON_PADDING_MIN..it.WEBTOON_PADDING_MAX },
            label = stringResource(MR.strings.pref_webtoon_side_padding),
            valueString = numberFormat.format(webtoonSidePadding / 100f),
            onChange = {
                viewModel.preferences.webtoonSidePadding.set(it)
            },
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_crop_borders),
            pref = viewModel.preferences.cropBordersWebtoon,
        )

        SwitchItem(
            label = stringResource(MR.strings.pref_dual_page_split),
            pref = viewModel.preferences.dualPageSplitWebtoon,
        )

        if (dualPageSplitWebtoon) {
            SwitchItem(
                label = stringResource(MR.strings.pref_dual_page_invert),
                pref = viewModel.preferences.dualPageInvertWebtoon,
            )
        }

        SwitchItem(
            label = stringResource(MR.strings.pref_page_rotate),
            pref = viewModel.preferences.dualPageRotateToFitWebtoon,
        )

        if (dualPageRotateToFitWebtoon) {
            SwitchItem(
                label = stringResource(MR.strings.pref_page_rotate_invert),
                pref = viewModel.preferences.dualPageRotateToFitInvertWebtoon,
            )
        }

        SwitchItem(
            label = stringResource(MR.strings.pref_double_tap_zoom),
            pref = viewModel.preferences.webtoonDoubleTapZoomEnabled,
        )
        SwitchItem(
            label = stringResource(MR.strings.pref_webtoon_disable_zoom_out),
            pref = viewModel.preferences.webtoonDisableZoomOut,
        )
    }
}

@Composable
internal fun TapZonesItems(
    selected: Int,
    onSelect: (Int) -> Unit,
    invertMode: ReaderPreferences.TappingInvertMode,
    onSelectInvertMode: (ReaderPreferences.TappingInvertMode) -> Unit,
) {
    SettingsToggleRow(
        labelRes = MR.strings.pref_viewer_nav,
        options = ReaderPreferences.TapZones.indices.toList(),
        isSelected = { selected == it },
        onClick = { onSelect(it) },
        optionLabel = { stringResource(ReaderPreferences.TapZones[it]) },
    )

    if (selected != 5) {
        SettingsToggleRow(
            labelRes = MR.strings.pref_read_with_tapping_inverted,
            options = ReaderPreferences.TappingInvertMode.entries,
            isSelected = { it == invertMode },
            onClick = { onSelectInvertMode(it) },
            optionLabel = { stringResource(it.titleRes) },
        )
    }
}
