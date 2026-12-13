package cinema.main
import cinema.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@Composable fun CatalogGrid(state: CatalogState, load: () -> Unit, open: (Int) -> Unit) {
    LazyVerticalGrid(GridCells.Adaptive(165.dp)) {
        items(state.films.size) { index ->
            val film = state.films[index]
            if (index == (state.films.size - 4).coerceAtLeast(0) && state.failure == null) {
                LaunchedEffect(state.next) { load() }
            }
            TextButton(onClick = { open(film.id) }) { Text(film.title) }
        }
        if (state.busy) item { CircularProgressIndicator() }
        if (state.failure != null) item { Button(onClick = load) { Text(stringResource(Res.string.retry)) } }
    }
}
