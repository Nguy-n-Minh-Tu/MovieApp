package com.example.movieapp.presentation.showmovie

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.platform.generateImageLoader
import com.seiko.imageloader.LocalImageLoader
import com.seiko.imageloader.ui.AutoSizeImage

class ShowMovie {
    companion object{
        @Composable
        fun ShowMovieScreen(
            showMovieViewModel: ShowMovieViewModel,
            onMovieSelected: (Movie) -> Unit,
            modifier : Modifier
        ){
            val movieSelectedState = showMovieViewModel.uiEvent.collectAsState()
            LaunchedEffect(movieSelectedState.value) {
                if(movieSelectedState.value != null) {
                    onMovieSelected(movieSelectedState.value!!)
                    showMovieViewModel.resetUiEvent()
                }
            }

            val showMovieState = showMovieViewModel.state.collectAsState()
            Column(verticalArrangement = Arrangement.Top,
                modifier = modifier
                    .padding(top = 60.dp, bottom = 20.dp, start = 10.dp, end = 10.dp)) {
                SearchBar(
                    query = showMovieViewModel.query,
                    onQueryChange = { query -> showMovieViewModel.updateQuery(query) },
                    modifier = Modifier
                )

                when {
                    showMovieState.value.isLoading && showMovieState.value.movies.isEmpty() -> {
                        LoadingState()
                    }
                    showMovieState.value.error != null && showMovieState.value.movies.isEmpty() -> {
                        ErrorState(
                            error = showMovieState.value.error!!,
                            onRetry = { showMovieViewModel.onEvent(ShowMovieEvent.LoadTrendingMovies) }
                        )
                    }
                    showMovieState.value.movies.isEmpty() -> {
                        EmptyState()
                    }
                    else -> {
                        Text(
                            text = if(showMovieState.value.from == "trending") "Trending Movies" else "Search Result",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        )
                        // Show movies list
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(showMovieState.value.movies) { movie ->
                                MovieItem(
                                    movie,
                                    onMovieSelected = {
                                        showMovieViewModel.onEvent(ShowMovieEvent.MovieSelected(movie))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        fun getScreenName() : String {
            return "ShowMovieScreen"
        }

        @Composable
        fun SearchBar(
            query: String,
            onQueryChange: (String) -> Unit,
            modifier: Modifier = Modifier,
            placeholder: String = "Search..."
        ) {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    placeholder = { Text(text = placeholder) },
                    textStyle = LocalTextStyle.current.copy(color = Color.Black),
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp)
                )
            }
        }

        @Composable
        fun LoadingState() {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Loading movies...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        @Composable
        fun ErrorState(
            error: String,
            onRetry: () -> Unit
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Oops! Something went wrong",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(onClick = onRetry) {
                    Text("Try Again")
                }
            }
        }

        @Composable
        fun EmptyState() {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No movies found",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        @Composable
        fun MovieItem(
            movie : Movie,
            onMovieSelected :() -> Unit,
            modifier: Modifier = Modifier
        ) {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                                    .clickable {
                    onMovieSelected()
                }
            ) {
                if(movie.posterPath != null) {
                    CompositionLocalProvider(
                        LocalImageLoader provides remember { generateImageLoader() },
                    ) {
                        AutoSizeImage(
                            movie.posterPath,
                            contentDescription = "Poster",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Text(text = " ${movie.title}", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Release: ${movie.releaseDate}", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "Vote: ${movie.voteAverage}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}