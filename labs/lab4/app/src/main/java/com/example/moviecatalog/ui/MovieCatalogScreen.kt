package com.example.moviecatalog.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviecatalog.data.local.Movie
import com.example.moviecatalog.ui.components.MovieCard
import com.example.moviecatalog.ui.components.MovieFormDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieCatalogScreen(
    viewModel: MovieViewModel,
    modifier: Modifier = Modifier
) {
    val movies by viewModel.movies.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var editingMovie by remember { mutableStateOf<Movie?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Каталог фильмов") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingMovie = null
                    showDialog = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить фильм"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovieFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(text = filter.label()) }
                    )
                }
            }

            if (movies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Список фильмов пуст",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->
                        MovieCard(
                            movie = movie,
                            onToggleWatched = { viewModel.toggleWatched(movie) },
                            onEdit = {
                                editingMovie = movie
                                showDialog = true
                            },
                            onDelete = { viewModel.deleteMovie(movie) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        MovieFormDialog(
            initialMovie = editingMovie,
            onDismiss = {
                showDialog = false
                editingMovie = null
            },
            onSave = { title, genre, rating, isWatched ->
                val current = editingMovie
                if (current == null) {
                    viewModel.addMovie(title, genre, rating, isWatched)
                } else {
                    viewModel.updateMovie(
                        current.copy(
                            title = title,
                            genre = genre,
                            rating = rating,
                            isWatched = isWatched
                        )
                    )
                }
                showDialog = false
                editingMovie = null
            }
        )
    }
}

private fun MovieFilter.label(): String = when (this) {
    MovieFilter.ALL -> "Все"
    MovieFilter.WATCHED -> "Просмотренные"
    MovieFilter.UNWATCHED -> "Непросмотренные"
}
