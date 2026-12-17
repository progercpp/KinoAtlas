package ru.kinoatlas.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.kinoatlas.domain.GetFavoriteIds
import ru.kinoatlas.domain.GetFavorites
import ru.kinoatlas.domain.SetFavorite

class FavoritesViewModel(
    favoriteIds: GetFavoriteIds,
    favorites: GetFavorites,
    private val save: SetFavorite,
) : ViewModel() {
    val ids = favoriteIds()
    val movies = favorites(Int.MAX_VALUE, 0)
    fun setFavorite(id: Int, value: Boolean) {
        viewModelScope.launch { save(id, value) }
    }
}
