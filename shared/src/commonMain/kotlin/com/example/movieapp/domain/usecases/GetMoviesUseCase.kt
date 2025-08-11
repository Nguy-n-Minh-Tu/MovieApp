package com.example.movieapp.domain.usecases

import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.repository.MovieRepository

class GetMoviesUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movieName : String): Result<List<Movie>> {
        return repository.getMovies(movieName)
    }
}
