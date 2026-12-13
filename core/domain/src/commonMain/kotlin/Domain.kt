package cinema.domain

data class Film(
    val id: Int, val title: String, val year: Int?, val poster: String?,
    val rating: Double?, val description: String? = null, val favorite: Boolean = false
)
data class Page(val films: List<Film>, val totalPages: Int)
interface Remote {
    suspend fun page(number: Int): Page
    suspend fun film(id: Int): Film
}
interface Repository {
    fun favorites(): kotlinx.coroutines.flow.Flow<androidx.paging.PagingData<Film>>
    suspend fun save(id: Int, enabled: Boolean)
    suspend fun catalog(page: Int): Page
    suspend fun details(id: Int): Film
}
class GetCatalog(private val repository: Repository) {
    suspend operator fun invoke(page: Int) = repository.catalog(page)
}
class GetFilm(private val repository: Repository) {
    suspend operator fun invoke(id: Int) = repository.details(id)
}
val domainModule = org.koin.dsl.module {
    factory { GetCatalog(get()) }
    factory { GetFilm(get()) }
    factory { SaveFilm(get()) }
    factory { GetFavorites(get()) }
}
class MissingKey : IllegalStateException()

enum class Failure { KEY, GENERAL }
fun Exception.failure() = if (this is MissingKey) Failure.KEY else Failure.GENERAL
class SaveFilm(private val repo: Repository) {
    suspend operator fun invoke(id: Int, enabled: Boolean) = repo.save(id, enabled)
}
class GetFavorites(private val repo: Repository) {
    operator fun invoke() = repo.favorites()
}
