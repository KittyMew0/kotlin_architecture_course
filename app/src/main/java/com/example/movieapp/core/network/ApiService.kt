package com.example.movieapp.core.network

import retrofit2.http.GET
import retrofit2.http.Query

interface OmdbApiService {
    @GET("/")
    suspend fun searchMovies(
        @Query("s") query: String,
        @Query("apikey") apiKey: String = "50dec836"
    ): MovieSearchResponse

    @GET("/")
    suspend fun getMovieDetails(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String = "50dec836"
    ): MovieDetails
}

data class MovieSearchResponse(
    val Search: List<MovieSummary>?,
    val totalResults: String?,
    val Response: String,
    val Error: String?
)

data class MovieSummary(
    val imdbID: String,
    val Title: String,
    val Year: String,
    val Poster: String,
    val Type: String
)

data class MovieDetails(
    val imdbID: String,
    val Title: String,
    val Year: String,
    val Rated: String,
    val Released: String,
    val Runtime: String,
    val Genre: String,
    val Director: String,
    val Writer: String,
    val Actors: String,
    val Plot: String,
    val Poster: String,
    val imdbRating: String,
    val imdbVotes: String
)