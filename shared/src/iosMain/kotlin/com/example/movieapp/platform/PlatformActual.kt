package com.example.movieapp.platform

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.example.movieapp.di.ViewModelFactory
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.presentation.movieinfo.MovieInfo
import com.example.movieapp.presentation.showmovie.ShowMovie
import com.seiko.imageloader.ImageLoader
import com.seiko.imageloader.component.setupDefaultComponents
import com.seiko.imageloader.intercept.bitmapMemoryCacheConfig
import com.seiko.imageloader.intercept.imageMemoryCacheConfig
import com.seiko.imageloader.intercept.painterMemoryCacheConfig
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSLog
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

actual object MainApplication{
    @Composable
    actual fun MainApp(context : Any) {
        SetUpNavigation(context)
    }
}

fun MainAppViewController(context: Any) = ComposeUIViewController {
    MainApplication.MainApp(context)
}

@Composable
actual fun SetUpNavigation(context : Any) {
    val selectedMovie = remember { mutableStateOf<Movie?>(null) }

    // Create ViewModels once and share them
    val showMovieViewModel = remember { ViewModelFactory.createShowMovieViewModel() }
    val movieInfoViewModel = remember { ViewModelFactory.createMovieInfoViewModel() }

    Column(modifier = Modifier.fillMaxSize()) {
        when (selectedMovie.value) {
            null -> {
                ShowMovie.ShowMovieScreen(
                    showMovieViewModel,
                    onMovieSelected = { movie ->
                        selectedMovie.value = movie
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                MovieInfo.MovieInfoScreen(
                    selectedMovie.value!!,
                    movieInfoViewModel,
                    onBackPressed = {
                        selectedMovie.value = null
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

actual fun generateImageLoader(): ImageLoader {
    return ImageLoader {
        components {
            setupDefaultComponents()
        }
        interceptor {
            // cache 32MB bitmap
            bitmapMemoryCacheConfig {
                maxSize(32 * 1024 * 1024) // 32MB
            }
            // cache 50 image
            imageMemoryCacheConfig {
                maxSize(50)
            }
            // cache 50 painter
            painterMemoryCacheConfig {
                maxSize(50)
            }
            diskCacheConfig {
                directory(getCacheDir().toPath().resolve("image_cache"))
                maxSizeBytes(512L * 1024 * 1024) // 512MB
            }
        }
    }
}

private fun getCacheDir(): String {
    return NSSearchPathForDirectoriesInDomains(
        NSCachesDirectory,
        NSUserDomainMask,
        true).first() as String
}

actual inline fun logMessage(tag: String, message: () -> String) {
    NSLog("[$tag] ${message()}")
}