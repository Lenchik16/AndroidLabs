package com.example.pokemonbrowser.ui

import com.example.pokemonbrowser.data.local.PokemonByTypeDao
import com.example.pokemonbrowser.data.local.PokemonByTypeEntity
import com.example.pokemonbrowser.data.local.PokemonDetailDao
import com.example.pokemonbrowser.data.local.PokemonDetailEntity
import com.example.pokemonbrowser.data.local.TypeDao
import com.example.pokemonbrowser.data.local.TypeEntity
import com.example.pokemonbrowser.data.remote.NamedApiResourceDto
import com.example.pokemonbrowser.data.remote.PokeApi
import com.example.pokemonbrowser.data.remote.PokemonDetailResponseDto
import com.example.pokemonbrowser.data.remote.PokemonSpritesDto
import com.example.pokemonbrowser.data.remote.PokemonStatSlotDto
import com.example.pokemonbrowser.data.remote.PokemonTypeSlotDto
import com.example.pokemonbrowser.data.remote.TypeDetailResponseDto
import com.example.pokemonbrowser.data.remote.TypeListResponseDto
import com.example.pokemonbrowser.data.remote.TypePokemonSlotDto
import com.example.pokemonbrowser.data.repository.PokemonRepository
import com.example.pokemonbrowser.data.repository.TypeRepository
import com.example.pokemonbrowser.ui.detail.PokemonDetailViewModel
import com.example.pokemonbrowser.ui.list.TypePokemonListViewModel
import com.example.pokemonbrowser.ui.types.TypeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `TypeViewModel keeps cache on error and recovers on refresh`() = runTest {
        var shouldFail = true
        val typeDao = FakeTypeDao(
            listOf(TypeEntity("fire", "https://pokeapi.co/api/v2/type/10/", cachedAt = 0L))
        )
        val api = FakePokeApi(
            typesProvider = {
                if (shouldFail) throw IOException("No internet")
                TypeListResponseDto(
                    listOf(
                        NamedApiResourceDto("fire", "https://pokeapi.co/api/v2/type/10/"),
                        NamedApiResourceDto("water", "https://pokeapi.co/api/v2/type/11/")
                    )
                )
            }
        )
        val repo = TypeRepository(api, typeDao, nowProvider = { TypeRepository.TYPES_CACHE_TTL_MS + 1 })

        val viewModel = TypeViewModel(repo)

        assertEquals(listOf("fire"), viewModel.uiState.value.types.map { it.name })
        assertEquals("Нет подключения к интернету", viewModel.uiState.value.error?.message)

        shouldFail = false
        viewModel.clearError()
        viewModel.refresh(force = true)

        assertNull(viewModel.uiState.value.error)
        assertEquals(listOf("fire", "water"), viewModel.uiState.value.types.map { it.name })
    }

    @Test
    fun `TypePokemonListViewModel filters cached list and preserves items on error`() = runTest {
        val byTypeDao = FakePokemonByTypeDao(
            listOf(
                PokemonByTypeEntity("fire", "charmander", "https://pokeapi.co/api/v2/pokemon/4/"),
                PokemonByTypeEntity("fire", "vulpix", "https://pokeapi.co/api/v2/pokemon/37/")
            )
        )
        val api = FakePokeApi(typeDetailProvider = { throw IOException("No internet") })
        val repo = PokemonRepository(api, byTypeDao, FakePokemonDetailDao())

        val viewModel = TypePokemonListViewModel("fire", repo)

        assertEquals(listOf("charmander", "vulpix"), viewModel.uiState.value.pokemons.map { it.name })
        assertEquals("Нет подключения к интернету", viewModel.uiState.value.error?.message)

        viewModel.onSearchQueryChange("char")
        assertEquals(listOf("charmander"), viewModel.uiState.value.pokemons.map { it.name })
    }

    @Test
    fun `PokemonDetailViewModel shows cached detail on error and recovers on loadDetail`() = runTest {
        var shouldFail = true
        val detailDao = FakePokemonDetailDao().apply {
            seed(
                PokemonDetailEntity(
                    id = 4,
                    name = "charmander",
                    spriteUrl = "https://img/4.png",
                    statsJson = """[{"name":"hp","baseStat":39}]""",
                    types = "fire",
                    cachedAt = 100L
                )
            )
        }
        val api = FakePokeApi(
            detailProvider = {
                if (shouldFail) throw IOException("No internet")
                PokemonDetailResponseDto(
                    id = 4,
                    name = "charmander",
                    sprites = PokemonSpritesDto(frontDefault = "https://img/new4.png", other = null),
                    types = listOf(PokemonTypeSlotDto(1, NamedApiResourceDto("fire", ""))),
                    stats = listOf(PokemonStatSlotDto(65, NamedApiResourceDto("speed", "")))
                )
            }
        )
        val repo = PokemonRepository(api, FakePokemonByTypeDao(), detailDao)

        val viewModel = PokemonDetailViewModel(4, "charmander", repo)

        assertNotNull(viewModel.uiState.value.detail)
        assertTrue(viewModel.uiState.value.fromCache)
        assertEquals("Нет подключения к интернету", viewModel.uiState.value.error?.message)

        shouldFail = false
        viewModel.clearError()
        viewModel.loadDetail()

        assertNull(viewModel.uiState.value.error)
        assertEquals("https://img/new4.png", viewModel.uiState.value.detail?.spriteUrl)
        assertEquals(listOf("speed"), viewModel.uiState.value.detail?.stats?.map { it.name })
    }

    private class FakeTypeDao(initial: List<TypeEntity> = emptyList()) : TypeDao {
        private val state = MutableStateFlow(initial.sortedBy { it.name })
        override fun observeAll(): Flow<List<TypeEntity>> = state
        override suspend fun getLastCachedAt(): Long? = state.value.maxOfOrNull { it.cachedAt }
        override suspend fun insertAll(types: List<TypeEntity>) {
            state.value = (state.value + types).associateBy { it.name }.values.sortedBy { it.name }
        }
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
        fun seed(entity: PokemonDetailEntity) {
            storage[entity.id] = entity
        }
        override suspend fun getById(id: Int): PokemonDetailEntity? = storage[id]
        override suspend fun getByName(name: String): PokemonDetailEntity? =
            storage.values.firstOrNull { it.name.equals(name, ignoreCase = true) }
        override suspend fun insert(detail: PokemonDetailEntity) {
            storage[detail.id] = detail
        }
    }

    private class FakePokeApi(
        private val typesProvider: suspend () -> TypeListResponseDto = { TypeListResponseDto(emptyList()) },
        private val typeDetailProvider: suspend (String) -> TypeDetailResponseDto = {
            TypeDetailResponseDto(it, listOf(TypePokemonSlotDto(NamedApiResourceDto("charmander", ""))))
        },
        private val detailProvider: suspend (String) -> PokemonDetailResponseDto = { error("Not set") }
    ) : PokeApi {
        override suspend fun getTypes(limit: Int): TypeListResponseDto = typesProvider()
        override suspend fun getTypeDetail(name: String): TypeDetailResponseDto = typeDetailProvider(name)
        override suspend fun getPokemonDetail(idOrName: String): PokemonDetailResponseDto =
            detailProvider(idOrName)
    }
}
