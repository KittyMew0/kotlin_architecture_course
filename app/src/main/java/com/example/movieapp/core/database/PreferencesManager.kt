package com.example.movieapp.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.prefs.Preferences
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites_store")

@Singleton
class PreferencesManager @Inject constructor(
    private val context: Context
) {
    private val favoritesKey = stringSetPreferencesKey("favorite_movies")

    suspend fun addFavorite(imdbId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites + imdbId
        }
    }

    suspend fun removeFavorite(imdbId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites - imdbId
        }
    }

    fun getFavorites(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[favoritesKey] ?: emptySet()
        }
    }

    suspend fun isFavorite(imdbId: String): Boolean {
        val favorites = getFavoritesSnapshot()
        return favorites.contains(imdbId)
    }

    private suspend fun getFavoritesSnapshot(): Set<String> {
        var result = emptySet<String>()
        context.dataStore.data.collect { preferences ->
            result = preferences[favoritesKey] ?: emptySet()
        }
        return result
    }
}