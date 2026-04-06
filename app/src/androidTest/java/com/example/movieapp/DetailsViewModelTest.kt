package com.example.movieapp

package com.example.feature.details

import com.example.core.common.Result
import com.example.core.database.PreferencesManager
import com.example.core.network.MovieDetails
import com.example.core.network.OmdbApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class DetailsViewModelTest {

    private lateinit var viewModel: DetailsViewModel
    private lateinit var apiService: OmdbApiService
    private lateinit var preferencesManager: PreferencesManager
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        apiService = mock(OmdbApiService::class.java)
        preferencesManager = mock(PreferencesManager::class.java)
        viewModel = DetailsViewModel(apiService, preferencesManager)
    }

    @Test
    fun `loadMovieDetails should return success when API returns details`() = runTest {
        // Given
        val mockDetails = MovieDetails(
            imdbID = "tt001",
            Title = "Test Movie",
            Year = "2020",
            Rated = "PG-13",
            Released = "2020-01-01",
            Runtime = "120 min",
            Genre = "Action",
            Director = "John Doe",
            Writer = "Jane Doe",
            Actors = "Actor 1, Actor 2",
            Plot = "Test plot",
            Poster = "poster.jpg",
            imdbRating = "8.5",
            imdbVotes = "1000"
        )

        `when`(apiService.getMovieDetails("tt001")).thenReturn(mockDetails)

        // When
        viewModel.loadMovieDetails("tt001")
        advanceUntilIdle()

        // Then
        val result = viewModel.movieDetails.value
        assertTrue(result is Result.Success)
        assertEquals("Test Movie", (result as Result.Success).data.Title)
    }

    @Test
    fun `toggleFavorite should add to favorites when not favorite`() = runTest {
        // Given
        `when`(preferencesManager.isFavorite("tt001")).thenReturn(false)

        // When
        viewModel.checkFavoriteStatus("tt001")
        advanceUntilIdle()
        viewModel.toggleFavorite("tt001")
        advanceUntilIdle()

        // Then
        verify(preferencesManager, times(1)).addFavorite("tt001")
        assertTrue(viewModel.isFavorite.value)
    }
}