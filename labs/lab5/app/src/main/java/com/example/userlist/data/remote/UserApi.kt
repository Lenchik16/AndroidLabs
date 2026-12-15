package com.example.userlist.data.remote

import com.example.userlist.data.model.User
import retrofit2.http.GET

interface UserApi {
    @GET("users")
    suspend fun getUsers(): List<User>
}
