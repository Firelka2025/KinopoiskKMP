package cinema.favorites
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cinema.domain.*
import kotlinx.coroutines.flow.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class FavoritesModel(read: GetFavorites) : ViewModel() {
    val state = read().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
val favoritesModule = module { viewModel { FavoritesModel(get()) } }
