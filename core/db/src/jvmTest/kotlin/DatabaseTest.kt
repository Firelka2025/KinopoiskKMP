package cinema.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import cinema.domain.Film
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class DatabaseTest {
    @Test fun catalogRefreshPreservesFavoriteAndSynopsis() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder<FilmDatabase>()
            .setDriver(BundledSQLiteDriver()).build()
        try {
            val dao = db.films()
            val film = Film(7, "Seven", 1995, null, 8.2, "A thriller")
            dao.cache(listOf(film))
            dao.favorite(7, true)
            dao.cache(listOf(film.copy(description = null)))
            assertEquals(film.copy(favorite = true), dao.find(7)?.model())
            dao.favorite(7, false)
            assertEquals(false, dao.find(7)?.favorite)
        } finally {
            db.close()
        }
    }
}
