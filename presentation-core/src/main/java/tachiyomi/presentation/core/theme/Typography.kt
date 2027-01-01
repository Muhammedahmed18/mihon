package tachiyomi.presentation.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle

val Typography.header: TextStyle
    @Composable
    get() = titleSmallEmphasized.copy(
        color = MaterialTheme.colorScheme.primary,
    )
