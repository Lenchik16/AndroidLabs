package com.example.moviecatalog.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var movieDao: MovieDao

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        movieDao = database.movieDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetAllMovies_returnsOrderedByIdDesc() = runBlocking {
        movieDao.insert(Movie(title = "Начало", genre = "Фантастика", rating = 9, isWatched = true))
        movieDao.insert(Movie(title = "Матрица", genre = "Фантастика", rating = 10, isWatched = false))

        val movies = movieDao.getAllMovies().first()

        assertEquals(2, movies.size)
        assertEquals("Матрица", movies[0].title)
        assertEquals("Начало", movies[1].title)
    }

    @Test
    fun updateAndToggleWatched_persistsChanges() = runBlocking {
        movieDao.insert(Movie(title = "Дюна", genre = "Фантастика", rating = 8, isWatched = false))
        val inserted = movieDao.getAllMovies().first().single()

        val toggled = inserted.copy(
            title = "Дюна: Часть вторая",
            rating = 9,
            isWatched = !inserted.isWatched
        )
        movieDao.update(toggled)

        val updated = movieDao.getAllMovies().first().single()
        assertEquals("Дюна: Часть вторая", updated.title)
        assertEquals(9, updated.rating)
        assertTrue(updated.isWatched)
    }

    @Test
    fun deleteMovie_removesMovie() = runBlocking {
        movieDao.insert(Movie(title = "Престиж", genre = "Триллер", rating = 9, isWatched = true))
        val inserted = movieDao.getAllMovies().first().single()

        movieDao.delete(inserted)

        val movies = movieDao.getAllMovies().first()
        assertTrue(movies.isEmpty())
    }

    @Test
    fun getMoviesByWatched_filtersTrueAndFalse() = runBlocking {
        movieDao.insert(Movie(title = "Просмотренный", genre = "Драма", rating = 8, isWatched = true))
        movieDao.insert(Movie(title = "Непросмотренный", genre = "Комедия", rating = 7, isWatched = false))

        val watched = movieDao.getMoviesByWatched(true).first()
        val unwatched = movieDao.getMoviesByWatched(false).first()

        assertEquals(1, watched.size)
        assertEquals("Просмотренный", watched.single().title)
        assertEquals(1, unwatched.size)
        assertEquals("Непросмотренный", unwatched.single().title)
    }
}
