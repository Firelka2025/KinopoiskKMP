package cinema.network

import kotlin.test.*

class FilmTest {
    @Test fun titleFallback() {
        assertEquals("Original", FilmDto(1, nameOriginal = "Original").model().title)
        assertEquals("#2", FilmDto(2).model().title)
    }
}
