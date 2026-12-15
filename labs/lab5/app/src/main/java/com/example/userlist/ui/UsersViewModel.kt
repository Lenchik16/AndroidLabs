package com.example.userlist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.userlist.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadUsers()
    }

    fun loadUsers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = UsersUiState.Loading
            try {
                val users = repository.getUsers()
                _uiState.value = UsersUiState.Success(users)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = UsersUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Не удалось загрузить список пользователей"
                )
            }
        }
    }
}
