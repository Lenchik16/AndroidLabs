package com.example.pokemonbrowser.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "pokemon_by_type",
    primaryKeys = ["typeName", "pokemonName"],
    indices = [Index(value = ["typeName"])]
)
data class PokemonByTypeEntity(
    val typeName: String,
    val pokemonName: String,
    val pokemonUrl: String
)
