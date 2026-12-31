package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAll
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMaxOfOrNull
import androidx.compose.ui.util.fastSumBy
import tachiyomi.presentation.core.components.material.padding

/** Title at the top of a sheet that has no tabs. */
@Composable
fun SheetTitle(
    text: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal + MaterialTheme.padding.extraSmall)
            .padding(bottom = MaterialTheme.padding.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall),
    ) {
        Text(
            text = text,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmallEmphasized,
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * The buttons that end a sheet, sharing the width equally. They stack when a label would no longer fit on one line,
 * such as with large text or a long translation.
 */
@Composable
fun SheetActions(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal)
            .padding(top = 12.dp, bottom = MaterialTheme.padding.medium),
    ) { measurables, constraints ->
        val spacing = ActionSpacing.roundToPx()
        val width = constraints.maxWidth
        val slotWidth = (width - spacing * (measurables.size - 1)) / measurables.size.coerceAtLeast(1)
        val fitsInRow = measurables.fastAll { it.maxIntrinsicWidth(Constraints.Infinity) <= slotWidth }

        if (fitsInRow) {
            val slotConstraints = Constraints.fixedWidth(slotWidth)
            val height = measurables.fastMaxOfOrNull { it.minIntrinsicHeight(slotWidth) } ?: 0
            val placeables = measurables.fastMap { it.measure(slotConstraints.copy(minHeight = height)) }
            layout(width, placeables.fastMaxOfOrNull { it.height } ?: 0) {
                placeables.fastForEachIndexed { index, placeable ->
                    placeable.placeRelative(index * (slotWidth + spacing), 0)
                }
            }
        } else {
            val placeables = measurables.fastMap { it.measure(Constraints.fixedWidth(width)) }
            val height = placeables.fastSumBy { it.height } + spacing * (placeables.size - 1)
            layout(width, height) {
                var y = 0
                placeables.fastForEach { placeable ->
                    placeable.placeRelative(0, y)
                    y += placeable.height + spacing
                }
            }
        }
    }
}

private val ActionSpacing = 8.dp

@Composable
fun SheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    val height = ButtonDefaults.MediumContainerHeight
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapesFor(height),
        modifier = modifier.heightIn(min = height),
        enabled = enabled,
        colors = colors,
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.padding.medium,
            vertical = MaterialTheme.padding.small,
        ),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.iconSizeFor(height)),
            )
            Spacer(modifier = Modifier.width(MaterialTheme.padding.small))
        }
        Text(
            text = text,
            style = ButtonDefaults.textStyleFor(height),
            textAlign = TextAlign.Center,
        )
    }
}

object SheetButtonDefaults {

    @Composable
    fun tonalColors(): ButtonColors = ButtonDefaults.filledTonalButtonColors()

    /** For removing something from a screen whose main action is another one. */
    @Composable
    fun textErrorColors(): ButtonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.error,
    )

    @Composable
    fun destructiveColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
    )
}

/** A question to confirm before something is removed, shown inside a sheet. */
@Composable
fun SheetConfirmation(
    icon: ImageVector,
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(MaterialTheme.padding.medium),
                )
            }
            Text(
                text = title,
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.padding.large, vertical = 12.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Text(
                text = text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.padding.large)
                    .padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            content()
        }

        SheetActions {
            SheetButton(
                text = dismissText,
                onClick = onDismiss,
                colors = SheetButtonDefaults.tonalColors(),
            )
            SheetButton(
                text = confirmText,
                onClick = onConfirm,
                colors = SheetButtonDefaults.destructiveColors(),
            )
        }
    }
}

/** Equally wide connected buttons, of which one is selected. */
@Composable
fun ConnectedButtonRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton,
    isError: (index: Int) -> Boolean = { false },
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        labels.fastForEachIndexed { index, label ->
            ToggleButton(
                checked = index == selectedIndex,
                onCheckedChange = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics { this.role = role },
                shapes = connectedButtonShapes(index, labels.size),
                colors = sheetToggleButtonColors(),
                contentPadding = PaddingValues(MaterialTheme.padding.small),
            ) {
                val labelColor = when {
                    !isError(index) -> Color.Unspecified
                    index == selectedIndex -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.error
                }
                Text(
                    text = label,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun connectedButtonShapes(index: Int, count: Int): ToggleButtonShapes = when {
    count == 1 -> ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight)
    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

@Composable
internal fun sheetToggleButtonColors() = ToggleButtonDefaults.colors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
)
