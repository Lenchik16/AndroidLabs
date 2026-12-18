package com.example.pokemonbrowser.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokemonDetailDao {
    @Query("SELECT * FROM pokemon_details WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PokemonDetailEntity?

    @Query("SELECT * FROM pokemon_details WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detail: PokemonDetailEntity)
}
