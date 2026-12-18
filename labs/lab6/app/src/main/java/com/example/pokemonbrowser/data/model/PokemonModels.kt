package com.example.pokemonbrowser.data.model

import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

data class PokemonType(
    val name: String,
    val url: String,
    val spriteUrl: String?
)

data class TypePokemonItem(
    val id: Int?,
    val name: String,
    val url: String
)

data class PokemonStat(
    val name: String,
    val baseStat: Int
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val spriteUrl: String,
    val types: List<String>,
    val stats: List<PokemonStat>
)

data class PokemonDetailResult(
    val detail: PokemonDetail?,
    val fromCache: Boolean,
    val errorMessage: String?
)

fun extractIdFromUrl(url: String): Int? =
    url.trimEnd('/').substringAfterLast('/').toIntOrNull()

fun typeSpriteUrl(typeUrl: String): String? {
    val id = extractIdFromUrl(typeUrl) ?: return null
    if (id > 1000) return null
    return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/types/generation-ix/scarlet-violet/small/$id.png"
}

fun formatName(raw: String): String =
    raw.split('-')
        .filter { it.isNotBlank() }
        .joinToString(" ") { part ->
            part.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
            }
        }

fun toUserErrorMessage(throwable: Throwable): String = when (throwable) {
    is IOException -> "Нет подключения к интернету"
    is HttpException -> if (throwable.code() == 404) {
        "Данные не найдены"
    } else {
        "Ошибка сервера (${throwable.code()})"
    }
    else -> "Не удалось загрузить данные"
}
