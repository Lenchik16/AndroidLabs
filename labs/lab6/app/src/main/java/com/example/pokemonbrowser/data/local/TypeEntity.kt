package com.example.pokemonbrowser.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "types")
data class TypeEntity(
    @PrimaryKey
    val name: String,
    val url: String,
    val cachedAt: Long = 0L
)
