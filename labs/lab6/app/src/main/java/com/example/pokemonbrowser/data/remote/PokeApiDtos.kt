package com.example.pokemonbrowser.data.remote

import com.google.gson.annotations.SerializedName

data class NamedApiResourceDto(
    val name: String,
    val url: String
)

data class TypeListResponseDto(
    val results: List<NamedApiResourceDto>
)

data class TypeDetailResponseDto(
    val name: String,
    val pokemon: List<TypePokemonSlotDto>
)

data class TypePokemonSlotDto(
    val pokemon: NamedApiResourceDto
)

data class PokemonDetailResponseDto(
    val id: Int,
    val name: String,
    val sprites: PokemonSpritesDto,
    val types: List<PokemonTypeSlotDto>,
    val stats: List<PokemonStatSlotDto>
)

data class PokemonSpritesDto(
    @SerializedName("front_default") val frontDefault: String?,
    val other: PokemonOtherSpritesDto?
)

data class PokemonOtherSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtworkDto?
)

data class OfficialArtworkDto(
    @SerializedName("front_default") val frontDefault: String?
)

data class PokemonTypeSlotDto(
    val slot: Int,
    val type: NamedApiResourceDto
)

data class PokemonStatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedApiResourceDto
)
