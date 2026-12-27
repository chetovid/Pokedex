package com.example.pokedex.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonListDao {

    @Query("SELECT * FROM pokemon_list ORDER BY pageOffset, rowid")
    fun getAll(): Flow<List<PokemonListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pokemon: List<PokemonListEntity>)

    @Query("SELECT COUNT(*) FROM pokemon_list WHERE pageOffset = :offset")
    suspend fun countByPage(offset: Int): Int
}