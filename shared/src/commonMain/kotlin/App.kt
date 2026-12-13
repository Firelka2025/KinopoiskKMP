package cinema

import androidx.compose.runtime.*
import androidx.compose.material3.Text
import cinema.domain.GetCatalog
import kotlinx.coroutines.CancellationException

@Composable fun App(key: String = "") {
    val graph = remember { initKoin(key) }
    var text by remember { mutableStateOf("FilmDeck") }
    LaunchedEffect(graph) {
        try { text = graph.get<GetCatalog>()(1).films.joinToString("\n") { it.title } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { text = "Check KP_API_KEY and connection" }
    }
    Text(text)
}
