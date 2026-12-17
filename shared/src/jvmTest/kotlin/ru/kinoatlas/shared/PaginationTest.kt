package ru.kinoatlas.shared

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import ru.kinoatlas.domain.*
import ru.kinoatlas.main.CatalogViewModel
import ru.kinoatlas.favorites.FavoritesViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class PaginationTest {
    private val repository = Pages()

    @BeforeTest fun prepare() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun finish() = Dispatchers.resetMain()

    @Test fun noDuplicateRequestsAndStopAtLastPage() = runTest {
        val vm = CatalogViewModel(GetMovies(repository))
        repeat(5) { vm.loadNextPage() }
        advanceUntilIdle()
        assertEquals(listOf(1), repository.requests)
        vm.loadNextPage()
        advanceUntilIdle()
        vm.loadNextPage()
        advanceUntilIdle()
        assertEquals(listOf(1, 2), repository.requests)
        assertFalse(vm.state.value.hasNext)
        assertEquals(listOf(1, 2, 3), vm.state.value.movies.map { it.id })
    }

    @Test fun favoritesRequestOnlyTheNextSlice() = runTest {
        val vm = FavoritesViewModel(GetFavoriteIds(repository), GetFavorites(repository), SetFavorite(repository))
        vm.observe()
        advanceUntilIdle()
        assertEquals(12, vm.state.value.movies.size)
        repeat(3) { vm.loadNextPage() }
        advanceUntilIdle()
        assertEquals(14, vm.state.value.movies.size)
        assertEquals(listOf(0, 12), repository.offsets)
        assertFalse(vm.state.value.hasNext)
        assertFalse(vm.state.value.loading)
    }

    private class Pages : MovieRepository {
        val requests = mutableListOf<Int>()
        val offsets = mutableListOf<Int>()
        val films = (1..14).map { Movie(it, "Film $it") }
        override fun catalog(page: Int) = flow {
            requests.add(page)
            val slice = films.drop(page - 1).take(2)
            emit(MoviePage(slice, page, 2))
            emit(MoviePage(slice, page, 2))
        }
        override fun favoriteIds() = flowOf((1..14).toSet())
        override fun favorites(limit: Int, offset: Int) = flow {
            offsets.add(offset)
            emit(films.drop(offset).take(limit))
        }
        override fun details(id: Int) = flowOf(films[id - 1])
        override suspend fun setFavorite(id: Int, value: Boolean) = Unit
    }
}
