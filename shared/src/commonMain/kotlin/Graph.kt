package cinema
import cinema.main.mainModule
import cinema.detail.detailModule
import cinema.favorites.favoritesModule
import cinema.domain.domainModule
import org.koin.core.context.startKoin
fun initKoin() = startKoin {
    modules(domainModule, mainModule, detailModule, favoritesModule)
}
