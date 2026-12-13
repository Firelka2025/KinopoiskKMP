package cinema.domain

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
class SaveFilm(private val repo: Repository) {
    suspend operator fun invoke(id: Int, enabled: Boolean) = repo.save(id, enabled)
}
class GetFavorites(private val repo: Repository) {
    operator fun invoke() = repo.favorites()
}
