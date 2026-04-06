package com.example.movieapp.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.Result
import com.example.core.database.PreferencesManager
import com.example.core.network.MovieDetails
import com.example.core.network.OmdbApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val apiService: OmdbApiService,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _movieDetails = MutableStateFlow<Result<MovieDetails>>(Result.Loading)
    val movieDetails: StateFlow<Result<MovieDetails>> = _movieDetails

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    fun loadMovieDetails(imdbId: String) {
        viewModelScope.launch {
            _movieDetails.value = Result.Loading
            try {
                val details = apiService.getMovieDetails(imdbId)
                _movieDetails.value = Result.Success(details)
            } catch (e: Exception) {
                _movieDetails.value = Result.Error(e)
            }
        }
    }

    fun checkFavoriteStatus(imdbId: String) {
        viewModelScope.launch {
            val favorite = preferencesManager.isFavorite(imdbId)
            _isFavorite.value = favorite
        }
    }

    fun toggleFavorite(imdbId: String) {
        viewModelScope.launch {
            val currentStatus = _isFavorite.value
            if (currentStatus) {
                preferencesManager.removeFavorite(imdbId)
                _isFavorite.value = false
            } else {
                preferencesManager.addFavorite(imdbId)
                _isFavorite.value = true
            }
        }
    }
}