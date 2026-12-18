package com.example.pokemonbrowser.data.repository

import com.example.pokemonbrowser.data.local.PokemonByTypeDao
import com.example.pokemonbrowser.data.local.PokemonByTypeEntity
import com.example.pokemonbrowser.data.local.PokemonDetailDao
import com.example.pokemonbrowser.data.local.PokemonDetailEntity
import com.example.pokemonbrowser.data.model.PokemonDetail
import com.example.pokemonbrowser.data.model.PokemonDetailResult
import com.example.pokemonbrowser.data.model.PokemonStat
import com.example.pokemonbrowser.data.model.TypePokemonItem
import com.example.pokemonbrowser.data.model.extractIdFromUrl
import com.example.pokemonbrowser.data.model.toUserErrorMessage
import com.example.pokemonbrowser.data.remote.PokeApi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PokemonRepository(
    private val api: PokeApi,
    private val pokemonByTypeDao: PokemonByTypeDao,
    private val pokemonDetailDao: PokemonDetailDao,
    private val gson: Gson = Gson(),
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) {
    fun observePokemonByType(typeName: String, query: String): Flow<List<TypePokemonItem>> =
        pokemonByTypeDao.observeByType(typeName, query.trim().lowercase()).map { entities ->
            entities.map { entity ->
                TypePokemonItem(
                    id = extractIdFromUrl(entity.pokemonUrl),
                    name = entity.pokemonName,
                    url = entity.pokemonUrl
                )
            }
        }

    suspend fun refreshPokemonByType(typeName: String): Result<Unit> {
        return try {
            val response = api.getTypeDetail(typeName)
            val entities = response.pokemon
                .distinctBy { it.pokemon.name }
                .map { slot ->
                    PokemonByTypeEntity(
                        typeName = typeName,
                        pokemonName = slot.pokemon.name,
                        pokemonUrl = slot.pokemon.url
                    )
                }
            pokemonByTypeDao.replaceForType(typeName, entities)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPokemonDetail(pokemonId: Int, pokemonName: String): PokemonDetailResult {
        val lookupKey = pokemonName.ifBlank { pokemonId.toString() }
        return try {
            val dto = api.getPokemonDetail(lookupKey)
            val spriteUrl = dto.sprites.other?.officialArtwork?.frontDefault
                ?: dto.sprites.frontDefault
                ?: ""
            val types = dto.types.sortedBy { it.slot }.map { it.type.name }
            val stats = dto.stats.map { PokemonStat(name = it.stat.name, baseStat = it.baseStat) }
            val entity = PokemonDetailEntity(
                id = dto.id,
                name = dto.name,
                spriteUrl = spriteUrl,
                statsJson = gson.toJson(stats),
                types = types.joinToString(","),
                cachedAt = nowProvider()
            )
            pokemonDetailDao.insert(entity)
            PokemonDetailResult(
                detail = entity.toDomain(),
                fromCache = false,
                errorMessage = null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = (if (pokemonId > 0) pokemonDetailDao.getById(pokemonId) else null)
                ?: pokemonDetailDao.getByName(pokemonName)
            PokemonDetailResult(
                detail = cached?.toDomain(),
                fromCache = cached != null,
                errorMessage = toUserErrorMessage(e)
            )
        }
    }

    private fun PokemonDetailEntity.toDomain(): PokemonDetail {
        val statsType = object : TypeToken<List<PokemonStat>>() {}.type
        val parsedStats: List<PokemonStat> = try {
            gson.fromJson(statsJson, statsType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val parsedTypes = types.split(',').filter { it.isNotBlank() }
        return PokemonDetail(
            id = id,
            name = name,
            spriteUrl = spriteUrl,
            types = parsedTypes,
            stats = parsedStats
        )
    }
}
