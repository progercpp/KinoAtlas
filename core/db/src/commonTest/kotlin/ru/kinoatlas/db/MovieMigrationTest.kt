package ru.kinoatlas.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.execSQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Платформе остаётся выбрать путь к JSON-схемам и временному файлу базы.
abstract class MovieMigrationTest {
    protected abstract val helper: MigrationTestHelper

    @Test
    fun migrationFrom1To2PreservesCatalogAndSetsFavoriteToFalse() {
        helper.createDatabase(1).use { db ->
            db.execSQL("""
                INSERT INTO films (kinopoiskId, title, originalTitle, genres, countries, description, poster)
                VALUES (17, 'Солярис', '', 'фантастика', 'СССР', 'Экспедиция', '')
            """)
            db.execSQL("INSERT INTO catalogs (feed, totalPages) VALUES ('top', 3)")
            db.execSQL("INSERT INTO catalog_entries (feed, page, position, filmId) VALUES ('top', 2, 0, 17)")
        }

        // Ручные миграции не передаём. Должна сработать AutoMigration из MovieDatabase.
        helper.runMigrationsAndValidate(2, emptyList()).use { db ->
            db.prepare("""
                SELECT f.title, f.favorite, f.favoriteOrder, f.description
                FROM catalog_entries e JOIN films f ON f.kinopoiskId = e.filmId
                WHERE e.feed = 'top' AND e.page = 2 AND e.position = 0
            """).use { row ->
                assertTrue(row.step())
                assertEquals("Солярис", row.getText(0))
                assertEquals(0L, row.getLong(1))
                assertEquals(0L, row.getLong(2))
                assertEquals("Экспедиция", row.getText(3))
                assertFalse(row.step())
            }
        }
    }
}
