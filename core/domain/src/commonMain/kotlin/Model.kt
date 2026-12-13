package cinema.domain

data class Film(
    val id: Int, val title: String, val year: Int?, val poster: String?,
    val rating: Double?, val description: String? = null, val favorite: Boolean = false
)
data class Page(val films: List<Film>, val totalPages: Int)
class MissingKey : IllegalStateException()

enum class Failure { KEY, GENERAL }
fun Exception.failure() = if (this is MissingKey) Failure.KEY else Failure.GENERAL
