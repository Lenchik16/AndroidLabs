package com.example.pokemonbrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pokemonbrowser.data.local.AppDatabase
import com.example.pokemonbrowser.data.remote.RetrofitClient
import com.example.pokemonbrowser.data.repository.PokemonRepository
import com.example.pokemonbrowser.data.repository.TypeRepository
import com.example.pokemonbrowser.navigation.AppNavigation
import com.example.pokemonbrowser.ui.theme.PokemonBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val typeRepository = TypeRepository(
            api = RetrofitClient.pokeApi,
            typeDao = database.typeDao()
        )
        val pokemonRepository = PokemonRepository(
            api = RetrofitClient.pokeApi,
            pokemonByTypeDao = database.pokemonByTypeDao(),
            pokemonDetailDao = database.pokemonDetailDao(),
            gson = RetrofitClient.gson
        )

        setContent {
            PokemonBrowserTheme {
                AppNavigation(
                    typeRepository = typeRepository,
                    pokemonRepository = pokemonRepository
                )
            }
        }
    }
}
