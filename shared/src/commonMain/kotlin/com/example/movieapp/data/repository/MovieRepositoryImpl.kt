package com.example.movieapp.data.repository

import com.example.movieapp.data.model.MovieDto
import com.example.movieapp.data.model.MovieInfoDto
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieInfo
import com.example.movieapp.domain.repository.MovieRepository
import com.example.movieapp.platform.network.MovieApi
import com.example.movieapp.platform.network.NetworkConfig

class MovieRepositoryImpl(
    private val api: MovieApi
) : MovieRepository {

    override suspend fun getMovies(movieName : String): Result<List<Movie>> {
        return try {
            val response = api.getMovies(movieName)
            val movies = response.results.map { it.toDomain() }
            Result.success(movies)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTrendingMovies(): Result<List<Movie>> {
        return try{
            val response = api.getTrendingMovies()
            val movies = response.results.map { it.toDomain() }
            Result.success(movies)
        } catch (e : Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMovieInfo(movieId: String): Result<MovieInfo> {
        return try {
            val movieInfoDto = api.getMovieInfo(movieId)
            val movieInfo = movieInfoDto.toDomain()
            Result.success(movieInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun MovieDto.toDomain(): Movie {
        return Movie(
            id = id,
            title = title,
            overview = overview,
            posterPath = NetworkConfig.IMAGE_URL + posterPath,
            releaseDate = releaseDate,
            voteAverage = voteAverage,
            voteCount = voteCount,
            genreIds = genreIds
        )
    }

    private fun MovieInfoDto.toDomain(): MovieInfo {
        return MovieInfo(
            id = id,
            title = title,
            originalTitle = originalTitle,
            overview = overview,
            posterPath = posterPath?.let { NetworkConfig.IMAGE_URL + it },
            backdropPath = backdropPath?.let { "https://image.tmdb.org/t/p/original$it" },
            releaseDate = releaseDate,
            runtime = runtime,
            voteAverage = voteAverage,
            voteCount = voteCount,
            popularity = popularity,
            status = status,
            tagline = tagline,
            budget = budget,
            revenue = revenue,
            adult = adult,
            video = video,
            imdbId = imdbId,
            homepage = homepage,
            genres = genres.map { it.toDomain() },
            productionCompanies = productionCompanies.map { it.toDomain() },
            productionCountries = productionCountries.map { it.toDomain() },
            spokenLanguages = spokenLanguages.map { it.toDomain() },
            originCountry = originCountry
        )
    }

    private fun com.example.movieapp.data.model.GenreDto.toDomain(): com.example.movieapp.domain.model.Genre {
        return com.example.movieapp.domain.model.Genre(
            id = id,
            name = name
        )
    }

    private fun com.example.movieapp.data.model.ProductionCompanyDto.toDomain(): com.example.movieapp.domain.model.ProductionCompany {
        return com.example.movieapp.domain.model.ProductionCompany(
            id = id,
            name = name,
            logoPath = logoPath?.let { "https://image.tmdb.org/t/p/original$it" },
            originCountry = originCountry
        )
    }

    private fun com.example.movieapp.data.model.ProductionCountryDto.toDomain(): com.example.movieapp.domain.model.ProductionCountry {
        return com.example.movieapp.domain.model.ProductionCountry(
            iso31661 = iso31661,
            name = name
        )
    }

    private fun com.example.movieapp.data.model.SpokenLanguageDto.toDomain(): com.example.movieapp.domain.model.SpokenLanguage {
        return com.example.movieapp.domain.model.SpokenLanguage(
            iso6391 = iso6391,
            name = name,
            englishName = englishName
        )
    }
}
