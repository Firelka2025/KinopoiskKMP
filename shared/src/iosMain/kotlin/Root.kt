package cinema
import androidx.compose.ui.window.ComposeUIViewController
fun rootController() = ComposeUIViewController { App(platform.Foundation.NSBundle.mainBundle.objectForInfoDictionaryKey("KP_API_KEY") as? String ?: "") }
