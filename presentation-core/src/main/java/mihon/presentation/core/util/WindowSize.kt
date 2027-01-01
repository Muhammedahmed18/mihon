package mihon.presentation.core.util

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

private const val TABLET_UI_REQUIRED_SCREEN_WIDTH_DP = 720
private val CompactHeightWindowSize = 480.dp

fun Configuration.isTabletUi(): Boolean {
    return smallestScreenWidthDp >= TABLET_UI_REQUIRED_SCREEN_WIDTH_DP
}

@Composable
@ReadOnlyComposable
fun isTabletUi(): Boolean {
    return LocalConfiguration.current.isTabletUi()
}

@Composable
@ReadOnlyComposable
fun isCompactHeightWindow(): Boolean {
    return LocalWindowInfo.current.containerDpSize.height < CompactHeightWindowSize
}
