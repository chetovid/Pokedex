package com.example.pokedex.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.repository.PokemonRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PokemonRepository(application)

    private val _state =
        MutableStateFlow<ScreenState<PokemonDetailEntity>>(
            ScreenState.Loading
        )

    val state = _state.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)

    val isFavorite = _isFavorite.asStateFlow()

    private var favoriteJob: Job? = null
    private var loadJob: Job? = null

    fun loadPokemon(idOrName: String) {

        loadJob?.cancel()
        favoriteJob?.cancel()

        _isFavorite.value = false

        loadJob = viewModelScope.launch {

            _state.value = ScreenState.Loading

            try {
                val pokemon = repository.getDetail(idOrName)

                _state.value = ScreenState.Content(pokemon)

                favoriteJob = viewModelScope.launch {

                    repository.isFavorite(pokemon.id)
                        .collect {
                            _isFavorite.value = it
                        }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _state.value = ScreenState.Error(
                    e.message ?: "Ошибка загрузки"
                )
            }
        }
    }

    fun toggleFavorite() {

        val current = _state.value

        if (current is ScreenState.Content) {

            viewModelScope.launch {
                repository.toggleFavorite(current.data)
            }
        }
    }
}