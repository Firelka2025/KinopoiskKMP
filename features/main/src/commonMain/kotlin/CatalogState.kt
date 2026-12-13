package cinema.main

import cinema.domain.*

data class CatalogState(
    val films: List<Film> = emptyList(),
    val next: Int? = 1,
    val busy: Boolean = false,
    val failure: Failure? = null
) {
    fun added(page: Page, number: Int) = copy(
        films = (films + page.films).distinctBy { it.id },
        next = if (page.films.isEmpty() || number >= page.totalPages) null else number + 1,
        busy = false, failure = null
    )
}
