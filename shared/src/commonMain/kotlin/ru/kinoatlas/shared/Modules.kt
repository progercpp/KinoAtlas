package ru.kinoatlas.shared

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.kinoatlas.main.CatalogViewModel
import ru.kinoatlas.detail.DetailViewModel
import ru.kinoatlas.favorites.FavoritesViewModel
import ru.kinoatlas.domain.*
import ru.kinoatlas.network.createSource

val dataModule = module {
    single<MovieSource> { createSource() }
    single { MovieRepository(get()) }
}

val domainModule = module {
    factory { GetMovies(get()) }
    factory { GetMovie(get()) }
}

val mainModule = module { viewModel { CatalogViewModel(get()) } }
val detailModule = module { viewModel { DetailViewModel(get()) } }
val favoritesModule = module { viewModel { FavoritesViewModel() } }

val appModules = listOf(dataModule, domainModule, mainModule, detailModule, favoritesModule)
