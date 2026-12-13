package cinema.detail
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class DetailModel : ViewModel() {
    val state = MutableStateFlow<List<cinema.domain.Film>>(emptyList())
}
val detailModule = module { viewModel { DetailModel() } }
