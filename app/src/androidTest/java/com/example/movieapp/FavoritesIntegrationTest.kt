package com.example.movieapp

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.core.database.PreferencesManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesIntegrationTest {

    private lateinit var preferencesManager: PreferencesManager

    @Before
    fun setup() {
        preferencesManager = PreferencesManager(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun `add and remove favorite should persist correctly`() = runTest {
        // Given
        val movieId = "tt001"

        // When - Add favorite
        preferencesManager.addFavorite(movieId)

        // Then - Check if added
        var isFavorite = preferencesManager.isFavorite(movieId)
        assertTrue(isFavorite)

        // When - Remove favorite
        preferencesManager.removeFavorite(movieId)

        // Then - Check if removed
        isFavorite = preferencesManager.isFavorite(movieId)
        assertFalse(isFavorite)
    }

    @Test
    fun `getFavorites should return all added favorites`() = runTest {
        // Given
        val movieIds = listOf("tt001", "tt002", "tt003")

        // When
        movieIds.forEach { id ->
            preferencesManager.addFavorite(id)
        }

        // Then
        var favorites = emptySet<String>()
        preferencesManager.getFavorites().collect { favs ->
            favorites = favs
        }

        assertEquals(3, favorites.size)
        assertTrue(favorites.containsAll(movieIds))

        // Cleanup
        movieIds.forEach { id ->
            preferencesManager.removeFavorite(id)
        }
    }
}