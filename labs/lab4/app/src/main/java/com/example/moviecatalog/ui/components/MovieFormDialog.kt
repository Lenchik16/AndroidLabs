package com.example.moviecatalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.moviecatalog.data.local.Movie

@Composable
fun MovieFormDialog(
    initialMovie: Movie?,
    onDismiss: () -> Unit,
    onSave: (title: String, genre: String, rating: Int, isWatched: Boolean) -> Unit
) {
    var title by remember(initialMovie) { mutableStateOf(initialMovie?.title.orEmpty()) }
    var genre by remember(initialMovie) { mutableStateOf(initialMovie?.genre.orEmpty()) }
    var ratingText by remember(initialMovie) {
        mutableStateOf(initialMovie?.rating?.toString().orEmpty())
    }
    var isWatched by remember(initialMovie) { mutableStateOf(initialMovie?.isWatched ?: false) }

    var titleError by remember(initialMovie) { mutableStateOf<String?>(null) }
    var genreError by remember(initialMovie) { mutableStateOf<String?>(null) }
    var ratingError by remember(initialMovie) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (initialMovie == null) "Добавить фильм" else "Редактировать фильм")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text(text = "Название") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { error -> { Text(text = error) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = {
                        genre = it
                        genreError = null
                    },
                    label = { Text(text = "Жанр") },
                    singleLine = true,
                    isError = genreError != null,
                    supportingText = genreError?.let { error -> { Text(text = error) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = { value ->
                        if (value.all(Char::isDigit)) {
                            ratingText = value
                            ratingError = null
                        }
                    },
                    label = { Text(text = "Оценка (1–10)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = ratingError != null,
                    supportingText = ratingError?.let { error -> { Text(text = error) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isWatched,
                        onCheckedChange = { isWatched = it }
                    )
                    Text(text = "Просмотрен")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val trimmedGenre = genre.trim()
                    val parsedRating = ratingText.trim().toIntOrNull()

                    titleError = if (trimmedTitle.isEmpty()) "Введите название фильма" else null
                    genreError = if (trimmedGenre.isEmpty()) "Введите жанр" else null
                    ratingError = if (parsedRating == null || parsedRating !in 1..10) {
                        "Введите целое число от 1 до 10"
                    } else {
                        null
                    }

                    if (
                        titleError == null &&
                        genreError == null &&
                        ratingError == null &&
                        parsedRating != null
                    ) {
                        onSave(trimmedTitle, trimmedGenre, parsedRating, isWatched)
                    }
                }
            ) {
                Text(text = "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена")
            }
        }
    )
}
