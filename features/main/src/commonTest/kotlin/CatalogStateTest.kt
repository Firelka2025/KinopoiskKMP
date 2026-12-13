package cinema.main

import cinema.domain.*
import kotlin.test.*

class CatalogStateTest {
    private fun film(id: Int) = Film(id, "Film $id", null, null, null)

    @Test fun distinctFilmsAndLastPage() {
        val first = CatalogState().added(Page(listOf(film(1), film(2)), 2), 1)
        assertEquals(2, first.next)
        val last = first.added(Page(listOf(film(2), film(3)), 2), 2)
        assertEquals(listOf(1, 2, 3), last.films.map { it.id })
        assertNull(last.next)
    }

    @Test fun emptyPageStopsLoading() {
        assertNull(CatalogState().added(Page(emptyList(), 4), 1).next)
    }
}
