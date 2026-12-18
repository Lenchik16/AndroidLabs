package com.example.pokemonbrowser.ui.types

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokemonbrowser.data.model.PokemonType
import com.example.pokemonbrowser.data.model.toUserErrorMessage
import com.example.pokemonbrowser.data.repository.TypeRepository
import com.example.pokemonbrowser.ui.UiError
import com.example.pokemonbrowser.ui.UiErrorIdGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TypesUiState(
    val types: List<PokemonType> = emptyList(),
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

class TypeViewModel(
    private val typeRepository: TypeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TypesUiState())
    val uiState: StateFlow<TypesUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            typeRepository.observeTypes().collect { types ->
                _uiState.update { it.copy(types = types) }
            }
        }
        refresh(force = false)
    }

    fun refresh(force: Boolean = true) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                val result = typeRepository.refreshTypesIfNeeded(force = force)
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

class TypeViewModelFactory(
    private val typeRepository: TypeRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TypeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TypeViewModel(typeRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
