package com.example.pokemonbrowser.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokemonbrowser.data.model.TypePokemonItem
import com.example.pokemonbrowser.data.model.toUserErrorMessage
import com.example.pokemonbrowser.data.repository.PokemonRepository
import com.example.pokemonbrowser.ui.UiError
import com.example.pokemonbrowser.ui.UiErrorIdGenerator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TypePokemonListUiState(
    val typeName: String,
    val searchQuery: String = "",
    val pokemons: List<TypePokemonItem> = emptyList(),
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TypePokemonListViewModel(
    private val typeName: String,
    private val pokemonRepository: PokemonRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    private val _uiState = MutableStateFlow(TypePokemonListUiState(typeName = typeName))
    val uiState: StateFlow<TypePokemonListUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            searchQuery
                .flatMapLatest { query ->
                    pokemonRepository.observePokemonByType(typeName, query)
                }
                .collect { items ->
                    _uiState.update { it.copy(pokemons = items) }
                }
        }
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                val result = pokemonRepository.refreshPokemonByType(typeName)
                result.onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            error = UiError(
                                id = UiErrorIdGenerator.next(),
                                message = toUserErrorMessage(throwable)
                            )
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

class TypePokemonListViewModelFactory(
    private val typeName: String,
    private val pokemonRepository: PokemonRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TypePokemonListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TypePokemonListViewModel(typeName, pokemonRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
