package com.example.movieapp.domain.repository

import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieInfo

interface MovieRepository {
    suspend fun getMovies(movieName : String): Result<List<Movie>>
    suspend fun getTrendingMovies() : Result<List<Movie>>
    suspend fun getMovieInfo(movieId: String): Result<MovieInfo>
}
