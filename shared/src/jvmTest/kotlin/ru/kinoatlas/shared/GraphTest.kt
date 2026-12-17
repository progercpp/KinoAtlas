package ru.kinoatlas.shared

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.dsl.koinApplication
import ru.kinoatlas.db.MovieDatabase
import ru.kinoatlas.main.CatalogViewModel
import ru.kinoatlas.detail.DetailViewModel
import ru.kinoatlas.favorites.FavoritesViewModel

class GraphTest {
    @Test fun resolvesAllFeatures() {
        val db = Room.inMemoryDatabaseBuilder<MovieDatabase>().setDriver(BundledSQLiteDriver()).build()
        val app = koinApplication { modules(appModules(db)) }
        try {
            assertNotNull(app.koin.get<CatalogViewModel>())
            assertNotNull(app.koin.get<DetailViewModel>())
            assertNotNull(app.koin.get<FavoritesViewModel>())
        } finally {
            app.close()
            db.close()
        }
    }
}
