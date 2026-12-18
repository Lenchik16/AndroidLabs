package com.example.pokemonbrowser.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_details")
data class PokemonDetailEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val spriteUrl: String,
    val statsJson: String,
    val types: String,
    val cachedAt: Long
)
