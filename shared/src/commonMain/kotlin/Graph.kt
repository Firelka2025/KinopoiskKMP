package cinema
import cinema.main.mainModule
import cinema.detail.detailModule
import cinema.favorites.favoritesModule
import cinema.domain.domainModule
import cinema.network.networkModule
import org.koin.dsl.koinApplication

internal fun initKoin(key: String) = koinApplication {
    modules(networkModule(key), cinema.db.databaseModule, domainModule, mainModule, detailModule, favoritesModule)
}.koin
