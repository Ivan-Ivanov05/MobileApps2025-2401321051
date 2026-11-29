package bg.uni_plovdiv.fmi.movietracker.domain

import androidx.appcompat.app.AppCompatDelegate

/** Избор на тема от потребителя. SYSTEM следва настройката на телефона. */
enum class ThemeMode(val nightMode: Int) {
    SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
    DARK(AppCompatDelegate.MODE_NIGHT_YES),
    ;

    companion object {
        /** Неизвестна или липсваща стойност → SYSTEM. */
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}
