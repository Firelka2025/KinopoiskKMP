package cinema.favorites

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
import androidx.paging.*
import androidx.paging.compose.*
import cinema.ui.*
import kotlinx.coroutines.flow.Flow

@Composable fun FavoritesGrid(flow: Flow<PagingData<Film>>, grid: LazyGridState, open: (Int) -> Unit, browse: () -> Unit) {
    val films = flow.collectAsLazyPagingItems()
    when {
        films.loadState.refresh is LoadState.Error ->
            Notice(stringResource(Res.string.saved_error), stringResource(Res.string.retry), films::retry)
        films.loadState.refresh is LoadState.Loading && films.itemCount == 0 -> Loading()
        films.itemCount == 0 -> Notice(stringResource(Res.string.empty), stringResource(Res.string.more), browse)
        else -> LazyVerticalGrid(GridCells.Adaptive(146.dp), state = grid, contentPadding = PaddingValues(bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
            items(films.itemCount, key = films.itemKey { it.id }) { index ->
                films[index]?.let { FilmTile(it, open) }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                when (films.loadState.append) {
                    is LoadState.Loading -> Loading()
                    is LoadState.Error -> Notice(stringResource(Res.string.saved_error), stringResource(Res.string.retry), films::retry)
                    else -> Unit
                }
            }
        }
    }
}
