package com.example.pokedex.data.repository

import android.content.Context
import com.example.pokedex.data.database.*
import com.example.pokedex.network.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import retrofit2.HttpException

class PokemonRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)

    private val listDao = database.pokemonListDao()
    private val detailDao = database.pokemonDetailDao()
    private val favoriteDao = database.favoriteDao()

    private val api = RetrofitClient.api
    private val gson = Gson()

    fun observePokemonList() = listDao.getAll()

    fun observeFavorites() = favoriteDao.getAll()

    fun isFavorite(pokemonId: Int) =
        favoriteDao.isFavorite(pokemonId)

    suspend fun getListPage(offset: Int) {

        if (listDao.countByPage(offset) > 0) {
            return
        }

        val response = api.getPokemonList(
            limit = 20,
            offset = offset
        )

        val pokemon = response.results.map {
            PokemonListEntity(
                name = it.name,
                url = it.url,
                pageOffset = offset
            )
        }

        listDao.insertAll(pokemon)
    }

    suspend fun getDetail(
        idOrName: String
    ): PokemonDetailEntity {

        val query = idOrName.trim().lowercase()

        try {
            val response = api.getPokemonDetail(query)

            val pokemon = PokemonDetailEntity(
                id = response.id,
                name = response.name,
                spriteUrl = response.sprites.frontDefault,
                types = response.types.joinToString(", ") {
                    it.type.name
                },
                statsJson = gson.toJson(response.stats),
                height = response.height,
                weight = response.weight,
                cachedAt = System.currentTimeMillis()
            )

            detailDao.insert(pokemon)

            return pokemon

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            if (e is HttpException && e.code() == 404) {
                throw Exception("Покемон не найден")
            }

            val id = query.toIntOrNull()

            val cached = if (id != null) {
                detailDao.getById(id)
            } else {
                detailDao.getByName(query)
            }

            return cached ?: throw e
        }
    }

    suspend fun toggleFavorite(
        pokemon: PokemonDetailEntity
    ) {

        val exists = favoriteDao
            .isFavorite(pokemon.id)
            .first()

        if (exists) {
            favoriteDao.delete(pokemon.id)
        } else {
            favoriteDao.insert(
                FavoriteEntity(
                    pokemonId = pokemon.id,
                    name = pokemon.name,
                    spriteUrl = pokemon.spriteUrl,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFavorite(pokemonId: Int) {
        favoriteDao.delete(pokemonId)
    }
}