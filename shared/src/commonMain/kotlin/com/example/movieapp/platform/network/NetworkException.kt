package com.example.movieapp.platform.network

class NetworkException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

