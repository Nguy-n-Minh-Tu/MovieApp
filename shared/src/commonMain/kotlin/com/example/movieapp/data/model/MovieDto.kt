package com.example.movieapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDto(
    val id: String,
    val title: String,
    val overview: String,
    @SerialName("poster_path")
    val posterPath: String?,
    @SerialName("release_date")
    val releaseDate: String,
    @SerialName("vote_average")
    val voteAverage: Double,
    @SerialName("vote_count")
    val voteCount: Int,
    @SerialName("genre_ids")
    val genreIds: List<Int> = emptyList()
)

@Serializable
data class MovieInfoDto(
    val id: String,
    val title: String,
    @SerialName("original_title")
    val originalTitle: String,
    val overview: String,
    @SerialName("poster_path")
    val posterPath: String?,
    @SerialName("backdrop_path")
    val backdropPath: String?,
    @SerialName("release_date")
    val releaseDate: String,
    val runtime: Int,
    @SerialName("vote_average")
    val voteAverage: Double,
    @SerialName("vote_count")
    val voteCount: Int,
    val popularity: Double,
    val status: String,
    val tagline: String,
    val budget: Long,
    val revenue: Long,
    val adult: Boolean,
    val video: Boolean,
    @SerialName("imdb_id")
    val imdbId: String?,
    val homepage: String?,
    val genres: List<GenreDto>,
    @SerialName("production_companies")
    val productionCompanies: List<ProductionCompanyDto>,
    @SerialName("production_countries")
    val productionCountries: List<ProductionCountryDto>,
    @SerialName("spoken_languages")
    val spokenLanguages: List<SpokenLanguageDto>,
    @SerialName("origin_country")
    val originCountry: List<String>
)

@Serializable
data class GenreDto(
    val id: Int,
    val name: String
)

@Serializable
data class ProductionCompanyDto(
    val id: Int,
    val name: String,
    @SerialName("logo_path")
    val logoPath: String?,
    @SerialName("origin_country")
    val originCountry: String
)

@Serializable
data class ProductionCountryDto(
    @SerialName("iso_3166_1")
    val iso31661: String,
    val name: String
)

@Serializable
data class SpokenLanguageDto(
    @SerialName("iso_639_1")
    val iso6391: String,
    val name: String,
    @SerialName("english_name")
    val englishName: String
)
