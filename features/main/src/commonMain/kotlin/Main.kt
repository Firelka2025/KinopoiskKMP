package cinema.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cinema.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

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
class MainModel(private val catalog: GetCatalog) : ViewModel() {
    private val current = MutableStateFlow(CatalogState())
    val state = current.asStateFlow()
    init { loadNextPage() }
    fun loadNextPage() {
        val old = current.value
        val number = old.next ?: return
        if (old.busy || !current.compareAndSet(old, old.copy(busy = true, failure = null))) return
        viewModelScope.launch {
            try { current.value = old.added(catalog(number), number).copy(next = null) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { current.value = old.copy(failure = e.failure()) }
        }
    }
}
val mainModule = module { viewModel { MainModel(get()) } }
