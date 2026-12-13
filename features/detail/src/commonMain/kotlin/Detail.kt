package cinema.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cinema.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

data class DetailState(val film: Film? = null, val busy: Boolean = true, val error: Failure? = null)
class DetailModel(private val id: Int, private val getFilm: GetFilm, private val save: SaveFilm) : ViewModel() {
    private val current = MutableStateFlow(DetailState())
    val state = current.asStateFlow()
    init { refresh() }
    fun refresh() = run { getFilm(id) }
    fun toggle() {
        val film = current.value.film ?: return
        if (current.value.busy) return
        run {
            save(id, !film.favorite)
            film.copy(favorite = !film.favorite)
        }
    }
    private fun run(action: suspend () -> Film) {
        current.value = current.value.copy(busy = true, error = null)
        viewModelScope.launch {
            try { current.value = DetailState(action(), busy = false) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { current.value = current.value.copy(busy = false, error = e.failure()) }
        }
    }
}
val detailModule = module { viewModel { (id: Int) -> DetailModel(id, get(), get()) } }
