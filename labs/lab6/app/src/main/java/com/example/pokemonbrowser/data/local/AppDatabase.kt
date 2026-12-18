package com.example.pokemonbrowser.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TypeEntity::class, PokemonByTypeEntity::class, PokemonDetailEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun typeDao(): TypeDao
    abstract fun pokemonByTypeDao(): PokemonByTypeDao
    abstract fun pokemonDetailDao(): PokemonDetailDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pokemon_browser.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
