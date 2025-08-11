package com.example.movieapp.platform.network

import com.example.movieapp.data.model.MovieInfoDto
import com.example.movieapp.data.model.MoviesResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.parameter

class MovieApiService(
    private val httpClient: HttpClient
) : MovieApi {
    override suspend fun getMovies(movieName: String): MoviesResponse {
        return try {
            httpClient.get("${NetworkConfig.BASE_URL}${NetworkConfig.Endpoints.SEARCH_MOVIES}") {
                headers {
                    append(NetworkConfig.HeaderParams.AUTHORIZATION, "Bearer ${NetworkConfig.API_KEY}")
                    append(NetworkConfig.HeaderParams.ACCEPT, NetworkConfig.HeaderValues.ACCEPT)
                }
                parameter(NetworkConfig.QueryParams.LANGUAGE, NetworkConfig.QueryValues.LANGUAGE)
                parameter(NetworkConfig.QueryParams.PAGE, NetworkConfig.QueryValues.PAGE)
                parameter(NetworkConfig.QueryParams.QUERY, movieName)
            }.body()
        } catch (e: Exception) {
            throw NetworkException("Failed to fetch movies: ${e.message}")
        }
    }

    override suspend fun getTrendingMovies(): MoviesResponse {
        return try {
            httpClient.get("${NetworkConfig.BASE_URL}${NetworkConfig.Endpoints.TRENDING_MOVIES}") {
                headers {
                    append(NetworkConfig.HeaderParams.AUTHORIZATION, "Bearer ${NetworkConfig.API_KEY}")
                    append(NetworkConfig.HeaderParams.ACCEPT, NetworkConfig.HeaderValues.ACCEPT)
                }
                parameter(NetworkConfig.QueryParams.LANGUAGE, NetworkConfig.QueryValues.LANGUAGE)
                parameter(NetworkConfig.QueryParams.PAGE, NetworkConfig.QueryValues.PAGE)
            }.body()
        } catch (e: Exception) {
            throw NetworkException("Failed to fetch trending movies: ${e.message}")
        }
    }

    override suspend fun getMovieInfo(movieId: String): MovieInfoDto {
        return try {
            httpClient.get("${NetworkConfig.BASE_URL}${NetworkConfig.Endpoints.MOVIE_DETAILS.replace("{movie_id}", movieId)}") {
                headers {
                    append(NetworkConfig.HeaderParams.AUTHORIZATION, "Bearer ${NetworkConfig.API_KEY}")
                    append(NetworkConfig.HeaderParams.ACCEPT, NetworkConfig.HeaderValues.ACCEPT)
                }
                parameter(NetworkConfig.QueryParams.LANGUAGE, NetworkConfig.QueryValues.LANGUAGE)
            }.body()
        } catch (e: Exception) {
            throw NetworkException("Failed to fetch movie info: ${e.message}")
        }
    }
}
