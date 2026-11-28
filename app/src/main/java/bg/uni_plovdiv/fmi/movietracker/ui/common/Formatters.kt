package bg.uni_plovdiv.fmi.movietracker.ui.common

import android.widget.ImageView
import bg.uni_plovdiv.fmi.movietracker.R
import coil.load

fun subtitleOf(year: String?, genre: String?): String =
    listOfNotNull(year?.takeIf { it.isNotBlank() }, genre?.takeIf { it.isNotBlank() })
        .joinToString(" • ")

fun ImageView.loadPoster(url: String?) {
    if (url.isNullOrBlank()) {
        setImageResource(R.drawable.ic_movie)
        return
    }
    load(url) {
        crossfade(true)
        placeholder(R.drawable.ic_movie)
        error(R.drawable.ic_movie)
    }
}
