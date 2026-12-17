package ru.kinoatlas.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.io.path.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest

class DesktopMigrationTest : MovieMigrationTest() {
    private val directory = createTempDirectory("kinoatlas-migration")

    override val helper = MigrationTestHelper(
        schemaDirectoryPath = Path("schemas"),
        databasePath = directory.resolve(DATABASE_NAME),
        driver = BundledSQLiteDriver(),
        databaseClass = MovieDatabase::class,
    )

    @AfterTest
    fun cleanUp() {
        directory.toFile().deleteRecursively()
    }
}
