package bg.uni_plovdiv.fmi.movietracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus

@Entity(
    tableName = "movies",
    indices = [Index(value = ["remote_id"], unique = true)],
)
data class Movie(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "remote_id") val remoteId: Long? = null,
    val title: String,
    val year: String? = null,
    val genre: String? = null,
    @ColumnInfo(name = "poster_url") val posterUrl: String? = null,
    val overview: String? = null,
    val status: MovieStatus = MovieStatus.WATCHLIST,
    val rating: Int = 0,
    val note: String = "",
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)
