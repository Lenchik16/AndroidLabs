package com.example.pokemonbrowser.navigation

import kotlinx.serialization.Serializable

@Serializable
object TypesRoute

@Serializable
data class TypePokemonListRoute(val typeName: String)

@Serializable
data class PokemonDetailRoute(val pokemonId: Int, val pokemonName: String)
