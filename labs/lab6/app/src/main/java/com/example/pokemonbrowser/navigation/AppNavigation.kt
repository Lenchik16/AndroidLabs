package com.example.pokemonbrowser.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pokemonbrowser.data.repository.PokemonRepository
import com.example.pokemonbrowser.data.repository.TypeRepository
import com.example.pokemonbrowser.ui.detail.PokemonDetailScreen
import com.example.pokemonbrowser.ui.detail.PokemonDetailViewModel
import com.example.pokemonbrowser.ui.detail.PokemonDetailViewModelFactory
import com.example.pokemonbrowser.ui.list.TypePokemonListScreen
import com.example.pokemonbrowser.ui.list.TypePokemonListViewModel
import com.example.pokemonbrowser.ui.list.TypePokemonListViewModelFactory
import com.example.pokemonbrowser.ui.types.TypeViewModel
import com.example.pokemonbrowser.ui.types.TypeViewModelFactory
import com.example.pokemonbrowser.ui.types.TypesScreen

@Composable
fun AppNavigation(
    typeRepository: TypeRepository,
    pokemonRepository: PokemonRepository
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TypesRoute
    ) {
        composable<TypesRoute> {
            val viewModel: TypeViewModel = viewModel(
                factory = TypeViewModelFactory(typeRepository)
            )
            TypesScreen(
                viewModel = viewModel,
                onTypeClick = { typeName ->
                    navController.navigate(TypePokemonListRoute(typeName = typeName))
                }
            )
        }

        composable<TypePokemonListRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<TypePokemonListRoute>()
            val viewModel: TypePokemonListViewModel = viewModel(
                key = "type_${route.typeName}",
                factory = TypePokemonListViewModelFactory(
                    typeName = route.typeName,
                    pokemonRepository = pokemonRepository
                )
            )
            TypePokemonListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onPokemonClick = { id, name ->
                    navController.navigate(
                        PokemonDetailRoute(pokemonId = id, pokemonName = name)
                    )
                }
            )
        }

        composable<PokemonDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PokemonDetailRoute>()
            val viewModel: PokemonDetailViewModel = viewModel(
                key = "pokemon_${route.pokemonId}_${route.pokemonName}",
                factory = PokemonDetailViewModelFactory(
                    pokemonId = route.pokemonId,
                    pokemonName = route.pokemonName,
                    pokemonRepository = pokemonRepository
                )
            )
            PokemonDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
