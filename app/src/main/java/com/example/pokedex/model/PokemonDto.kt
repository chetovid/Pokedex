package com.example.pokedex.model

import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonListDto>
)

data class PokemonListDto(
    val name: String,
    val url: String
)

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: PokemonSpritesDto,
    val types: List<PokemonTypeDto>,
    val stats: List<PokemonStatDto>
)

data class PokemonSpritesDto(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonTypeDto(
    val type: NamedResourceDto
)

data class PokemonStatDto(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: NamedResourceDto
)

data class NamedResourceDto(
    val name: String,
    val url: String
)