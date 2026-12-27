package com.example.pokedex.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.FavoriteEntity
import com.example.pokedex.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class FavoriteViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PokemonRepository(application)

    private val _state =
        MutableStateFlow<ScreenState<List<FavoriteEntity>>>(
            ScreenState.Loading
        )

    val state = _state.asStateFlow()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {

        viewModelScope.launch {

            repository.observeFavorites()

                .catch {
                    _state.value = ScreenState.Error(
                        "Не удалось загрузить избранное"
                    )
                }

                .collect {
                    _state.value = ScreenState.Content(it)
                }
        }
    }

    fun removeFavorite(pokemonId: Int) {

        viewModelScope.launch {
            repository.removeFavorite(pokemonId)
        }
    }
}