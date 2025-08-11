package com.example.movieapp.platform.network

object NetworkConfig {
    const val BASE_URL = "https://api.themoviedb.org"
    const val IMAGE_URL = "https://image.tmdb.org/t/p/w185"
    const val API_KEY = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI2NGIwMTkyNmZhYTg2ODRlMmJiY2ZkZTI4ZTgwNTZkOSIsIm5iZiI6MTc0OTcxNjc2OC4xNDksInN1YiI6IjY4NGE4ZjIwNzBlODY4Yjg4MGIwZDNiNCIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.7DDv7c1TnQJn7KI9gAbBK-8R37JOBt7eQmB9-nqlePM"
    
    // API Endpoints
    object Endpoints {
        const val TRENDING_MOVIES = "/3/trending/movie/day"
        const val MOVIE_DETAILS = "/3/movie/{movie_id}"
        const val SEARCH_MOVIES = "/3/search/movie"
    }

    object HeaderParams {
        const val AUTHORIZATION = "Authorization"
        const val ACCEPT = "accept"
    }

    object HeaderValues {
        const val ACCEPT = "application/json"
    }
    // Query Parameters
    object QueryParams {
        const val LANGUAGE = "language"
        const val PAGE = "page"
        const val QUERY = "query"
    }

    object QueryValues {
        const val LANGUAGE = "en-US"
        const val PAGE = "1"
    }
}

