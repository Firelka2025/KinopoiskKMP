package cinema

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cinema.main.MainModel
import cinema.detail.DetailModel
import cinema.favorites.FavoritesModel
import org.koin.core.parameter.parametersOf

@Composable fun App(key: String = "") {
    val graph = remember { initKoin(key) }
    val main = viewModel<MainModel> { graph.get<MainModel>() }
    val favorites = viewModel<FavoritesModel> { graph.get<FavoritesModel>() }
    val state by main.state.collectAsState()
    val saved by favorites.state.collectAsState()
    var library by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    MaterialTheme {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Button(onClick = { selected = null; library = !library }) { Text(if (library) "Каталог" else "Избранное") }
            val id = selected
            if (id != null) {
                val vm = viewModel<DetailModel>(key = "film$id") { graph.get<DetailModel> { parametersOf(id) } }
                val detail by vm.state.collectAsState()
                Button(onClick = { selected = null }) { Text("Назад") }
                LaunchedEffect(id) { if (!detail.busy) vm.refresh() }
                detail.film?.let {
                    Text(it.title)
                    Text(it.description.orEmpty())
                    Button(onClick = vm::toggle) { Text(if (it.favorite) "Удалить" else "Сохранить") }
                }
                if (detail.error != null) Button(onClick = vm::refresh) { Text("Повторить") }
            } else {
                val films = if (library) saved else state.films
                LazyVerticalGrid(GridCells.Adaptive(180.dp)) {
                    items(films.size) { index ->
                        val film = films[index]
                        if (!library && index >= films.size - 4 && state.failure == null) {
                            LaunchedEffect(state.next) { main.loadNextPage() }
                        }
                        TextButton(onClick = { selected = film.id }) { Text(film.title) }
                    }
                    if (!library && state.busy) item { CircularProgressIndicator() }
                    if (!library && state.failure != null) item {
                        Button(onClick = main::loadNextPage) { Text("Повторить") }
                    }
                }
            }
        }
    }
}
