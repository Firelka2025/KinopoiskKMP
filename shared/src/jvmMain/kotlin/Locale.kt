package cinema
import androidx.compose.runtime.*
import java.util.Locale
import java.util.prefs.Preferences

private val prefs by lazy { Preferences.userRoot().node("com/firelka/filmdeck") }
internal actual fun readOption(name: String, fallback: String): String = prefs.get(name, fallback)
internal actual fun writeOption(name: String, value: String) { prefs.put(name, value) }

@Composable internal actual fun Localized(code: String, content: @Composable () -> Unit) {
    key(code) {
        remember(code) { Locale.setDefault(Locale.forLanguageTag(code)) }
        content()
    }
}
