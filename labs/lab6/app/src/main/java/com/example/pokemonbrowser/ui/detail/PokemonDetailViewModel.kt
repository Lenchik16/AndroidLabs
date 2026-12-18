package com.example.pokemonbrowser.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokemonbrowser.data.model.PokemonDetail
import com.example.pokemonbrowser.data.repository.PokemonRepository
import com.example.pokemonbrowser.ui.UiError
import com.example.pokemonbrowser.ui.UiErrorIdGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val pokemonName: String,
    val detail: PokemonDetail? = null,
    val isLoading: Boolean = false,
    val fromCache: Boolean = false,
    val error: UiError? = null
)

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val pokemonName: String,
    private val pokemonRepository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonDetailUiState(pokemonName = pokemonName))
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadDetail()
    }

    fun loadDetail() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val result = pokemonRepository.getPokemonDetail(pokemonId, pokemonName)
                _uiState.update { current ->
                    current.copy(
                        detail = result.detail ?: current.detail,
                        fromCache = result.fromCache || (result.detail == null && current.detail != null),
                        error = result.errorMessage?.let { message ->
                            UiError(
                                id = UiErrorIdGenerator.next(),
                                message = message
                            )
                        }
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

class PokemonDetailViewModelFactory(
    private val pokemonId: Int,
    private val pokemonName: String,
    private val pokemonRepository: PokemonRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokemonDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PokemonDetailViewModel(pokemonId, pokemonName, pokemonRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
