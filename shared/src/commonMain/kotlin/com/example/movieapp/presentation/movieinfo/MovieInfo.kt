package com.example.movieapp.presentation.movieinfo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieInfo
import com.example.movieapp.platform.generateImageLoader
import com.seiko.imageloader.LocalImageLoader
import com.seiko.imageloader.ui.AutoSizeImage

class MovieInfo {
    companion object{
        @Composable
        fun MovieInfoScreen(
            selectedMovie : Movie?,
            movieInfoViewModel: MovieInfoViewModel,
            onBackPressed: () -> Unit,
            modifier: Modifier = Modifier
        ) {
            if(selectedMovie != null) {
                val movieInfoState = movieInfoViewModel.state.collectAsState()

                // Load movie info when screen is displayed
                LaunchedEffect(selectedMovie.id) {
                    movieInfoViewModel.onEvent(MovieInfoEvent.LoadMovieInfo(selectedMovie.id))
                }

                Column(modifier = modifier.fillMaxSize().padding(top = 40.dp)) {
                    // Top bar with back button and refresh
                    TopBar(
                        onBackPressed = onBackPressed
                    )

                    // Content based on state
                    when {
                        movieInfoState.value.isLoading -> {
                            LoadingState()
                        }
                        movieInfoState.value.error != null -> {
                            ErrorState(
                                error = movieInfoState.value.error!!,
                                onRetry = { movieInfoViewModel.onEvent(MovieInfoEvent.LoadMovieInfo(selectedMovie.id)) }
                            )
                        }
                        movieInfoState.value.movie != null -> {
                            MovieInfoContent(movie = movieInfoState.value.movie!!)
                        }
                        else -> {
                            EmptyState()
                        }
                    }
                }
            } else {
                // Handle case when selectedMovie is null
                Column(modifier = modifier.fillMaxSize()) {
                    TopBar(
                        onBackPressed = onBackPressed
                    )
                    EmptyState()
                }
            }
        }

        @Composable
        private fun TopBar(
            onBackPressed: () -> Unit
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                
                Text(
                    text = "Movie Details",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        @Composable
        private fun LoadingState() {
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
                        text = "Loading movie details...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        @Composable
        private fun ErrorState(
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
        private fun EmptyState() {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No movie information found",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        @Composable
        private fun MovieInfoContent(movie: MovieInfo) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Movie header with poster and basic info
                MovieHeader(movie = movie)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Movie overview
                MovieOverview(movie = movie)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Key details
                KeyDetails(movie = movie)
                
                // Genres (only if available)
                if (movie.genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    GenresSection(genres = movie.genres)
                }
            }
        }

        @Composable
        private fun MovieHeader(movie: MovieInfo) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Movie poster
                if (movie.posterPath != null) {
                    CompositionLocalProvider(
                        LocalImageLoader provides remember { generateImageLoader() },
                    ) {
                        AutoSizeImage(
                            movie.posterPath,
                            contentDescription = "Movie poster",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                }
                
                // Movie basic info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (movie.originalTitle != movie.title) {
                        Text(
                            text = "Original: ${movie.originalTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Released: ${movie.releaseDate}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Text(
                        text = "Runtime: ${movie.runtime} minutes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Text(
                        text = "Rating: ${movie.voteAverage}/10",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    
                    if (movie.tagline.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"${movie.tagline}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        @Composable
        private fun MovieOverview(movie: MovieInfo) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = movie.overview,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        @Composable
        private fun KeyDetails(movie: MovieInfo) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Key details in a grid-like layout
                    DetailRow("Status", movie.status)
                    DetailRow("Popularity", movie.popularity.toString())
                    
                    if (movie.imdbId != null) {
                        DetailRow("IMDB ID", movie.imdbId)
                    }
                }
            }
        }

        @Composable
        private fun DetailRow(label: String, value: String) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "$label:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(100.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        @Composable
        private fun GenresSection(genres: List<com.example.movieapp.domain.model.Genre>) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Genres",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Display genres in a horizontal flow
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        genres.forEach { genre ->
                            Text(
                                text = genre.name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        fun getScreenName() : String {
            return "MovieInfoScreen"
        }
    }
}