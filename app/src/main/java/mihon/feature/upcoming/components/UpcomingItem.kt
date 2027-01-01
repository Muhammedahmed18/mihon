package mihon.feature.upcoming.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.manga.components.MangaCover
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.presentation.core.components.GroupRow
import tachiyomi.presentation.core.components.material.padding

@Composable
fun UpcomingItem(
    upcoming: Manga,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupRow(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(10.dp)) {
        MangaCover.Book(
            modifier = Modifier.height(76.dp),
            shape = RoundedCornerShape(12.dp),
            data = upcoming.asMangaCover(),
        )
        Text(
            modifier = Modifier.weight(1f).padding(start = 16.dp),
            text = upcoming.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
    }
}
