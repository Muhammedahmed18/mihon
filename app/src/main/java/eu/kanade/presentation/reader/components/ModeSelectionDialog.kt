package eu.kanade.presentation.reader.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SheetActions
import tachiyomi.presentation.core.components.SheetButton
import tachiyomi.presentation.core.components.SheetButtonDefaults
import tachiyomi.presentation.core.components.SheetTitle
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ModeSelectionDialog(
    title: String,
    onApply: () -> Unit,
    onUseDefault: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column {
        SheetTitle(text = title)

        content()

        SheetActions {
            onUseDefault?.let {
                SheetButton(
                    text = stringResource(MR.strings.action_revert_to_default),
                    onClick = it,
                    colors = SheetButtonDefaults.tonalColors(),
                )
            }
            SheetButton(
                text = stringResource(MR.strings.action_apply),
                onClick = onApply,
                icon = MaterialSymbols.Rounded.Check,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun Preview() {
    TachiyomiPreviewTheme {
        Surface {
            Column {
                ModeSelectionDialog(
                    title = "Title",
                    onApply = {},
                    onUseDefault = {},
                ) {
                    Text("Dummy content")
                }

                ModeSelectionDialog(
                    title = "Title",
                    onApply = {},
                ) {
                    Text("Dummy content without default")
                }
            }
        }
    }
}
