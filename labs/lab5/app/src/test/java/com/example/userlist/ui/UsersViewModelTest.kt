package com.example.userlist.ui

import com.example.userlist.data.model.User
import com.example.userlist.data.remote.UserApi
import com.example.userlist.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UsersViewModelTest {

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
    fun `initial load sets Success state with expected users`() = runTest {
        val expectedUsers = listOf(
            User(id = 1, name = "Leanne Graham", email = "leanne@example.com", phone = "1-770-736-8031"),
            User(id = 2, name = "Ervin Howell", email = "ervin@example.com", phone = "010-692-6593")
        )
        val fakeApi = FakeUserApi { expectedUsers }
        val viewModel = UsersViewModel(UserRepository(fakeApi))

        assertEquals(UsersUiState.Success(expectedUsers), viewModel.uiState.value)
    }

    @Test
    fun `api failure sets Error state`() = runTest {
        val fakeApi = FakeUserApi { throw RuntimeException("Network error") }
        val viewModel = UsersViewModel(UserRepository(fakeApi))

        val state = viewModel.uiState.value
        assertTrue(state is UsersUiState.Error)
        assertEquals("Не удалось загрузить пользователей", (state as UsersUiState.Error).message)
    }

    @Test
    fun `io failure sets no internet Error state`() = runTest {
        val fakeApi = FakeUserApi { throw IOException("No internet") }
        val viewModel = UsersViewModel(UserRepository(fakeApi))

        val state = viewModel.uiState.value
        assertTrue(state is UsersUiState.Error)
        assertEquals("Нет подключения к интернету", (state as UsersUiState.Error).message)
    }

    @Test
    fun `loadUsers after error recovers with Success state`() = runTest {
        val recoveredUsers = listOf(
            User(id = 1, name = "Clementine Bauch", email = "clementine@example.com", phone = "1-463-123-4447")
        )
        var shouldFail = true
        val fakeApi = FakeUserApi {
            if (shouldFail) {
                throw RuntimeException("Timeout")
            }
            recoveredUsers
        }
        val viewModel = UsersViewModel(UserRepository(fakeApi))
        assertTrue(viewModel.uiState.value is UsersUiState.Error)

        shouldFail = false
        viewModel.loadUsers()

        assertEquals(UsersUiState.Success(recoveredUsers), viewModel.uiState.value)
    }

    private class FakeUserApi(
        private val responseProvider: suspend () -> List<User>
    ) : UserApi {
        override suspend fun getUsers(): List<User> = responseProvider()
    }
}
