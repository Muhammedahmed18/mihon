package tachiyomi.presentation.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowDown
import mihon.icons.materialsymbols.rounded.KeyboardArrowUp

/** A row that shows or hides [content], which continues its [SettingsItemGroup]. */
@Composable
fun CollapsibleBox(
    heading: String,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        SettingsItemGroup(isEnd = !expanded) {
            SegmentedListItem(
                onClick = { expanded = !expanded },
                shapes = SettingsItemDefaults.shapes(),
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    Icon(
                        imageVector = if (expanded) {
                            MaterialSymbols.Rounded.KeyboardArrowUp
                        } else {
                            MaterialSymbols.Rounded.KeyboardArrowDown
                        },
                        contentDescription = null,
                    )
                },
                colors = SettingsItemDefaults.colors(),
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            content()
        }
    }
}
