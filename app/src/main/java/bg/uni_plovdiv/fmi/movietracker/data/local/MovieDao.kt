package bg.uni_plovdiv.fmi.movietracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE status = :status ORDER BY updated_at DESC")
    fun observeByStatus(status: MovieStatus): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE id = :id")
    fun observeById(id: Long): Flow<Movie?>

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getById(id: Long): Movie?

    @Query("SELECT COUNT(*) > 0 FROM movies WHERE remote_id = :remoteId")
    suspend fun existsByRemoteId(remoteId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(movie: Movie): Long

    @Update
    suspend fun update(movie: Movie)

    @Delete
    suspend fun delete(movie: Movie)
}
