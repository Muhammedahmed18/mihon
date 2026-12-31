package mihon.feature.migration.config

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import eu.kanade.core.util.fastFilterNot
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.presentation.components.AdaptiveSheet
import mihon.domain.migration.models.MigrationFlag
import mihon.feature.common.utils.getLabel
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.Warning
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SettingsItemDefaults
import tachiyomi.presentation.core.components.SettingsItemGroup
import tachiyomi.presentation.core.components.SettingsToggleRow
import tachiyomi.presentation.core.components.SheetActions
import tachiyomi.presentation.core.components.SheetButton
import tachiyomi.presentation.core.components.SwitchItem
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun MigrationConfigScreenSheet(
    preferences: SourcePreferences,
    onDismissRequest: () -> Unit,
    onStartMigration: (extraSearchQuery: String?) -> Unit,
) {
    val extraSearchQueryState = rememberTextFieldState()
    val migrationFlags by preferences.migrationFlags.collectAsState()
    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                SettingsToggleRow(
                    labelRes = MR.strings.migrationConfigScreen_dataToMigrateHeader,
                    options = MigrationFlag.entries.fastFilterNot { it == MigrationFlag.REMOVE_DOWNLOAD },
                    isSelected = { it in migrationFlags },
                    onClick = { flag ->
                        preferences.migrationFlags.getAndSet { currentFlags ->
                            if (flag in currentFlags) {
                                currentFlags - flag
                            } else {
                                currentFlags + flag
                            }
                        }
                    },
                    optionLabel = { stringResource(it.getLabel()) },
                    multiple = true,
                )

                val removeDownloads = MigrationFlag.REMOVE_DOWNLOAD in migrationFlags
                SettingsItemGroup {
                    SwitchItem(
                        label = stringResource(MR.strings.migrationConfigScreen_removeDownloadsTitle),
                        checked = removeDownloads,
                        onClick = {
                            preferences.migrationFlags.getAndSet {
                                if (removeDownloads) {
                                    it - MigrationFlag.REMOVE_DOWNLOAD
                                } else {
                                    it + MigrationFlag.REMOVE_DOWNLOAD
                                }
                            }
                        },
                    )
                }

                OutlinedTextField(
                    state = extraSearchQueryState,
                    label = { Text(stringResource(MR.strings.migrationConfigScreen_additionalSearchQueryLabel)) },
                    supportingText = {
                        Text(stringResource(MR.strings.migrationConfigScreen_additionalSearchQuerySupportingText))
                    },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = MaterialTheme.padding.medium,
                            vertical = MaterialTheme.padding.extraSmall,
                        ),
                )

                SettingsItemGroup {
                    SwitchItem(
                        label = stringResource(MR.strings.migrationConfigScreen_hideUnmatchedTitle),
                        pref = preferences.migrationHideUnmatched,
                    )
                    SwitchItem(
                        label = stringResource(MR.strings.migrationConfigScreen_hideWithoutUpdatesTitle),
                        pref = preferences.migrationHideWithoutUpdates,
                        supportingText = stringResource(MR.strings.migrationConfigScreen_hideWithoutUpdatesSubtitle),
                    )
                }

                SettingsItemGroup(modifier = Modifier.padding(top = MaterialTheme.padding.small)) {
                    MigrationSheetWarningItem(stringResource(MR.strings.migrationConfigScreen_enhancedOptionsWarning))
                    SwitchItem(
                        label = stringResource(MR.strings.migrationConfigScreen_deepSearchModeTitle),
                        pref = preferences.migrationDeepSearchMode,
                        supportingText = stringResource(MR.strings.migrationConfigScreen_deepSearchModeSubtitle),
                    )
                    SwitchItem(
                        label = stringResource(MR.strings.migrationConfigScreen_prioritizeByChaptersTitle),
                        pref = preferences.migrationPrioritizeByChapters,
                        supportingText = stringResource(MR.strings.migrationConfigScreen_prioritizeByChaptersSubtitle),
                    )
                }
            }

            SheetActions {
                SheetButton(
                    text = stringResource(MR.strings.migrationConfigScreen_continueButtonText),
                    onClick = {
                        val cleanedExtraSearchQuery = extraSearchQueryState.text.toString().trim().ifBlank { null }
                        onStartMigration(cleanedExtraSearchQuery)
                    },
                )
            }
        }
    }
}

@Composable
private fun MigrationSheetWarningItem(
    text: String,
) {
    SegmentedListItem(
        shapes = SettingsItemDefaults.shapes(),
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            Icon(
                imageVector = MaterialSymbols.RoundedFilled.Warning,
                contentDescription = null,
            )
        },
        colors = SettingsItemDefaults.errorColors(),
    ) {
        Text(text = text)
    }
}
