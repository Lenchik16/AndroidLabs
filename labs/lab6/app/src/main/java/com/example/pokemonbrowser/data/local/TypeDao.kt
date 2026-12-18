package com.example.pokemonbrowser.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TypeDao {
    @Query("SELECT * FROM types ORDER BY name ASC")
    fun observeAll(): Flow<List<TypeEntity>>

    @Query("SELECT MAX(cachedAt) FROM types")
    suspend fun getLastCachedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(types: List<TypeEntity>)
}
