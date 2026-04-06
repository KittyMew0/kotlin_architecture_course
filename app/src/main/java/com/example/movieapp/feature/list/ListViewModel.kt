package com.example.movieapp.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.Result
import com.example.core.network.MovieSummary
import com.example.core.network.OmdbApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListViewModel @Inject constructor(
    private val apiService: OmdbApiService
) : ViewModel() {

    private val _movies = MutableStateFlow<Result<List<MovieSummary>>>(Result.Loading)
    val movies: StateFlow<Result<List<MovieSummary>>> = _movies

    fun searchMovies(query: String) {
        viewModelScope.launch {
            _movies.value = Result.Loading
            try {
                val response = apiService.searchMovies(query)
                if (response.Response == "True") {
                    _movies.value = Result.Success(response.Search ?: emptyList())
                } else {
                    _movies.value = Result.Error(Exception(response.Error ?: "Unknown error"))
                }
            } catch (e: Exception) {
                _movies.value = Result.Error(e)
            }
        }
    }
}