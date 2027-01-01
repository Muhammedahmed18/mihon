package tachiyomi.presentation.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ColorScheme.active: Color
    @Composable
    get() {
        return if (isSystemInDarkTheme()) Color(255, 235, 59) else Color(255, 193, 7)
    }

/**
 * Background of a whole screen. It stays black in pure black themes, where [ColorScheme.surfaceContainer] is a dark grey.
 */
val ColorScheme.screenBackground: Color
    get() = if (background == Color.Black) background else surfaceContainer
