package com.example.movieapp.presentation.movieinfo

import com.example.movieapp.domain.model.MovieInfo
import com.example.movieapp.domain.usecases.GetMovieInfoUseCase
import com.rickclephas.kmp.observableviewmodel.ViewModel
import com.rickclephas.kmp.observableviewmodel.launch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MovieInfoState(
    val movie: MovieInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class MovieInfoEvent {
    data class LoadMovieInfo(val movieId: String) : MovieInfoEvent()
}

class MovieInfoViewModel(
    private val getMovieInfoUseCase: GetMovieInfoUseCase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _state = MutableStateFlow(MovieInfoState())
    val state: StateFlow<MovieInfoState> = _state.asStateFlow()

    fun onEvent(event: MovieInfoEvent) {
        when (event) {
            is MovieInfoEvent.LoadMovieInfo -> loadMovieInfo(event.movieId)
        }
    }

    private fun loadMovieInfo(movieId: String) {
        viewModelScope.launch(dispatcher) {
            _state.update { it.copy(isLoading = true, error = null) }
            
            getMovieInfoUseCase.invoke(movieId)
                .onSuccess { movieInfo ->
                    _state.update { it.copy(movie = movieInfo, isLoading = false) }
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            error = exception.message ?: "Failed to load movie info", 
                            isLoading = false 
                        ) 
                    }
                }
        }
    }
}
