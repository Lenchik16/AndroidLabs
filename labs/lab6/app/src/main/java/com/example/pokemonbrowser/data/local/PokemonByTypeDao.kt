package com.example.pokemonbrowser.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonByTypeDao {
    @Query(
        "SELECT * FROM pokemon_by_type " +
            "WHERE typeName = :typeName AND pokemonName LIKE '%' || :query || '%' " +
            "ORDER BY pokemonName ASC"
    )
    fun observeByType(typeName: String, query: String = ""): Flow<List<PokemonByTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PokemonByTypeEntity>)

    @Query("DELETE FROM pokemon_by_type WHERE typeName = :typeName")
    suspend fun deleteByType(typeName: String)

    @Transaction
    suspend fun replaceForType(typeName: String, items: List<PokemonByTypeEntity>) {
        deleteByType(typeName)
        insertAll(items)
    }
}
