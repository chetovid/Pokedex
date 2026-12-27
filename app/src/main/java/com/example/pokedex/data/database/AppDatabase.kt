package com.example.pokedex.data.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [
        PokemonListEntity::class,
        PokemonDetailEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pokemonListDao(): PokemonListDao

    abstract fun pokemonDetailDao(): PokemonDetailDao

    abstract fun favoriteDao(): FavoriteDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder<AppDatabase>(
                    context = context.applicationContext,
                    name = "pokedex_database"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}