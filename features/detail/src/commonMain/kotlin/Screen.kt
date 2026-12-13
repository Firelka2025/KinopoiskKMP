package cinema.detail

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

@Composable fun FilmDetails(state: DetailState, toggle: () -> Unit, retry: () -> Unit, back: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = back) { Text("←  " + stringResource(Res.string.back)) }
        if (state.busy) Loading()
        if (state.error != null) Notice(stringResource(Res.string.failed), stringResource(Res.string.retry), retry)
        state.film?.let { film ->
            Poster(film, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 250.dp).fillMaxWidth().aspectRatio(2f / 3f))
            Text(film.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            film.year?.let { Text(it.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Button(onClick = toggle, enabled = !state.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(12.dp)) {
                Text(if (film.favorite) "♥  " + stringResource(Res.string.remove) else "♡  " + stringResource(Res.string.save),
                    fontWeight = FontWeight.Bold)
            }
            Text(stringResource(Res.string.summary), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(film.description ?: stringResource(Res.string.no_summary), lineHeight = 24.sp)
            Spacer(Modifier.height(24.dp))
        }
    }
}
