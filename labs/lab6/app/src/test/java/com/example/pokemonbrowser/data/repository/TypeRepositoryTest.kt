package com.example.pokemonbrowser.data.repository

import com.example.pokemonbrowser.data.local.TypeDao
import com.example.pokemonbrowser.data.local.TypeEntity
import com.example.pokemonbrowser.data.remote.NamedApiResourceDto
import com.example.pokemonbrowser.data.remote.PokeApi
import com.example.pokemonbrowser.data.remote.PokemonDetailResponseDto
import com.example.pokemonbrowser.data.remote.TypeDetailResponseDto
import com.example.pokemonbrowser.data.remote.TypeListResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TypeRepositoryTest {

    @Test
    fun `fresh cache skips network request`() = runTest {
        var now = 10_000_000L
        val dao = FakeTypeDao(
            listOf(TypeEntity(name = "fire", url = "https://pokeapi.co/api/v2/type/10/", cachedAt = now - 1_000L))
        )
        val api = FakePokeApi()
        val repository = TypeRepository(api = api, typeDao = dao, nowProvider = { now })

        val result = repository.refreshTypesIfNeeded(force = false)

        assertTrue(result.isSuccess)
        assertEquals(0, api.getTypesCalls)
        assertEquals(listOf("fire"), repository.observeTypes().first().map { it.name })
    }

    @Test
    fun `expired cache fetches from network and updates dao`() = runTest {
        val cachedAt = 1_000L
        val now = cachedAt + TypeRepository.TYPES_CACHE_TTL_MS
        val dao = FakeTypeDao(
            listOf(TypeEntity(name = "fire", url = "https://pokeapi.co/api/v2/type/10/", cachedAt = cachedAt))
        )
        val api = FakePokeApi(
            typesResult = TypeListResponseDto(
                results = listOf(
                    NamedApiResourceDto("fire", "https://pokeapi.co/api/v2/type/10/"),
                    NamedApiResourceDto("water", "https://pokeapi.co/api/v2/type/11/")
                )
            )
        )
        val repository = TypeRepository(api = api, typeDao = dao, nowProvider = { now })

        val result = repository.refreshTypesIfNeeded(force = false)

        assertTrue(result.isSuccess)
        assertEquals(1, api.getTypesCalls)
        assertEquals(listOf("fire", "water"), repository.observeTypes().first().map { it.name })
    }

    @Test
    fun `force refresh updates even when cache is fresh`() = runTest {
        val now = 5_000L
        val dao = FakeTypeDao(
            listOf(TypeEntity(name = "fire", url = "https://pokeapi.co/api/v2/type/10/", cachedAt = now - 100L))
        )
        val api = FakePokeApi(
            typesResult = TypeListResponseDto(
                results = listOf(NamedApiResourceDto("grass", "https://pokeapi.co/api/v2/type/12/"))
            )
        )
        val repository = TypeRepository(api = api, typeDao = dao, nowProvider = { now })

        val result = repository.refreshTypesIfNeeded(force = true)

        assertTrue(result.isSuccess)
        assertEquals(1, api.getTypesCalls)
        assertEquals(listOf("fire", "grass"), repository.observeTypes().first().map { it.name })
    }

    @Test
    fun `network failure keeps existing cached types`() = runTest {
        val dao = FakeTypeDao(
            listOf(TypeEntity(name = "fire", url = "https://pokeapi.co/api/v2/type/10/", cachedAt = 0L))
        )
        val api = FakePokeApi(error = IOException("No internet"))
        val repository = TypeRepository(api = api, typeDao = dao, nowProvider = { TypeRepository.TYPES_CACHE_TTL_MS + 1 })

        val result = repository.refreshTypesIfNeeded(force = false)

        assertTrue(result.isFailure)
        assertEquals(listOf("fire"), repository.observeTypes().first().map { it.name })
    }

    private class FakeTypeDao(initial: List<TypeEntity> = emptyList()) : TypeDao {
        private val state = MutableStateFlow(initial.sortedBy { it.name })

        override fun observeAll(): Flow<List<TypeEntity>> = state

        override suspend fun getLastCachedAt(): Long? = state.value.maxOfOrNull { it.cachedAt }

        override suspend fun insertAll(types: List<TypeEntity>) {
            val merged = (state.value + types).associateBy { it.name }.values.sortedBy { it.name }
            state.value = merged
        }
    }

    private class FakePokeApi(
        private val typesResult: TypeListResponseDto = TypeListResponseDto(emptyList()),
        private val error: Throwable? = null
    ) : PokeApi {
        var getTypesCalls = 0

        override suspend fun getTypes(limit: Int): TypeListResponseDto {
            getTypesCalls++
            error?.let { throw it }
            return typesResult
        }

        override suspend fun getTypeDetail(name: String): TypeDetailResponseDto =
            error("Not used")

        override suspend fun getPokemonDetail(idOrName: String): PokemonDetailResponseDto =
            error("Not used")
    }
}
