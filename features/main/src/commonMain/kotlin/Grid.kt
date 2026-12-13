package cinema.main

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import cinema.domain.*
import cinema.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.grid.*
import cinema.ui.*

@Composable fun CatalogGrid(state: CatalogState, grid: LazyGridState, load: () -> Unit, open: (Int) -> Unit) {
    val nearEnd by remember(grid, state.films.size) {
        derivedStateOf { (grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1) >= state.films.size - 4 }
    }
    LaunchedEffect(nearEnd, state.next, state.busy, state.failure) {
        if (nearEnd && !state.busy && state.failure == null && state.next != null) load()
    }
    LazyVerticalGrid(GridCells.Adaptive(146.dp), state = grid, contentPadding = PaddingValues(bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
        items(state.films, key = { it.id }) { FilmTile(it, open) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            when {
                state.busy -> Loading()
                state.failure != null -> Notice(
                    stringResource(if (state.failure == Failure.KEY) Res.string.key_needed else Res.string.failed),
                    stringResource(Res.string.retry), load)
                state.films.isEmpty() -> Notice(stringResource(Res.string.no_results))
                state.next != null -> Notice("", stringResource(Res.string.load_more), load)
            }
        }
    }
}
