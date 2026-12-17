package ru.kinoatlas.shared

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.kinoatlas.db.MovieDatabase
import ru.kinoatlas.db.MovieStore
import ru.kinoatlas.detail.DetailViewModel
import ru.kinoatlas.domain.*
import ru.kinoatlas.favorites.FavoritesViewModel
import ru.kinoatlas.main.CatalogViewModel
import ru.kinoatlas.network.createSource
import ru.kinoatlas.network.demoMode

private fun dataModule(database: MovieDatabase) = module {
    single<MovieSource> { createSource() }
    single { MovieStore(database) }
    single<MovieRepository> {
        CachedMovieRepository(get(), get(), if (demoMode) "demo" else "top250")
    }
}

private val domainModule = module {
    factory { GetMovies(get()) }
    factory { GetMovie(get()) }
    factory { GetFavoriteIds(get()) }
    factory { GetFavorites(get()) }
    factory { SetFavorite(get()) }
}

private val mainModule = module { viewModel { CatalogViewModel(get()) } }
private val detailModule = module { viewModel { DetailViewModel(get()) } }
private val favoritesModule = module { viewModel { FavoritesViewModel(get(), get(), get()) } }

fun appModules(database: MovieDatabase) =
    listOf(dataModule(database), domainModule, mainModule, detailModule, favoritesModule)
