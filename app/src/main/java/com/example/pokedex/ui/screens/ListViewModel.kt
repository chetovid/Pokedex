package com.example.pokedex.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.repository.PokemonRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ListViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PokemonRepository(application)

    private val _state =
        MutableStateFlow<ScreenState<List<PokemonListEntity>>>(
            ScreenState.Loading
        )

    val state = _state.asStateFlow()

    private val _searchState =
        MutableStateFlow<ScreenState<PokemonDetailEntity>?>(null)

    val searchState = _searchState.asStateFlow()

    private var offset = 0
    private var isLoading = false

    init {
        loadNextPage()
    }

    fun loadNextPage() {

        if (isLoading) return

        isLoading = true

        viewModelScope.launch {

            try {
                repository.getListPage(offset)

                val pokemon = repository
                    .observePokemonList()
                    .first()

                _state.value = ScreenState.Content(pokemon)

                offset += 20

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val cached = repository
                    .observePokemonList()
                    .first()

                _state.value = if (cached.isNotEmpty()) {
                    ScreenState.Content(cached)
                } else {
                    ScreenState.Error(
                        "Не удалось загрузить покемонов"
                    )
                }

            } finally {
                isLoading = false
            }
        }
    }

    fun searchPokemon(name: String) {

        if (name.isBlank()) return

        viewModelScope.launch {

            _searchState.value = ScreenState.Loading

            try {
                val pokemon = repository.getDetail(name)

                _searchState.value =
                    ScreenState.Content(pokemon)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _searchState.value = ScreenState.Error(
                    e.message ?: "Ошибка поиска"
                )
            }
        }
    }

    fun clearSearch() {
        _searchState.value = null
    }
}