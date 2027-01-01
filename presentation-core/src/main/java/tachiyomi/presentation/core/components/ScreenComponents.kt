package tachiyomi.presentation.core.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val GroupOuterCorner = 20.dp
private val GroupInnerCorner = 4.dp

// The label is weighted, so it needs a bounded width inside a scrolling row
private val ConnectedButtonMaxWidth = 320.dp

/** Where a row sits in its group, which decides which of its corners are rounded. */
data class GroupPosition(val isStart: Boolean = true, val isEnd: Boolean = true)

val LocalGroupPosition = compositionLocalOf { GroupPosition() }

/** Space beside a group. Screens that already pad their content set it to zero. */
val LocalGroupPadding = compositionLocalOf { 16.dp }

fun groupPosition(index: Int, count: Int) = GroupPosition(isStart = index == 0, isEnd = index == count - 1)

/** Position of the row at [index] in a flat list where anything that isn't a row separates the groups. */
inline fun <T> List<T>.groupPositionAt(index: Int, isRow: (T) -> Boolean): GroupPosition {
    val previous = getOrNull(index - 1)
    val next = getOrNull(index + 1)
    return GroupPosition(
        isStart = previous == null || !isRow(previous),
        isEnd = next == null || !isRow(next),
    )
}

/** An item that is the row at [index] of a group of [count]. */
fun LazyListScope.groupItem(index: Int, count: Int, content: @Composable () -> Unit) {
    item {
        CompositionLocalProvider(LocalGroupPosition provides groupPosition(index, count), content = content)
    }
}

fun GroupPosition.shape(): Shape {
    val top = if (isStart) GroupOuterCorner else GroupInnerCorner
    val bottom = if (isEnd) GroupOuterCorner else GroupInnerCorner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

/** Space around a row, including the gap to the next row or group. */
@Composable
fun Modifier.groupPadding(position: GroupPosition, horizontal: Dp = LocalGroupPadding.current): Modifier {
    return padding(start = horizontal, end = horizontal, bottom = if (position.isEnd) 8.dp else 2.dp)
}

/** A list row drawn as one segment of a rounded group. */
@Composable
fun GroupRow(
    modifier: Modifier = Modifier,
    position: GroupPosition = LocalGroupPosition.current,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    horizontalPadding: Dp = LocalGroupPadding.current,
    minHeight: Dp = 0.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    content: @Composable RowScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val clickableModifier = if (onClick != null) {
        Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .groupPadding(position, horizontalPadding),
        shape = position.shape(),
        color = if (selected) colorScheme.secondaryContainer else containerColor,
        contentColor = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurface,
    ) {
        Row(
            modifier = clickableModifier
                .semantics { if (selected) this.selected = true }
                .heightIn(min = minHeight)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** A decorative icon centered in a filled [shape]. */
@Composable
fun ShapeIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = CircleShape,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    contentDescription: String? = null,
) {
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

/** One button of a connected row, with an optional icon and count. */
@Composable
fun ConnectedButton(
    text: String,
    checked: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badge: Int? = null,
    role: Role = Role.RadioButton,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = { onClick() },
        modifier = modifier
            .widthIn(max = ConnectedButtonMaxWidth)
            .semantics { this.role = role },
        shapes = connectedButtonShapes(index, count),
        colors = ToggleButtonDefaults.colors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (badge != null) {
            CountPill(
                count = badge,
                modifier = Modifier.padding(start = 6.dp),
                highlighted = checked,
            )
        }
    }
}

/** A small count. [highlighted] swaps its colours so it stands out on a primary coloured background. */
@Composable
private fun CountPill(count: Int, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = if (highlighted) colorScheme.onPrimary else colorScheme.secondaryContainer,
        contentColor = if (highlighted) colorScheme.primary else colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = "$count",
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

/** Colours of the round buttons in an app bar. */
@Composable
fun filledActionColors(): IconButtonColors = IconButtonDefaults.filledIconButtonColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor = MaterialTheme.colorScheme.onSurface,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
)
