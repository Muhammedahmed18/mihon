package eu.kanade.presentation.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import tachiyomi.core.common.preference.CheckboxState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.GroupRow
import tachiyomi.presentation.core.components.SheetButtonDefaults
import tachiyomi.presentation.core.components.groupPosition
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun DeleteLibraryMangaDialog(
    containsLocalManga: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (Boolean, Boolean) -> Unit,
) {
    var list by remember {
        mutableStateOf(
            buildList<CheckboxState.State<StringResource>> {
                add(CheckboxState.State.None(MR.strings.manga_from_library))
                if (!containsLocalManga) {
                    add(CheckboxState.State.None(MR.strings.downloaded_chapters))
                }
            },
        )
    }
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        onDismissRequest = onDismissRequest,
        dismissButton = {
            FilledTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        confirmButton = {
            Button(
                colors = SheetButtonDefaults.destructiveColors(),
                enabled = list.any { it.isChecked },
                onClick = {
                    onDismissRequest()
                    onConfirm(
                        list[0].isChecked,
                        list.getOrElse(1) { CheckboxState.State.None(0) }.isChecked,
                    )
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        title = {
            Text(
                text = stringResource(MR.strings.action_remove),
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
        },
        text = {
            Column {
                list.forEachIndexed { rowIndex, state ->
                    GroupRow(
                        position = groupPosition(rowIndex, list.size),
                        horizontalPadding = 0.dp,
                        selected = state.isChecked,
                        onClick = {
                            val index = list.indexOf(state)
                            if (index != -1) {
                                val mutableList = list.toMutableList()
                                mutableList[index] = state.next() as CheckboxState.State<StringResource>
                                list = mutableList.toList()
                            }
                        },
                    ) {
                        Checkbox(
                            checked = state.isChecked,
                            onCheckedChange = null,
                            modifier = Modifier.padding(end = 14.dp, top = 6.dp, bottom = 6.dp),
                        )
                        Text(text = stringResource(state.value), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
    )
}
