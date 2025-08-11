package com.example.movieapp.presentation.showmovie

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.usecases.GetMoviesUseCase
import com.example.movieapp.domain.usecases.GetTrendingMoviesUseCase
import com.rickclephas.kmp.observableviewmodel.ViewModel
import com.rickclephas.kmp.observableviewmodel.launch
import kotlinx.coroutines.CoroutineDispatcher

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

data class ShowMovieState(
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val from : String? = null
)

sealed class ShowMovieEvent {
    object LoadTrendingMovies : ShowMovieEvent()
    data class SearchMovies(val query: String) : ShowMovieEvent()
    data class MovieSelected(val movie: Movie) : ShowMovieEvent()
}

class ShowMovieViewModel(
    private val getMoviesUseCase: GetMoviesUseCase,
    private val getTrendingMoviesUseCase: GetTrendingMoviesUseCase,
    private val dispatcher : CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    //State for search bar
    var query by mutableStateOf("")
    fun updateQuery(input: String) {
        query = input
        if (input.isNotBlank()) {
            onEvent(ShowMovieEvent.SearchMovies(input))
        } else {
            onEvent(ShowMovieEvent.LoadTrendingMovies)
        }
    }
    
    init {
        viewModelScope.launch(dispatcher) {
            onEvent(ShowMovieEvent.LoadTrendingMovies)
        }
    }
    
    private val _state = MutableStateFlow(ShowMovieState())
    val state: StateFlow<ShowMovieState> = _state.asStateFlow()
    
    fun onEvent(event: ShowMovieEvent) {
        when (event) {
            is ShowMovieEvent.LoadTrendingMovies -> loadTrendingMovies()
            is ShowMovieEvent.SearchMovies -> searchMovies(event.query)
            is ShowMovieEvent.MovieSelected -> handleMovieSelection(event.movie)
        }
    }

    private var trendingMoviesCache = emptyList<Movie>()
    private fun loadTrendingMovies() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            withContext(dispatcher) {
                if(trendingMoviesCache.isEmpty()) {
                    val result = getTrendingMoviesUseCase.invoke()
                    if(result.isSuccess) {
                        val listTrendingMovie = result.getOrDefault(emptyList())
                        trendingMoviesCache = listTrendingMovie
                        _state.update { it.copy(movies = listTrendingMovie, isLoading = false, from = "trending") }
                    } else {
                        _state.update { it.copy(isLoading = false, error = "Cannot load trending movies!") }
                    }
                } else {
                    _state.update { it.copy(movies = trendingMoviesCache, isLoading = false, from = "trending") }
                }
            }
        }
    }

    private fun searchMovies(movieName: String) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            withContext(dispatcher) {
                val result = getMoviesUseCase.invoke(movieName)
                if(result.isSuccess) {
                    val listMovie = result.getOrDefault(emptyList())
                    _state.update { it.copy(movies = listMovie, isLoading = false, from = "search") }
                } else {
                    _state.update { it.copy(isLoading = false, error = "Cannot search movie. Please try again!") }
                }
            }
        }
    }

    private val _uiEvent = MutableStateFlow<Movie?>(null)
    val uiEvent = _uiEvent.asStateFlow()
    private fun handleMovieSelection(movie: Movie) {
        _uiEvent.value = movie
    }

    fun resetUiEvent() {
        _uiEvent.value = null
    }
}
