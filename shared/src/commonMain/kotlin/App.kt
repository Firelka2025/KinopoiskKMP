package cinema
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text

@Composable fun App() { androidx.compose.runtime.remember { initKoin() }
    Text("FilmDeck") }
