package bg.uni_plovdiv.fmi.movietracker.data.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import bg.uni_plovdiv.fmi.movietracker.domain.ThemeMode

/** Пази избраната тема в SharedPreferences, за да остане след рестарт. */
class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = ThemeMode.fromName(prefs.getString(KEY_THEME, null))
        set(value) = prefs.edit { putString(KEY_THEME, value.name) }

    fun apply() {
        AppCompatDelegate.setDefaultNightMode(themeMode.nightMode)
    }

    private companion object {
        const val FILE_NAME = "settings"
        const val KEY_THEME = "theme_mode"
    }
}
