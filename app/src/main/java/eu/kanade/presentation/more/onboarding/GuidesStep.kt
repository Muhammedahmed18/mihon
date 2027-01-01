package eu.kanade.presentation.more.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.Save
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

internal class GuidesStep(
    private val onRestoreBackup: () -> Unit,
) : OnboardingStep {

    override val isComplete: Boolean = true

    @Composable
    override fun Content() {
        val handler = LocalUriHandler.current

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OnboardingCard(
                icon = MaterialSymbols.Rounded.Explore,
                text = stringResource(MR.strings.onboarding_guides_new_user, stringResource(MR.strings.app_name)),
                buttonText = stringResource(MR.strings.getting_started_guide),
                onClick = { handler.openUri(GETTING_STARTED_URL) },
                primary = false,
            )
            OnboardingCard(
                icon = MaterialSymbols.Rounded.Save,
                text = stringResource(MR.strings.onboarding_guides_returning_user, stringResource(MR.strings.app_name)),
                buttonText = stringResource(MR.strings.pref_restore_backup),
                onClick = onRestoreBackup,
                primary = false,
            )
        }
    }
}

const val GETTING_STARTED_URL = "https://mihon.app/docs/guides/getting-started"

@PreviewLightDark
@Composable
private fun GuidesStepPreview() {
    TachiyomiPreviewTheme {
        GuidesStep(
            onRestoreBackup = {},
        ).Content()
    }
}
