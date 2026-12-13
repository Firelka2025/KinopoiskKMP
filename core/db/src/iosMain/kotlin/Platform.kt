package cinema.db
import androidx.room.Room
import platform.Foundation.*
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
internal actual fun databaseBuilder(): androidx.room.RoomDatabase.Builder<FilmDatabase> {
    val dir = NSFileManager.defaultManager.URLForDirectory(NSDocumentDirectory, NSUserDomainMask, null, true, null)
    return Room.databaseBuilder<FilmDatabase>(name = requireNotNull(dir?.path) + "/films.db")
}
