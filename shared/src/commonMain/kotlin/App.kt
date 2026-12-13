package cinema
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
import cinema.ui.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState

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
    val catalogGrid = rememberLazyGridState()
    val savedGrid = rememberLazyGridState()
    var language by option("language", "ru")
    var theme by option("theme", "dark")
    var settings by remember { mutableStateOf(false) }
    val back: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val open: (Int) -> Unit = { id ->
        if (stack.last() is Details) stack[stack.lastIndex] = Details(id) else stack.add(Details(id))
    }
    val browse: () -> Unit = { while (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val library = stack.contains(Favorites)

    Localized(language) {
        FilmTheme(theme == "dark") {
            Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                BoxWithConstraints(Modifier.safeDrawingPadding()) {
                    val wide = maxWidth >= 840.dp
                    val inset = if (wide) 32.dp else 16.dp
                    Column(Modifier.fillMaxSize().padding(horizontal = inset)) {
                        Row(Modifier.fillMaxWidth().height(74.dp), verticalAlignment = Alignment.CenterVertically) {
                            Wordmark()
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { settings = true }) {
                                Text("⚙  " + stringResource(Res.string.settings))
                            }
                        }
                        if (wide || stack.last() !is Details) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionTab(stringResource(Res.string.catalog), !library, browse)
                                SectionTab("♥  " + stringResource(Res.string.favorites), library) {
                                    browse()
                                    stack.add(Favorites)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        val list: @Composable (Boolean) -> Unit = { favorites ->
                            Column(Modifier.fillMaxSize()) {
                                Text(stringResource(if (favorites) Res.string.library else Res.string.now),
                                    fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                                if (favorites) Text(stringResource(Res.string.offline),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                Spacer(Modifier.height(16.dp))
                                if (favorites) FavoritesGrid(saved.state, savedGrid, open, browse)
                                else {
                                    val state by main.state.collectAsState()
                                    CatalogGrid(state, catalogGrid, main::loadNextPage, open)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().weight(1f)) {
                            if (wide) {
                                Box(Modifier.weight(1f).padding(end = 22.dp)) { list(library) }
                                VerticalDivider()
                            }
                            Box(if (wide) Modifier.width(350.dp) else Modifier.fillMaxSize()) {
                                NavDisplay(backStack = stack, onBack = back, entryProvider = entryProvider {
                                    entry<Catalog> { if (wide) PickFilm() else list(false) }
                                    entry<Favorites> { if (wide) PickFilm() else list(true) }
                                    entry<Details> { route -> DetailPane(graph, route.id, back) }
                                })
                            }
                        }
                    }
                }
            }
            if (settings) AlertDialog(
                onDismissRequest = { settings = false },
                title = { Text(stringResource(Res.string.settings)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(Res.string.language))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionTab("Русский", language == "ru") { language = "ru" }
                            SectionTab("English", language == "en") { language = "en" }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.dark), Modifier.weight(1f))
                            Switch(checked = theme == "dark", onCheckedChange = { theme = if (it) "dark" else "light" })
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { settings = false }) { Text(stringResource(Res.string.done)) } }
            )
        }
    }
}

@Composable private fun SectionTab(label: String, active: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = RoundedCornerShape(12.dp),
        color = if (active) Amber else colors.surfaceVariant,
        contentColor = if (active) Color.Black else colors.onSurfaceVariant) {
        Text(label, Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable private fun PickFilm() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("▶", color = Amber, fontSize = 44.sp)
            Notice(stringResource(Res.string.pick))
        }
    }
}

@Composable private fun DetailPane(graph: Koin, id: Int, back: () -> Unit) {
    val vm = viewModel<DetailModel>(key = "film$id") { graph.get<DetailModel> { parametersOf(id) } }
    val state by vm.state.collectAsState()
    LaunchedEffect(vm) { if (!state.busy) vm.refresh() }
    FilmDetails(state, vm::toggle, vm::refresh, back)
}
