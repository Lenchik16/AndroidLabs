package com.example.pokemonbrowser.data.repository

import com.example.pokemonbrowser.data.local.TypeDao
import com.example.pokemonbrowser.data.local.TypeEntity
import com.example.pokemonbrowser.data.model.PokemonType
import com.example.pokemonbrowser.data.model.typeSpriteUrl
import com.example.pokemonbrowser.data.remote.PokeApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TypeRepository(
    private val api: PokeApi,
    private val typeDao: TypeDao,
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) {
    fun observeTypes(): Flow<List<PokemonType>> =
        typeDao.observeAll().map { entities ->
            entities.map { entity ->
                PokemonType(
                    name = entity.name,
                    url = entity.url,
                    spriteUrl = typeSpriteUrl(entity.url)
                )
            }
        }

    suspend fun refreshTypesIfNeeded(force: Boolean = false): Result<Unit> {
        val now = nowProvider()
        if (!force) {
            val lastCachedAt = typeDao.getLastCachedAt()
            if (lastCachedAt != null && now - lastCachedAt < TYPES_CACHE_TTL_MS) {
                return Result.success(Unit)
            }
        }

        return try {
            val response = api.getTypes(limit = 100)
            val entities = response.results.map { item ->
                TypeEntity(
                    name = item.name,
                    url = item.url,
                    cachedAt = now
                )
            }
            typeDao.insertAll(entities)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val TYPES_CACHE_TTL_MS = 24L * 60 * 60 * 1000
    }
}
