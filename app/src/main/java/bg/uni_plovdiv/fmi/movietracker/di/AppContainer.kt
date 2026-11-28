package bg.uni_plovdiv.fmi.movietracker.di

import android.content.Context
import bg.uni_plovdiv.fmi.movietracker.BuildConfig
import bg.uni_plovdiv.fmi.movietracker.data.local.AppDatabase
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieApi
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Dependency Injection контейнер (manual DI / constructor injection).
 * Създава зависимостите веднъж и ги подава на Repository и ViewModel-ите.
 */
interface AppContainer {
    val movieRepository: MovieRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private val movieApi: MovieApi by lazy {
        Retrofit.Builder()
            .baseUrl(MovieApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApi::class.java)
    }

    private val database: AppDatabase by lazy { AppDatabase.getInstance(context) }

    override val movieRepository: MovieRepository by lazy {
        DefaultMovieRepository(database.movieDao(), movieApi)
    }
}
