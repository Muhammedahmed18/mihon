package tachiyomi.presentation.core.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Newspaper
import mihon.presentation.core.util.isCompactHeightWindow
import tachiyomi.presentation.core.components.ShapeIcon
import tachiyomi.presentation.core.components.SheetButton
import tachiyomi.presentation.core.components.SheetButtonDefaults
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.theme.screenBackground
import tachiyomi.presentation.core.util.secondaryItemAlpha

@Composable
fun InfoScreen(
    icon: ImageVector,
    headingText: String,
    subtitleText: String,
    acceptText: String,
    onAcceptClick: () -> Unit,
    canAccept: Boolean = true,
    rejectText: String? = null,
    onRejectClick: (() -> Unit)? = null,
    rejectAction: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.screenBackground)
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .padding(
                        horizontal = MaterialTheme.padding.medium,
                        vertical = MaterialTheme.padding.small,
                    ),
            ) {
                SheetButton(
                    text = acceptText,
                    onClick = onAcceptClick,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canAccept,
                )
                Spacer(Modifier.height(8.dp))
                if (rejectText != null && onRejectClick != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall)) {
                        SheetButton(
                            text = rejectText,
                            onClick = onRejectClick,
                            modifier = Modifier.weight(1f),
                            colors = SheetButtonDefaults.tonalColors(),
                        )
                        rejectAction?.invoke(this)
                    }
                }
            }
        },
    ) { paddingValues ->
        // Status bar scrim
        Box(
            modifier = Modifier
                .zIndex(2f)
                .secondaryItemAlpha()
                .background(MaterialTheme.colorScheme.screenBackground)
                .fillMaxWidth()
                .height(paddingValues.calculateTopPadding()),
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(paddingValues)
                .padding(horizontal = MaterialTheme.padding.medium),
        ) {
            // A short window has no room for the large icon above the text
            if (isCompactHeightWindow()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeaderIcon(icon = icon, size = 64.dp, iconSize = 32.dp)
                    HeaderText(headingText = headingText, subtitleText = subtitleText)
                }
            } else {
                HeaderIcon(
                    icon = icon,
                    size = 104.dp,
                    iconSize = 48.dp,
                    modifier = Modifier.padding(top = 24.dp, bottom = 20.dp),
                )
                HeaderText(headingText = headingText, subtitleText = subtitleText)
            }

            content()
        }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, size: Dp, iconSize: Dp, modifier: Modifier = Modifier) {
    ShapeIcon(
        icon = icon,
        modifier = modifier,
        size = size,
        iconSize = iconSize,
        shape = MaterialShapes.Cookie9Sided.toShape(),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )
}

@Composable
private fun HeaderText(headingText: String, subtitleText: String) {
    Column {
        Text(
            text = headingText,
            style = MaterialTheme.typography.displaySmallEmphasized,
        )
        Text(
            text = subtitleText,
            modifier = Modifier
                .secondaryItemAlpha()
                .padding(vertical = MaterialTheme.padding.small),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@PreviewLightDark
@Composable
private fun InfoScaffoldPreview() {
    InfoScreen(
        icon = MaterialSymbols.Rounded.Newspaper,
        headingText = "Heading",
        subtitleText = "Subtitle",
        acceptText = "Accept",
        onAcceptClick = {},
        rejectText = "Reject",
        onRejectClick = {},
    ) {
        Text("Hello world")
    }
}
