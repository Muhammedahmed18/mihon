package eu.kanade.presentation.more.settings.screen.appearance

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.util.system.LocaleHelper
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import org.xmlpull.v1.XmlPullParser
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.R
import tachiyomi.presentation.core.components.GroupRow
import tachiyomi.presentation.core.components.groupPosition
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.secondaryItemAlpha

@Composable
fun AppLanguageScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val langs = remember { getLangs(context) }
    var currentLanguage by remember {
        mutableStateOf(AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag() ?: "")
    }

    LaunchedEffect(currentLanguage) {
        val locale = if (currentLanguage.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(currentLanguage)
        }
        AppCompatDelegate.setApplicationLocales(locale)
    }

    Scaffold(
        topBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pref_app_language),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            contentPadding = contentPadding,
        ) {
            itemsIndexed(langs) { index, language ->
                val selected = currentLanguage == language.langTag
                GroupRow(
                    position = groupPosition(index, langs.size),
                    selected = selected,
                    onClick = { currentLanguage = language.langTag },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    minHeight = 56.dp,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = language.displayName, style = MaterialTheme.typography.titleMediumEmphasized)
                        language.localizedDisplayName?.let {
                            Text(
                                text = it,
                                modifier = Modifier.secondaryItemAlpha(),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    if (selected) {
                        Icon(imageVector = MaterialSymbols.Rounded.Check, contentDescription = null)
                    }
                }
            }
        }
    }
}

private fun getLangs(context: Context): List<Language> = buildList {
    val parser = context.resources.getXml(R.xml.locales_config)
    var eventType = parser.eventType
    while (eventType != XmlPullParser.END_DOCUMENT) {
        if (eventType == XmlPullParser.START_TAG && parser.name == "locale") {
            for (i in 0..<parser.attributeCount) {
                if (parser.getAttributeName(i) == "name") {
                    val langTag = parser.getAttributeValue(i)
                    val displayName = LocaleHelper.getLocalizedDisplayName(langTag)
                    if (displayName.isNotEmpty()) {
                        add(Language(langTag, displayName, LocaleHelper.getDisplayName(langTag)))
                    }
                }
            }
        }
        eventType = parser.next()
    }

    sortBy { it.displayName }
    add(0, Language("", context.stringResource(MR.strings.label_default), null))
}

private data class Language(
    val langTag: String,
    val displayName: String,
    val localizedDisplayName: String?,
)
