package cinema

import androidx.compose.runtime.*

@Composable internal expect fun Localized(code: String, content: @Composable () -> Unit)
internal expect fun readOption(name: String, fallback: String): String
internal expect fun writeOption(name: String, value: String)

@Composable internal fun option(name: String, fallback: String): MutableState<String> {
    val state = remember { mutableStateOf(readOption(name, fallback)) }
    LaunchedEffect(state.value) { writeOption(name, state.value) }
    return state
}
