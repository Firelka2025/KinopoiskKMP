package cinema.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cinema.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class MainModel(private val catalog: GetCatalog) : ViewModel() {
    private val current = MutableStateFlow(CatalogState())
    val state = current.asStateFlow()
    init { loadNextPage() }
    fun loadNextPage() {
        val old = current.value
        val number = old.next ?: return
        if (old.busy || !current.compareAndSet(old, old.copy(busy = true, failure = null))) return
        viewModelScope.launch {
            try { current.value = old.added(catalog(number), number) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { current.value = old.copy(failure = e.failure()) }
        }
    }
}
val mainModule = module { viewModel { MainModel(get()) } }
