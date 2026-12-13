package cinema.db

import androidx.room.*
import androidx.paging.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import cinema.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.*
import org.koin.dsl.module

@Entity(tableName = "films")
data class FilmEntity(
    @PrimaryKey val id: Int, val title: String, val year: Int?, val poster: String?,
    val rating: Double?, val description: String?,
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false
) {
    fun model() = Film(id, title, year, poster, rating, description, favorite)
}

@Dao
interface FilmDao {
    @Query("SELECT * FROM films WHERE id = :id")
    suspend fun find(id: Int): FilmEntity?

    @Query("SELECT * FROM films WHERE favorite = 1 ORDER BY id DESC")
    fun favorites(): PagingSource<Int, FilmEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(row: FilmEntity)

    @Query("UPDATE films SET title=:title, year=:year, poster=:poster, rating=:rating, description=COALESCE(:description,description) WHERE id=:id")
    suspend fun refresh(id: Int, title: String, year: Int?, poster: String?, rating: Double?, description: String?)

    @Transaction
    suspend fun cache(films: List<Film>) {
        for (f in films) {
            insert(FilmEntity(f.id, f.title, f.year, f.poster, f.rating, f.description))
            refresh(f.id, f.title, f.year, f.poster, f.rating, f.description)
        }
    }
    @Query("UPDATE films SET favorite=:enabled WHERE id=:id")
    suspend fun favorite(id: Int, enabled: Boolean)
}

@Database(entities = [FilmEntity::class], version = 2, exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)])
@ConstructedBy(FilmDatabaseConstructor::class)
abstract class FilmDatabase : RoomDatabase() { abstract fun films(): FilmDao }

@Suppress("KotlinNoActualForExpect")
expect object FilmDatabaseConstructor : RoomDatabaseConstructor<FilmDatabase> {
    override fun initialize(): FilmDatabase
}

internal expect fun databaseBuilder(): RoomDatabase.Builder<FilmDatabase>

private class LocalRepository(private val remote: Remote, private val dao: FilmDao) : Repository {
    override suspend fun catalog(page: Int): Page {
        val result = remote.page(page)
        dao.cache(result.films)
        return result
    }
    override suspend fun details(id: Int): Film {
        val local = dao.find(id)
        if (local != null && (local.favorite || local.description != null)) return local.model()
        try {
            dao.cache(listOf(remote.film(id)))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            return local?.model() ?: throw e
        }
        return checkNotNull(dao.find(id)).model()
    }
    override fun favorites() = Pager(PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false)) {
        dao.favorites()
    }.flow.map { rows -> rows.map { it.model() } }
    override suspend fun save(id: Int, enabled: Boolean) = dao.favorite(id, enabled)
}

val databaseModule = module {
    single {
        databaseBuilder().setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO).build()
    }
    single { get<FilmDatabase>().films() }
    single<Repository> { LocalRepository(get(), get()) }
}
