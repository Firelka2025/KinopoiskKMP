package cinema.db
import androidx.room.Room
import java.io.File

internal actual fun databaseBuilder(): androidx.room.RoomDatabase.Builder<FilmDatabase> {
    val dir = File(System.getProperty("user.home"), ".filmdeck")
    dir.mkdirs()
    return Room.databaseBuilder<FilmDatabase>(name = File(dir, "films.db").absolutePath)
}
