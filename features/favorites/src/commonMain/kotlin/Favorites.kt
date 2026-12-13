package cinema.favorites
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class FavoritesModel : ViewModel() {
    val state = MutableStateFlow<List<cinema.domain.Film>>(emptyList())
}
val favoritesModule = module { viewModel { FavoritesModel() } }
