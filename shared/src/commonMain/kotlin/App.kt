package cinema
import cinema.resources.*
import org.jetbrains.compose.resources.stringResource

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import cinema.main.*
import cinema.detail.*
import cinema.favorites.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.*
import org.koin.core.Koin
import org.koin.core.parameter.parametersOf

@Serializable internal data object Catalog : NavKey
@Serializable internal data object Favorites : NavKey
@Serializable internal data class Details(val id: Int) : NavKey
private val routes = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Catalog::class, Catalog.serializer())
            subclass(Favorites::class, Favorites.serializer())
            subclass(Details::class, Details.serializer())
        }
    }
}

@Composable fun App(key: String = "") {
    val graph = remember { initKoin(key) }
    val stack = rememberNavBackStack(routes, Catalog)
    val main = viewModel<MainModel> { graph.get<MainModel>() }
    val saved = viewModel<FavoritesModel> { graph.get<FavoritesModel>() }
    val back: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val open: (Int) -> Unit = { id -> stack.add(Details(id)) }
    var language by option("language", "ru")
    Localized(language) {
    MaterialTheme {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            TextButton(onClick = { language = if (language == "ru") "en" else "ru" }) { Text("RU / EN") }
            NavDisplay(backStack = stack, onBack = back, entryProvider = entryProvider {
                entry<Catalog> {
                    Column {
                        Button(onClick = { stack.add(Favorites) }) { Text(stringResource(Res.string.favorites)) }
                        val state by main.state.collectAsState()
                        CatalogGrid(state, main::loadNextPage, open)
                    }
                }
                entry<Favorites> {
                    Column {
                        Button(onClick = back) { Text(stringResource(Res.string.back)) }
                        FavoritesGrid(saved.state, open)
                    }
                }
                entry<Details> { route -> DetailPane(graph, route.id, back) }
            })
        }
    }
}

}
@Composable internal fun DetailPane(graph: Koin, id: Int, back: () -> Unit) {
    val vm = viewModel<DetailModel>(key = "film$id") { graph.get<DetailModel> { parametersOf(id) } }
    val state by vm.state.collectAsState()
    LaunchedEffect(vm) { if (!state.busy) vm.refresh() }
    Column {
        Button(onClick = back) { Text(stringResource(Res.string.back)) }
        Text(state.film?.title.orEmpty())
        Text(state.film?.description.orEmpty())
        Button(onClick = vm::toggle) { Text(if (state.film?.favorite == true) stringResource(Res.string.remove) else stringResource(Res.string.save)) }
        if (state.error != null) Button(onClick = vm::refresh) { Text(stringResource(Res.string.retry)) }
    }
}
