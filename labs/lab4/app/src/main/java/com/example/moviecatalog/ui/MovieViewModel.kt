package com.example.moviecatalog.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moviecatalog.data.local.Movie
import com.example.moviecatalog.data.local.MovieDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieViewModel(
    private val movieDao: MovieDao
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(MovieFilter.ALL)
    val selectedFilter: StateFlow<MovieFilter> = _selectedFilter.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val movies: StateFlow<List<Movie>> = _selectedFilter
        .flatMapLatest { filter ->
            when (filter) {
                MovieFilter.ALL -> movieDao.getAllMovies()
                MovieFilter.WATCHED -> movieDao.getMoviesByWatched(true)
                MovieFilter.UNWATCHED -> movieDao.getMoviesByWatched(false)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addMovie(title: String, genre: String, rating: Int, isWatched: Boolean) {
        val movie = validateMovieInput(
            title = title,
            genre = genre,
            rating = rating,
            isWatched = isWatched
        ) ?: return

        viewModelScope.launch {
            movieDao.insert(movie)
        }
    }

    fun updateMovie(movie: Movie) {
        val validatedMovie = validateMovieInput(
            id = movie.id,
            title = movie.title,
            genre = movie.genre,
            rating = movie.rating,
            isWatched = movie.isWatched
        ) ?: return

        viewModelScope.launch {
            movieDao.update(validatedMovie)
        }
    }

    fun deleteMovie(movie: Movie) {
        viewModelScope.launch {
            movieDao.delete(movie)
        }
    }

    fun toggleWatched(movie: Movie) {
        viewModelScope.launch {
            movieDao.update(movie.copy(isWatched = !movie.isWatched))
        }
    }

    fun setFilter(filter: MovieFilter) {
        _selectedFilter.value = filter
    }
}

class MovieViewModelFactory(
    private val movieDao: MovieDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            return MovieViewModel(movieDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

internal fun validateMovieInput(
    id: Long = 0,
    title: String,
    genre: String,
    rating: Int,
    isWatched: Boolean
): Movie? {
    val trimmedTitle = title.trim()
    val trimmedGenre = genre.trim()
    if (trimmedTitle.isEmpty() || trimmedGenre.isEmpty()) {
        return null
    }
    return Movie(
        id = id,
        title = trimmedTitle,
        genre = trimmedGenre,
        rating = rating.coerceIn(1, 10),
        isWatched = isWatched
    )
}
