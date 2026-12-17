package ru.kinoatlas.shared

import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.dsl.koinApplication
import ru.kinoatlas.main.CatalogViewModel
import ru.kinoatlas.detail.DetailViewModel
import ru.kinoatlas.favorites.FavoritesViewModel

class GraphTest {
    @Test fun resolvesAllFeatures() {
        val app = koinApplication { modules(appModules) }
        try {
            assertNotNull(app.koin.get<CatalogViewModel>())
            assertNotNull(app.koin.get<DetailViewModel>())
            assertNotNull(app.koin.get<FavoritesViewModel>())
        } finally {
            app.close()
        }
    }
}
