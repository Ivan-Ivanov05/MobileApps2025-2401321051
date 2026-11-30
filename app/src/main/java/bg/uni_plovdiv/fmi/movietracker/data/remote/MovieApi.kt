package bg.uni_plovdiv.fmi.movietracker.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * REST клиент към публичното iTunes Search API (не изисква API ключ).
 * Пример: https://itunes.apple.com/search?term=inception&media=movie&entity=movie&country=US
 *
 * `country` се подава изрично, за да не зависи магазинът от IP адреса на потребителя.
 * `media`/`entity` може да са null – тогава Retrofit не ги изпраща (търсене без филтър).
 */
interface MovieApi {
    @GET("search")
    suspend fun searchMovies(
        @Query("term") term: String,
        @Query("media") media: String? = MEDIA_MOVIE,
        @Query("entity") entity: String? = MEDIA_MOVIE,
        @Query("limit") limit: Int = 25,
        @Query("country") country: String = DEFAULT_COUNTRY,
    ): SearchResponseDto

    companion object {
        const val BASE_URL = "https://itunes.apple.com/"
        const val DEFAULT_COUNTRY = "US"
        const val MEDIA_MOVIE = "movie"
    }
}
