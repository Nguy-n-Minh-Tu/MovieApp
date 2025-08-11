package com.example.movieapp.domain.usecases

import com.example.movieapp.domain.model.MovieInfo
import com.example.movieapp.domain.repository.MovieRepository

class GetMovieInfoUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movieId: String): Result<MovieInfo> {
        return repository.getMovieInfo(movieId)
    }
}
