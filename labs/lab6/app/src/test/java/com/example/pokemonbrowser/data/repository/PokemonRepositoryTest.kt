package com.example.pokemonbrowser.data.repository

import com.example.pokemonbrowser.data.local.PokemonByTypeDao
import com.example.pokemonbrowser.data.local.PokemonByTypeEntity
import com.example.pokemonbrowser.data.local.PokemonDetailDao
import com.example.pokemonbrowser.data.local.PokemonDetailEntity
import com.example.pokemonbrowser.data.remote.NamedApiResourceDto
import com.example.pokemonbrowser.data.remote.OfficialArtworkDto
import com.example.pokemonbrowser.data.remote.PokeApi
import com.example.pokemonbrowser.data.remote.PokemonDetailResponseDto
import com.example.pokemonbrowser.data.remote.PokemonOtherSpritesDto
import com.example.pokemonbrowser.data.remote.PokemonSpritesDto
import com.example.pokemonbrowser.data.remote.PokemonStatSlotDto
import com.example.pokemonbrowser.data.remote.PokemonTypeSlotDto
import com.example.pokemonbrowser.data.remote.TypeDetailResponseDto
import com.example.pokemonbrowser.data.remote.TypeListResponseDto
import com.example.pokemonbrowser.data.remote.TypePokemonSlotDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PokemonRepositoryTest {

    @Test
    fun `refreshPokemonByType replaces only target type`() = runTest {
        val byTypeDao = FakePokemonByTypeDao(
            listOf(
                PokemonByTypeEntity("fire", "vulpix", "https://pokeapi.co/api/v2/pokemon/37/"),
                PokemonByTypeEntity("water", "squirtle", "https://pokeapi.co/api/v2/pokemon/7/")
            )
        )
        val detailDao = FakePokemonDetailDao()
        val api = FakePokeApi(
            typeDetailProvider = { typeName ->
                TypeDetailResponseDto(
                    name = typeName,
                    pokemon = listOf(
                        TypePokemonSlotDto(NamedApiResourceDto("charmander", "https://pokeapi.co/api/v2/pokemon/4/")),
                        TypePokemonSlotDto(NamedApiResourceDto("charizard", "https://pokeapi.co/api/v2/pokemon/6/"))
                    )
                )
            }
        )
        val repository = PokemonRepository(api, byTypeDao, detailDao)

        val result = repository.refreshPokemonByType("fire")

        assertTrue(result.isSuccess)
        assertEquals(
            listOf("charizard", "charmander"),
            repository.observePokemonByType("fire", "").first().map { it.name }
        )
        assertEquals(
            listOf("squirtle"),
            repository.observePokemonByType("water", "").first().map { it.name }
        )
    }

    @Test
    fun `refreshPokemonByType failure preserves cached pokemon`() = runTest {
        val byTypeDao = FakePokemonByTypeDao(
            listOf(PokemonByTypeEntity("fire", "charmander", "https://pokeapi.co/api/v2/pokemon/4/"))
        )
        val api = FakePokeApi(typeDetailProvider = { throw IOException("Offline") })
        val repository = PokemonRepository(api, byTypeDao, FakePokemonDetailDao())

        val result = repository.refreshPokemonByType("fire")

        assertTrue(result.isFailure)
        assertEquals(
            listOf("charmander"),
            repository.observePokemonByType("fire", "").first().map { it.name }
        )
    }

    @Test
    fun `observePokemonByType filters by type and query`() = runTest {
        val byTypeDao = FakePokemonByTypeDao(
            listOf(
                PokemonByTypeEntity("fire", "charmander", "https://pokeapi.co/api/v2/pokemon/4/"),
                PokemonByTypeEntity("fire", "charizard", "https://pokeapi.co/api/v2/pokemon/6/"),
                PokemonByTypeEntity("fire", "vulpix", "https://pokeapi.co/api/v2/pokemon/37/"),
                PokemonByTypeEntity("water", "charmeleon-fake", "https://pokeapi.co/api/v2/pokemon/999/")
            )
        )
        val repository = PokemonRepository(FakePokeApi(), byTypeDao, FakePokemonDetailDao())

        val result = repository.observePokemonByType("fire", "Char").first()

        assertEquals(listOf("charizard", "charmander"), result.map { it.name })
    }

    @Test
    fun `getPokemonDetail caches network response and falls back to cache on error`() = runTest {
        val detailDao = FakePokemonDetailDao()
        var failNetwork = false
        val api = FakePokeApi(
            detailProvider = {
                if (failNetwork) throw IOException("No internet")
                PokemonDetailResponseDto(
                    id = 4,
                    name = "charmander",
                    sprites = PokemonSpritesDto(
                        frontDefault = "https://img/4.png",
                        other = PokemonOtherSpritesDto(OfficialArtworkDto("https://img/art/4.png"))
                    ),
                    types = listOf(PokemonTypeSlotDto(1, NamedApiResourceDto("fire", ""))),
                    stats = listOf(PokemonStatSlotDto(39, NamedApiResourceDto("hp", "")))
                )
            }
        )
        val repository = PokemonRepository(api, FakePokemonByTypeDao(), detailDao)

        val onlineResult = repository.getPokemonDetail(4, "charmander")
        assertFalse(onlineResult.fromCache)
        assertNull(onlineResult.errorMessage)
        assertEquals("charmander", onlineResult.detail?.name)
        assertEquals("https://img/art/4.png", onlineResult.detail?.spriteUrl)

        failNetwork = true
        val offlineResult = repository.getPokemonDetail(4, "charmander")
        assertTrue(offlineResult.fromCache)
        assertEquals("Нет подключения к интернету", offlineResult.errorMessage)
        assertEquals("charmander", offlineResult.detail?.name)
        assertEquals(listOf("fire"), offlineResult.detail?.types)
    }

    @Test
    fun `getPokemonDetail returns null detail and error when uncached and offline`() = runTest {
        val api = FakePokeApi(detailProvider = { throw IOException("No internet") })
        val repository = PokemonRepository(api, FakePokemonByTypeDao(), FakePokemonDetailDao())

        val result = repository.getPokemonDetail(99, "kingler")

        assertNull(result.detail)
        assertFalse(result.fromCache)
        assertEquals("Нет подключения к интернету", result.errorMessage)
    }

    private class FakePokemonByTypeDao(
        initial: List<PokemonByTypeEntity> = emptyList()
    ) : PokemonByTypeDao {
        private val items = MutableStateFlow(initial)

        override fun observeByType(typeName: String, query: String): Flow<List<PokemonByTypeEntity>> =
            items.map { list ->
                list.filter {
                    it.typeName == typeName && it.pokemonName.contains(query, ignoreCase = true)
                }.sortedBy { it.pokemonName }
            }

        override suspend fun insertAll(items: List<PokemonByTypeEntity>) {
            val map = this.items.value.associateBy { it.typeName to it.pokemonName }.toMutableMap()
            items.forEach { map[it.typeName to it.pokemonName] = it }
            this.items.value = map.values.toList()
        }

        override suspend fun deleteByType(typeName: String) {
            items.value = items.value.filterNot { it.typeName == typeName }
        }
    }

    private class FakePokemonDetailDao : PokemonDetailDao {
        private val storage = mutableMapOf<Int, PokemonDetailEntity>()

        override suspend fun getById(id: Int): PokemonDetailEntity? = storage[id]

        override suspend fun getByName(name: String): PokemonDetailEntity? =
            storage.values.firstOrNull { it.name.equals(name, ignoreCase = true) }

        override suspend fun insert(detail: PokemonDetailEntity) {
            storage[detail.id] = detail
        }
    }

    private class FakePokeApi(
        private val typeDetailProvider: suspend (String) -> TypeDetailResponseDto = {
            TypeDetailResponseDto(it, emptyList())
        },
        private val detailProvider: suspend (String) -> PokemonDetailResponseDto = {
            error("Not configured")
        }
    ) : PokeApi {
        override suspend fun getTypes(limit: Int): TypeListResponseDto = TypeListResponseDto(emptyList())

        override suspend fun getTypeDetail(name: String): TypeDetailResponseDto = typeDetailProvider(name)

        override suspend fun getPokemonDetail(idOrName: String): PokemonDetailResponseDto =
            detailProvider(idOrName)
    }
}
