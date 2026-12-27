package com.example.pokedex.ui.screens

sealed interface ScreenState<out T> {

    data object Loading : ScreenState<Nothing>

    data class Content<T>(
        val data: T
    ) : ScreenState<T>

    data class Error(
        val message: String
    ) : ScreenState<Nothing>
}