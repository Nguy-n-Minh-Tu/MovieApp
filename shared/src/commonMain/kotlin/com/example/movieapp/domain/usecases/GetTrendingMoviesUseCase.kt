package com.example.movieapp.domain.usecases

import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.repository.MovieRepository

class GetTrendingMoviesUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke() : Result<List<Movie>> {
        return repository.getTrendingMovies()
    }
}