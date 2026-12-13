package cinema.ui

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import coil3.compose.SubcomposeAsyncImage

val Amber = Color(0xFFFF9A17)
private val Ink = Color(0xFF101114)

@Composable fun FilmTheme(dark: Boolean, content: @Composable () -> Unit) {
    val palette = if (dark) darkColorScheme(
        primary = Amber, onPrimary = Ink, background = Ink, onBackground = Color.White,
        surface = Color(0xFF1B1D21), onSurface = Color.White,
        surfaceVariant = Color(0xFF282A30), onSurfaceVariant = Color(0xFFB3B6C0),
        outlineVariant = Color(0xFF34363C)
    ) else lightColorScheme(
        primary = Color(0xFF994500), onPrimary = Color.White, background = Color(0xFFF5F4F1),
        surface = Color.White, surfaceVariant = Color(0xFFE8E6E1), onSurfaceVariant = Color(0xFF524F49)
    )
    MaterialTheme(colorScheme = palette, content = content)
}

@Composable fun Wordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Film", fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
        Text("Deck", fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp,
            color = Ink, modifier = Modifier.background(Amber, RoundedCornerShape(6.dp)).padding(horizontal = 5.dp))
    }
}

@Composable fun Poster(film: Film, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        SubcomposeAsyncImage(
            model = film.poster, contentDescription = film.title, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = {
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Ink, Color(0xFF573419)))),
                    contentAlignment = Alignment.Center) {
                    Text(film.title.take(1), fontWeight = FontWeight.Black, fontSize = 52.sp, color = Amber)
                }
            }
        )
        film.rating?.let { rating ->
            Text("★ $rating", color = Amber, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.padding(9.dp).background(Ink.copy(alpha = .92f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp))
        }
    }
}

@Composable fun FilmTile(film: Film, open: (Int) -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable { open(film.id) }) {
        Poster(film, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Text(film.title, Modifier.padding(top = 9.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(film.year?.toString() ?: "—", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable fun Notice(message: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) Button(onClick = onAction) { Text(action) }
    }
}

@Composable fun Loading() {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(28.dp))
    }
}
