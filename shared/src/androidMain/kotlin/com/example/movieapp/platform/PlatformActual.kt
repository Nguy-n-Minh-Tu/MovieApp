package com.example.movieapp.platform

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.movieapp.di.ViewModelFactory
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.presentation.movieinfo.MovieInfo
import com.example.movieapp.presentation.showmovie.ShowMovie
import com.seiko.imageloader.ImageLoader
import com.seiko.imageloader.cache.memory.maxSizePercent
import com.seiko.imageloader.component.setupDefaultComponents
import com.seiko.imageloader.intercept.bitmapMemoryCacheConfig
import com.seiko.imageloader.intercept.imageMemoryCacheConfig
import com.seiko.imageloader.intercept.painterMemoryCacheConfig
import com.seiko.imageloader.option.androidContext
import okio.Path.Companion.toOkioPath

private lateinit var appContext: Context
fun initPlatformContext(context: Context) {
    appContext = context.applicationContext
}
actual object MainApplication{
    @Composable
    actual fun MainApp(context: Any) {
        initPlatformContext(context as Context)
        SetUpNavigation(context)
    }
}

@Composable
actual fun SetUpNavigation(context : Any) {
    val navController = rememberNavController()
    val selectedMovie = remember { mutableStateOf<Movie?>(null) }
    
    // Create ViewModels once and share them
    val showMovieViewModel = remember { ViewModelFactory.createShowMovieViewModel() }
    val movieInfoViewModel = remember { ViewModelFactory.createMovieInfoViewModel() }
    
    NavHost(navController = navController, startDestination = ShowMovie.getScreenName()) {
        composable(route = ShowMovie.getScreenName()) {
            ShowMovie.ShowMovieScreen(
                showMovieViewModel,
                onMovieSelected = { movie ->
                    selectedMovie.value = movie
                    navController.navigate(route = MovieInfo.getScreenName())
                },
                modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
            )
        }
        composable(route = MovieInfo.getScreenName()) {
            selectedMovie.value?.let { movie ->
                MovieInfo.MovieInfoScreen(
                    movie,
                    movieInfoViewModel,
                    onBackPressed = {
                        navController.popBackStack()
                    },
                    modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                )
            }
        }
    }
}

actual fun generateImageLoader(): ImageLoader {
    return ImageLoader {
        options {
            androidContext(appContext)
        }
        components {
            setupDefaultComponents()
        }
        interceptor {
            // cache 25% memory bitmap
            bitmapMemoryCacheConfig {
                maxSizePercent(appContext, 0.25)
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
                directory(appContext.cacheDir.resolve("image_cache").toOkioPath())
                maxSizeBytes(512L * 1024 * 1024) // 512MB
            }
        }
    }
}

actual inline fun logMessage(tag: String, message: () -> String) {
    Log.e(tag, message())
}