package com.example.pokemonbrowser.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.pokemonbrowser.ui.UiError

@Composable
fun RetrySnackbarEffect(
    error: UiError?,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onConsumed: () -> Unit
) {
    LaunchedEffect(error?.id) {
        if (error == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = error.message,
            actionLabel = "Повторить",
            duration = SnackbarDuration.Long
        )
        onConsumed()
        if (result == SnackbarResult.ActionPerformed) {
            onRetry()
        }
    }
}
