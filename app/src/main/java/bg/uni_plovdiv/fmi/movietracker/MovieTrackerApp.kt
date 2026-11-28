package bg.uni_plovdiv.fmi.movietracker

import android.app.Application
import bg.uni_plovdiv.fmi.movietracker.di.AppContainer
import bg.uni_plovdiv.fmi.movietracker.di.DefaultAppContainer

class MovieTrackerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
