package bg.uni_plovdiv.fmi.movietracker.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * REST клиент към публичното iTunes Search API (не изисква API ключ).
 * Пример: https://itunes.apple.com/search?term=inception&media=movie&entity=movie
 */
interface MovieApi {
    @GET("search")
    suspend fun searchMovies(
        @Query("term") term: String,
        @Query("media") media: String = "movie",
        @Query("entity") entity: String = "movie",
        @Query("limit") limit: Int = 25,
    ): SearchResponseDto

    companion object {
        const val BASE_URL = "https://itunes.apple.com/"
    }
}
