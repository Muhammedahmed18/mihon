package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.ThemeMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ConnectedButton
import tachiyomi.presentation.core.components.GroupPosition
import tachiyomi.presentation.core.components.LocalGroupPosition
import tachiyomi.presentation.core.i18n.stringResource

private val options = mapOf(
    ThemeMode.SYSTEM to MR.strings.theme_system,
    ThemeMode.LIGHT to MR.strings.theme_light,
    ThemeMode.DARK to MR.strings.theme_dark,
)

@Composable
internal fun AppThemeModePreferenceWidget(
    value: ThemeMode,
    onItemClick: (ThemeMode) -> Unit,
) {
    val position = LocalGroupPosition.current
    CompositionLocalProvider(LocalGroupPosition provides position.copy(isEnd = false)) {
        BasePreferenceWidget(
            subcomponent = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    options.entries.forEachIndexed { index, (mode, labelRes) ->
                        ConnectedButton(
                            text = stringResource(labelRes),
                            checked = mode == value,
                            onClick = { onItemClick(mode) },
                            index = index,
                            count = options.size,
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        )
                    }
                }
            },
        )
    }
}
