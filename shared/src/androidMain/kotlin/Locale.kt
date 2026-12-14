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
    val locale = remember(code) { Locale.forLanguageTag(code) }
    // Compose Resources also reads the process locale on Android.
    if (Locale.getDefault() != locale) Locale.setDefault(locale)
    val config = remember(locale, system) {
        Configuration(system).apply { setLocale(locale) }
    }
    val localized = remember(context, config) { context.createConfigurationContext(config) }
    CompositionLocalProvider(LocalContext provides localized, LocalConfiguration provides config) {
        key(code) { content() }
    }
}
