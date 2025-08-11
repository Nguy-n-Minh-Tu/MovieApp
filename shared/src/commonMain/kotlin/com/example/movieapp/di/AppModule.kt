package com.example.movieapp.di

import com.example.movieapp.data.repository.MovieRepositoryImpl
import com.example.movieapp.domain.repository.MovieRepository
import com.example.movieapp.domain.usecases.GetMovieInfoUseCase
import com.example.movieapp.domain.usecases.GetMoviesUseCase
import com.example.movieapp.domain.usecases.GetTrendingMoviesUseCase
import com.example.movieapp.presentation.movieinfo.MovieInfoViewModel
import com.example.movieapp.presentation.showmovie.ShowMovieViewModel
import com.example.movieapp.platform.network.MovieApi
import com.example.movieapp.platform.network.MovieApiService
import com.example.movieapp.platform.network.HttpClient

object AppModule {
    
    // HTTP Client
    fun provideHttpClient(): io.ktor.client.HttpClient {
        return HttpClient.create()
    }
    
    // API Service
    fun provideMovieApiService(httpClient: io.ktor.client.HttpClient): MovieApi {
        return MovieApiService(httpClient)
    }
    
    // Repository
    fun provideMovieRepository(api: MovieApi): MovieRepository {
        return MovieRepositoryImpl(api)
    }
    
    // Use Cases
    fun provideGetMoviesUseCase(repository: MovieRepository): GetMoviesUseCase {
        return GetMoviesUseCase(repository)
    }
    
    fun provideGetMovieInfoUseCase(repository: MovieRepository): GetMovieInfoUseCase {
        return GetMovieInfoUseCase(repository)
    }

    fun provideGetTrendingMovieUseCase(repository: MovieRepository) : GetTrendingMoviesUseCase {
        return GetTrendingMoviesUseCase(repository)
    }
    
    // ViewModels
    fun provideShowMovieViewModel(getMoviesUseCase: GetMoviesUseCase,
                                  getTrendingMoviesUseCase: GetTrendingMoviesUseCase): ShowMovieViewModel {
        return ShowMovieViewModel(getMoviesUseCase, getTrendingMoviesUseCase)
    }
    
    fun provideMovieInfoViewModel(getMovieInfoUseCase: GetMovieInfoUseCase): MovieInfoViewModel {
        return MovieInfoViewModel(getMovieInfoUseCase)
    }
}
