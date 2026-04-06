package com.example.movieapp.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.Result
import com.example.core.database.PreferencesManager
import com.example.core.network.MovieSummary
import com.example.core.network.OmdbApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val apiService: OmdbApiService,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _favorites = MutableStateFlow<Result<List<MovieSummary>>>(Result.Loading)
    val favorites: StateFlow<Result<List<MovieSummary>>> = _favorites

    fun loadFavorites() {
        viewModelScope.launch {
            _favorites.value = Result.Loading
            try {
                val favoriteIds = getFavoriteIds()
                val favoriteMovies = mutableListOf<MovieSummary>()

                for (id in favoriteIds) {
                    try {
                        val details = apiService.getMovieDetails(id)
                        val movieSummary = MovieSummary(
                            imdbID = details.imdbID,
                            Title = details.Title,
                            Year = details.Year,
                            Poster = details.Poster,
                            Type = "movie"
                        )
                        favoriteMovies.add(movieSummary)
                    } catch (e: Exception) {
                        // Skip movies that can't be loaded
                    }
                }
                _favorites.value = Result.Success(favoriteMovies)
            } catch (e: Exception) {
                _favorites.value = Result.Error(e)
            }
        }
    }

    fun removeFromFavorites(imdbId: String) {
        viewModelScope.launch {
            preferencesManager.removeFavorite(imdbId)
            loadFavorites() // Reload the list
        }
    }

    private suspend fun getFavoriteIds(): Set<String> {
        var result = emptySet<String>()
        preferencesManager.getFavorites().collect { favorites ->
            result = favorites
        }
        return result
    }
}