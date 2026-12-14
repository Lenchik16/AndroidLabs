package com.example.moviecatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviecatalog.data.local.AppDatabase
import com.example.moviecatalog.ui.MovieCatalogScreen
import com.example.moviecatalog.ui.MovieViewModel
import com.example.moviecatalog.ui.MovieViewModelFactory
import com.example.moviecatalog.ui.theme.MovieCatalogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val movieDao = AppDatabase.getInstance(applicationContext).movieDao()
        setContent {
            MovieCatalogTheme {
                val viewModel: MovieViewModel = viewModel(
                    factory = MovieViewModelFactory(movieDao)
                )
                MovieCatalogScreen(viewModel = viewModel)
            }
        }
    }
}
