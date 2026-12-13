package cinema.db
import android.content.Context
import androidx.room.Room

private lateinit var appContext: Context
fun configureDatabase(context: Context) { appContext = context.applicationContext }
internal actual fun databaseBuilder() = Room.databaseBuilder<FilmDatabase>(
    appContext, appContext.getDatabasePath("films.db").absolutePath
)
