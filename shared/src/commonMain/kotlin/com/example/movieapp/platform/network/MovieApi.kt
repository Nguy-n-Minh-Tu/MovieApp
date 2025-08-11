package com.example.movieapp.platform.network

import com.example.movieapp.data.model.MovieInfoDto
import com.example.movieapp.data.model.MoviesResponse

interface MovieApi {
    suspend fun getMovies(movieName : String): MoviesResponse
    suspend fun getTrendingMovies() : MoviesResponse
    suspend fun getMovieInfo(movieId: String): MovieInfoDto
}
