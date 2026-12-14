package cinema.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MigrationTest {
    @Test
    fun versionOneUpgradesAndRetainsFavoritesAfterReopen() = runBlocking {
        val dir = Files.createTempDirectory("filmdeck-test-").toFile()
        val path = dir.resolve("v1.db").absolutePath
        val driver = BundledSQLiteDriver()
        fun open() = Room.databaseBuilder<FilmDatabase>(name = path).setDriver(driver).build()
        try {
            // Create a real v1 SQLite file before opening it through the production Room database.
            val legacy = driver.open(path)
            try {
                legacy.execSQL(
                    """CREATE TABLE films (
                        id INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, year INTEGER,
                        poster TEXT, rating REAL, description TEXT
                    )"""
                )
                legacy.execSQL("INSERT INTO films VALUES (7, 'Seven', 1995, NULL, 8.2, 'A thriller')")
                legacy.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
                legacy.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '94c9bddf2cc3378418940dcb77e5cbd0')")
                legacy.execSQL("PRAGMA user_version = 1")
            } finally {
                legacy.close()
            }

            val upgraded = open()
            try {
                val dao = upgraded.films()
                val film = assertNotNull(dao.find(7))
                assertEquals(FilmEntity(7, "Seven", 1995, null, 8.2, "A thriller", false), film)
                dao.favorite(7, true)
            } finally {
                upgraded.close()
            }

            val check = driver.open(path)
            try {
                val version = check.prepare("PRAGMA user_version")
                try {
                    assertTrue(version.step())
                    assertEquals(2L, version.getLong(0))
                } finally {
                    version.close()
                }
            } finally {
                check.close()
            }

            val reopened = open()
            try {
                assertTrue(assertNotNull(reopened.films().find(7)).favorite)
            } finally {
                reopened.close()
            }
        } finally {
            dir.deleteRecursively()
        }
    }
}
