package com.example.movieapp

import com.example.core.common.Result
import com.example.core.network.MovieSummary
import com.example.core.network.MovieSearchResponse
import com.example.core.network.OmdbApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelTest {

    private lateinit var viewModel: ListViewModel
    private lateinit var apiService: OmdbApiService
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        apiService = mock(OmdbApiService::class.java)
        viewModel = ListViewModel(apiService)
    }

    @Test
    fun `searchMovies should return success when API returns movies`() = runTest {
        // Given
        val mockMovies = listOf(
            MovieSummary("tt001", "Movie 1", "2020", "poster1.jpg", "movie"),
            MovieSummary("tt002", "Movie 2", "2021", "poster2.jpg", "movie")
        )
        val response = MovieSearchResponse(mockMovies, "2", "True", null)

        `when`(apiService.searchMovies("batman")).thenReturn(response)

        // When
        viewModel.searchMovies("batman")
        advanceUntilIdle()

        // Then
        val result = viewModel.movies.value
        assertTrue(result is Result.Success)
        assertEquals(2, (result as Result.Success).data.size)
        assertEquals("Movie 1", result.data[0].Title)
    }

    @Test
    fun `searchMovies should return error when API fails`() = runTest {
        // Given
        `when`(apiService.searchMovies("batman")).thenThrow(RuntimeException("Network error"))

        // When
        viewModel.searchMovies("batman")
        advanceUntilIdle()

        // Then
        val result = viewModel.movies.value
        assertTrue(result is Result.Error)
    }
}