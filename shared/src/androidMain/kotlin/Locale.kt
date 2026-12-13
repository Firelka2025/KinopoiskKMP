package cinema
import android.content.res.Configuration
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

internal lateinit var prefs: android.content.SharedPreferences
internal actual fun readOption(name: String, fallback: String) = prefs.getString(name, fallback) ?: fallback
internal actual fun writeOption(name: String, value: String) { prefs.edit().putString(name, value).apply() }

@Composable internal actual fun Localized(code: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val system = LocalConfiguration.current
    val config = remember(code, system) {
        Configuration(system).apply { setLocale(Locale.forLanguageTag(code)) }
    }
    val localized = remember(context, config) { context.createConfigurationContext(config) }
    CompositionLocalProvider(LocalContext provides localized, LocalConfiguration provides config) {
        key(code) { content() }
    }
}
