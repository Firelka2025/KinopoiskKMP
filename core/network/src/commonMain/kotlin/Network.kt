package cinema.network

import cinema.domain.*
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.dsl.module

@Serializable internal data class FilmDto(
    val kinopoiskId: Int, val nameRu: String? = null, val nameOriginal: String? = null,
    val nameEn: String? = null, val year: Int? = null, val posterUrl: String? = null,
    val ratingKinopoisk: Double? = null, val description: String? = null
) {
    fun model() = Film(kinopoiskId, nameRu ?: nameOriginal ?: nameEn ?: "#$kinopoiskId",
        year, posterUrl, ratingKinopoisk, description)
}
@Serializable private data class Response(val items: List<FilmDto>, val totalPages: Int)

internal class KinopoiskApi(private val key: String, private val client: HttpClient) : Remote {
    private suspend inline fun <reified T> request(path: String, page: Int? = null): T {
        if (key.isBlank()) throw MissingKey()
        return client.get("https://kinopoiskapiunofficial.tech/api/v2.2/$path") {
            header("X-API-KEY", key)
            if (page != null) parameter("page", page)
        }.body()
    }
    override suspend fun page(number: Int): Page {
        val dto = request<Response>("films", number)
        return Page(dto.items.map { it.model() }, dto.totalPages)
    }
    override suspend fun film(id: Int) = request<FilmDto>("films/$id").model()
}

fun networkModule(key: String) = module {
    single {
        HttpClient {
            expectSuccess = true
            followRedirects = false
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            install(HttpTimeout) { requestTimeoutMillis = 20000 }
        }
    }
    single<Remote> { KinopoiskApi(key, get()) }
    single<Repository> { OnlineRepository(get()) }
}

private class OnlineRepository(private val remote: Remote) : Repository {
    override suspend fun catalog(page: Int) = remote.page(page)
    override suspend fun details(id: Int) = remote.film(id)
}
