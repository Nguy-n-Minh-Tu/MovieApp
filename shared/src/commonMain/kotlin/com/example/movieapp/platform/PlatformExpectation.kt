package com.example.movieapp.platform

import androidx.compose.runtime.Composable
import com.seiko.imageloader.ImageLoader

expect object MainApplication{
    @Composable
    fun MainApp(context: Any)
}

@Composable
expect fun SetUpNavigation(context : Any)

expect fun generateImageLoader(): ImageLoader

expect inline fun logMessage(tag: String, message: () -> String)