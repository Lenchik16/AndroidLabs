package com.example.moviecatalog.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieValidationTest {

    @Test
    fun validateMovieInput_trimsFieldsAndKeepsValidValues() {
        val movie = validateMovieInput(
            id = 5,
            title = "  Начало  ",
            genre = " Фантастика ",
            rating = 9,
            isWatched = true
        )

        assertEquals(5L, movie?.id)
        assertEquals("Начало", movie?.title)
        assertEquals("Фантастика", movie?.genre)
        assertEquals(9, movie?.rating)
        assertEquals(true, movie?.isWatched)
    }

    @Test
    fun validateMovieInput_blankTitleReturnsNull() {
        val movie = validateMovieInput(
            title = "   ",
            genre = "Драма",
            rating = 8,
            isWatched = false
        )

        assertNull(movie)
    }

    @Test
    fun validateMovieInput_blankGenreReturnsNull() {
        val movie = validateMovieInput(
            title = "Интерстеллар",
            genre = "   ",
            rating = 8,
            isWatched = false
        )

        assertNull(movie)
    }

    @Test
    fun validateMovieInput_clampsRatingBelowMinToOne() {
        val zeroRating = validateMovieInput(
            title = "Фильм",
            genre = "Комедия",
            rating = 0,
            isWatched = false
        )
        val negativeRating = validateMovieInput(
            title = "Фильм",
            genre = "Комедия",
            rating = -5,
            isWatched = false
        )

        assertEquals(1, zeroRating?.rating)
        assertEquals(1, negativeRating?.rating)
    }

    @Test
    fun validateMovieInput_clampsRatingAboveMaxToTen() {
        val aboveMax = validateMovieInput(
            title = "Фильм",
            genre = "Триллер",
            rating = 11,
            isWatched = true
        )
        val farAboveMax = validateMovieInput(
            title = "Фильм",
            genre = "Триллер",
            rating = 42,
            isWatched = true
        )

        assertEquals(10, aboveMax?.rating)
        assertEquals(10, farAboveMax?.rating)
    }

    @Test
    fun validateMovieInput_keepsBoundaryRatings() {
        val minMovie = validateMovieInput(
            title = "Фильм 1",
            genre = "Драма",
            rating = 1,
            isWatched = false
        )
        val maxMovie = validateMovieInput(
            title = "Фильм 10",
            genre = "Драма",
            rating = 10,
            isWatched = true
        )

        assertEquals(1, minMovie?.rating)
        assertEquals(10, maxMovie?.rating)
    }
}
