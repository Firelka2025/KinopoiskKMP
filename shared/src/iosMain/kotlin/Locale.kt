package cinema
import androidx.compose.runtime.*
import platform.Foundation.NSUserDefaults

private val prefs get() = NSUserDefaults.standardUserDefaults
internal actual fun readOption(name: String, fallback: String) = prefs.stringForKey(name) ?: fallback
internal actual fun writeOption(name: String, value: String) = prefs.setObject(value, name)

@Composable internal actual fun Localized(code: String, content: @Composable () -> Unit) {
    key(code) {
        remember(code) { prefs.setObject(listOf(code), "AppleLanguages") }
        content()
    }
}
