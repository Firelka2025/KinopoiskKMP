package cinema.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import cinema.domain.GetFavorites
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class FavoritesModel(read: GetFavorites) : ViewModel() {
    val state = read().cachedIn(viewModelScope)
}
val favoritesModule = module { viewModel { FavoritesModel(get()) } }
