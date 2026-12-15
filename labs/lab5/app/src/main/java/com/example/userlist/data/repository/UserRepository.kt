package com.example.userlist.data.repository

import com.example.userlist.data.model.User
import com.example.userlist.data.remote.RetrofitClient
import com.example.userlist.data.remote.UserApi

class UserRepository(
    private val api: UserApi = RetrofitClient.userApi
) {
    suspend fun getUsers(): List<User> = api.getUsers()
}
