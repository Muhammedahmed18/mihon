package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.data.track.EnhancedTracker
import eu.kanade.tachiyomi.data.track.Tracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Refresh
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.GroupRow
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TrackingPreferenceWidget(
    modifier: Modifier = Modifier,
    tracker: Tracker,
    isLoggedIn: Boolean,
    isRefreshing: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val highlighted = LocalPreferenceHighlighted.current
    val scope = rememberCoroutineScope { Dispatchers.IO }
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    GroupRow(
        modifier = modifier,
        onClick = onClick,
        containerColor = highlightColor(highlighted).compositeOver(containerColor),
    ) {
        TrackLogoIcon(tracker)
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = tracker.name,
                modifier = Modifier.padding(horizontal = 16.dp),
                maxLines = 1,
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            val displayName = tracker.getDisplayUsername()
            if (isLoggedIn && displayName.isNotBlank()) {
                Text(
                    text = displayName,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    maxLines = 1,
                    style = MaterialTheme.typography.bodyMedium,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isLoggedIn) {
            if (tracker !is EnhancedTracker) {
                IconButton(
                    enabled = !isRefreshing,
                    onClick = {
                        scope.launch { tracker.refreshUser() }
                    },
                ) {
                    if (!isRefreshing) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Refresh,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(32.dp),
                            contentDescription = stringResource(MR.strings.refresh_tracker_profile),
                        )
                    } else {
                        LoadingIndicator(Modifier.size(32.dp))
                    }
                }
            }
            Icon(
                imageVector = MaterialSymbols.Rounded.Check,
                modifier = Modifier
                    .padding(4.dp)
                    .size(32.dp),
                tint = Color(0xFF4CAF50),
                contentDescription = stringResource(MR.strings.login_success),
            )
        }
    }
}
