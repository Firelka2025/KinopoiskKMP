package cinema.main
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class MainModel : ViewModel() {
    val state = MutableStateFlow<List<cinema.domain.Film>>(emptyList())
}
val mainModule = module { viewModel { MainModel() } }
