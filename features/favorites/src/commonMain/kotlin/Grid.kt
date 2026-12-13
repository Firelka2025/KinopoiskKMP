package cinema.favorites
import cinema.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import cinema.domain.Film
import kotlinx.coroutines.flow.Flow

@Composable fun FavoritesGrid(flow: Flow<PagingData<Film>>, open: (Int) -> Unit) {
    val films = flow.collectAsLazyPagingItems()
    LazyVerticalGrid(GridCells.Adaptive(165.dp)) {
        items(films.itemCount) { index ->
            films[index]?.let { film -> TextButton(onClick = { open(film.id) }) { Text(film.title) } }
        }
    }
}
