package cinema
import androidx.compose.ui.window.*
import androidx.compose.ui.unit.dp

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "FilmDeck",
        state = rememberWindowState(width = 1180.dp, height = 800.dp)) { App(System.getenv("KP_API_KEY").orEmpty()) }
}
