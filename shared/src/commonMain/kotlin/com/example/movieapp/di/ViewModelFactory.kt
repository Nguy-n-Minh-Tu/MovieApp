package com.example.movieapp.di

import com.example.movieapp.presentation.movieinfo.MovieInfoViewModel
import com.example.movieapp.presentation.showmovie.ShowMovieViewModel

object ViewModelFactory {
    
    fun createShowMovieViewModel(): ShowMovieViewModel {
        val httpClient = AppModule.provideHttpClient()
        val apiService = AppModule.provideMovieApiService(httpClient)
        val repository = AppModule.provideMovieRepository(apiService)
        val getMoviesUseCase = AppModule.provideGetMoviesUseCase(repository)
        val getTrendingMoviesUseCase = AppModule.provideGetTrendingMovieUseCase(repository)

        
        return AppModule.provideShowMovieViewModel(getMoviesUseCase, getTrendingMoviesUseCase)
    }
    
    fun createMovieInfoViewModel(): MovieInfoViewModel {
        val httpClient = AppModule.provideHttpClient()
        val apiService = AppModule.provideMovieApiService(httpClient)
        val repository = AppModule.provideMovieRepository(apiService)
        val useCase = AppModule.provideGetMovieInfoUseCase(repository)
        
        return AppModule.provideMovieInfoViewModel(useCase)
    }
}

