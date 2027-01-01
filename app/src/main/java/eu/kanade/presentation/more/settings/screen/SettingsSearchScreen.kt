package eu.kanade.presentation.more.settings.screen

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import eu.kanade.presentation.components.UpIcon
import eu.kanade.presentation.more.settings.Preference
import kotlinx.coroutines.flow.collectLatest
import mihon.core.navigation.LocalBackButtonVisibility
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.GroupRow
import tachiyomi.presentation.core.components.filledActionColors
import tachiyomi.presentation.core.components.groupPosition
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.theme.screenBackground
import tachiyomi.presentation.core.util.runOnEnterKeyPressed

@Composable
fun SettingsSearchScreen() {
    val navigator = LocalNavigator.current
    val softKeyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    // Hide keyboard on change screen
    DisposableEffect(Unit) {
        onDispose {
            softKeyboardController?.hide()
        }
    }

    // Hide keyboard on outside text field is touched
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    // Request text field focus on launch
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }

    val textFieldState = rememberTextFieldState()
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.screenBackground,
                    ),
                    navigationIcon = {
                        if (LocalBackButtonVisibility.current) {
                            FilledIconButton(
                                onClick = navigator::pop,
                                modifier = Modifier.padding(start = 8.dp, end = 4.dp),
                                colors = filledActionColors(),
                            ) {
                                UpIcon()
                            }
                        }
                    },
                    title = {
                        BasicTextField(
                            state = textFieldState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .runOnEnterKeyPressed(action = focusManager::clearFocus),
                            textStyle = MaterialTheme.typography.bodyLarge
                                .copy(color = MaterialTheme.colorScheme.onSurface),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            onKeyboardAction = { focusManager.clearFocus() },
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorator = {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (textFieldState.text.isEmpty()) {
                                        Text(
                                            text = stringResource(MR.strings.action_search_settings),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyLarge,
                                        )
                                    }
                                    it()
                                }
                            },
                        )
                    },
                    actions = {
                        if (textFieldState.text.isNotEmpty()) {
                            IconButton(onClick = { textFieldState.clearText() }) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                )
            }
        },
    ) { contentPadding ->
        SearchResult(
            searchKey = { textFieldState.text.toString() },
            listState = listState,
            contentPadding = contentPadding,
        ) { result ->
            SearchableSettings.highlightKey = result.highlightKey
            navigator.replace(result.route)
        }
    }
}

@Composable
private fun SearchResult(
    searchKey: () -> String,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    onItemClick: (SearchResultItem) -> Unit,
) {
    val index = getIndex()
    // The query is read here rather than in composition, so typing doesn't rebuild the index on every key
    val result by produceState<List<SearchResultItem>?>(initialValue = null, index) {
        snapshotFlow(searchKey).collectLatest { searchKey ->
            value = if (searchKey.isEmpty()) null else search(index, searchKey)
        }
    }

    Crossfade(
        targetState = result,
        label = "results",
    ) {
        when {
            it == null -> {}
            it.isEmpty() -> {
                EmptyScreen(stringResource(MR.strings.no_results_found))
            }
            else -> {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = contentPadding,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    itemsIndexed(items = it) { index, item ->
                        GroupRow(
                            position = groupPosition(index, it.size),
                            onClick = { onItemClick(item) },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                )
                                Text(
                                    text = item.breadcrumbs,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun search(index: List<SettingsData>, searchKey: String): List<SearchResultItem> {
    return index.asSequence()
        .flatMap { settingsData ->
            fun result(title: String, categoryTitle: String?) = SearchResultItem(
                route = settingsData.route,
                title = title,
                breadcrumbs = getLocalizedBreadcrumb(
                    path = settingsData.title,
                    node = categoryTitle,
                ),
                highlightKey = title,
            )

            fun Preference.PreferenceItem<*, *>.matches(): Boolean {
                // Don't show info preference
                if (this is Preference.PreferenceItem.InfoPreference) return false
                val inTitle = title.contains(searchKey, true)
                val inSummary = subtitle?.contains(searchKey, true) ?: false
                return inTitle || inSummary
            }

            settingsData.contents.asSequence()
                // Only search from enabled prefs and one with valid title
                .filter { it.visible && it.title.isNotBlank() }
                .flatMap { p ->
                    when (p) {
                        is Preference.PreferenceGroup -> {
                            // A matching heading leads to the group itself, not to one of its items
                            val heading = if (p.title.contains(searchKey, true)) {
                                sequenceOf(result(p.title, null))
                            } else {
                                emptySequence()
                            }
                            val items = p.preferenceItems.asSequence()
                                .filter { it.visible && it.title.isNotBlank() && it.matches() }
                                .map { result(it.title, p.title) }
                            heading + items
                        }
                        is Preference.PreferenceItem<*, *> -> {
                            if (p.matches()) sequenceOf(result(p.title, null)) else emptySequence()
                        }
                    }
                }
        }
        .take(10) // Just take top 10 result for quicker result
        .toList()
}

@Composable
@NonRestartableComposable
private fun getIndex() = settingScreens
    .map { route ->
        SettingsData(
            title = stringResource(route.getTitleRes()),
            route = route,
            contents = route.getPreferences(),
        )
    }

private fun getLocalizedBreadcrumb(path: String, node: String?): String {
    return if (node == null) {
        path
    } else {
        "$path > $node"
    }
}

private val settingScreens = listOf(
    SettingsAppearanceScreen,
    SettingsLibraryScreen,
    SettingsReaderScreen,
    SettingsDownloadScreen,
    SettingsTrackingScreen,
    SettingsBrowseScreen,
    SettingsDataScreen,
    SettingsSecurityScreen,
    SettingsAdvancedScreen,
)

private data class SettingsData(
    val title: String,
    val route: NavKey,
    val contents: List<Preference>,
)

private data class SearchResultItem(
    val route: NavKey,
    val title: String,
    val breadcrumbs: String,
    val highlightKey: String,
)
