package bg.uni_plovdiv.fmi.movietracker

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import bg.uni_plovdiv.fmi.movietracker.data.local.AppDatabase
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun crud_roundTrip() = runBlocking {
        val dao = db.movieDao()
        val id = dao.insert(Movie(title = "Up", remoteId = 1, status = MovieStatus.WATCHED))
        assertEquals("Up", dao.getById(id)!!.title)
        assertTrue(dao.existsByRemoteId(1))
        assertEquals(1, dao.observeByStatus(MovieStatus.WATCHED).first().size)

        dao.update(dao.getById(id)!!.copy(title = "Up!"))
        assertEquals("Up!", dao.getById(id)!!.title)

        dao.delete(dao.getById(id)!!)
        assertNull(dao.getById(id))
    }
}
